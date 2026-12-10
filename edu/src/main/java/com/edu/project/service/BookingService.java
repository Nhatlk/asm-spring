package com.edu.project.service;

import com.edu.project.dto.CartItemDto;
import com.edu.project.dto.UserInfoDto;
import com.edu.project.entity.Account;
import com.edu.project.entity.Booking;
import com.edu.project.entity.BookingDetail;
import com.edu.project.entity.Consultant;
import com.edu.project.entity.ConsultationPackage;
import com.edu.project.repo.accountRepo.*;
import com.edu.project.repo.bookingDetailRepo.*;
import com.edu.project.repo.bookingRepo.*;
import com.edu.project.repo.consultationRepo.*;
import com.edu.project.repo.consultationPackageRepo.*;
import com.edu.project.service.mail.MailService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

@Service
public class BookingService {

    @Autowired
    private BookingRepo bookingRepository;

    @Autowired
    private BookingDetailRepo bookingDetailRepo;

    @Autowired
    private AccountRepo accountRepository;

    @Autowired
    private ConsultationPackageRepo packageRepository;

    @Autowired
    private ConsultantRepo consultantRepository;

    @Autowired
    private MailService mailService;

    public List<BookingDetailRepo.ReportItem> getRevenueByPackage() {
        return bookingDetailRepo.getRevenueByPackage();
    }

    public List<BookingDetailRepo.ReportItem> getRevenueByConsultant() {
        return bookingDetailRepo.getRevenueByConsultant();
    }

    public List<Booking> getBookingsByStatus(String status) {
        if (status == null || status.isBlank()) {
            return bookingRepository.findAll();
        }
        return bookingRepository.findAll().stream()
                .filter(b -> status.equalsIgnoreCase(b.getStatus()))
                .toList();
    }

    public List<BookingDetail> getAllBookingDetails() {
        return bookingDetailRepo.findAll();
    }

    public void togglePaidStatus(Integer detailId) {
        BookingDetail detail = bookingDetailRepo.findById(detailId).orElse(null);
        if (detail != null) {
            detail.setPaid(!Boolean.TRUE.equals(detail.getPaid()));
            bookingDetailRepo.save(detail);
        }
    }

    public List<Booking> getAllBookings() {
        return bookingRepository.findAll();
    }

    public List<Booking> getBookingsByAccountId(Integer accountId) {
        return bookingRepository.findByAccount_IdOrderByBookingDateDesc(accountId);
    }

    public Booking getBookingById(Integer id) {
        return bookingRepository.findById(id).orElse(null);
    }

    public List<BookingDetail> getScheduleByConsultantId(Integer consultantId) {
        return bookingDetailRepo.findByConsultant_Id(consultantId);
    }

    // Checkout từ Giỏ đặt lịch -> Lưu xuống Bookings & BookingDetails
    @Transactional
    public Booking checkoutFromCart(Integer accountId, Collection<CartItemDto> cartItems, String note) {
        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new IllegalArgumentException("Không tìm thấy tài khoản!"));

        Booking booking = Booking.builder()
                .account(account)
                .bookingDate(LocalDate.now())
                .status("NEW")
                .note(note)
                .build();

        List<BookingDetail> details = new ArrayList<>();
        // Chuyên viên mặc định nếu sinh viên chưa chọn cụ thể trong giỏ
        Consultant defaultConsultant = consultantRepository.findByActiveTrue().stream().findFirst().orElse(null);

        for (CartItemDto item : cartItems) {
            ConsultationPackage pkg = packageRepository.findById(item.getPackageId()).orElse(null);
            if (pkg == null)
                continue;

            Consultant con = (item.getConsultantId() != null)
                    ? consultantRepository.findById(item.getConsultantId()).orElse(defaultConsultant)
                    : defaultConsultant;

            int qty = Math.max(1, item.getQuantity());
            for (int i = 0; i < qty; i++) {
                BookingDetail detail = BookingDetail.builder()
                        .booking(booking)
                        .consultationPackage(pkg)
                        .consultant(con)
                        .price(pkg.getPrice())
                        .preferredDate(
                                item.getPreferredDate() != null ? item.getPreferredDate() : LocalDate.now().plusDays(1))
                        .preferredTime(
                                (item.getPreferredTime() != null && !item.getPreferredTime().isBlank())
                                        ? item.getPreferredTime()
                                        : "09:00 - 10:00")
                        .paid(false)
                        .build();
                details.add(detail);
            }
            ;
        }

        booking.setBookingDetails(details);
        Booking saved = bookingRepository.save(booking);

        // Đẩy email xác nhận vào hàng đợi chạy nền
        String subject = "[CareerPath Portal] Xác nhận đặt lịch tư vấn #BK0" + saved.getId();
        String body = "<p>Xin chào <strong>" + account.getFullname() + "</strong>,</p>"
                + "<p>Lịch đặt tư vấn mã <strong>#BK0" + saved.getId() + "</strong> gồm "
                + details.size() + " gói đã được ghi nhận thành công.</p>";
        mailService.queue(account.getEmail(), subject, body);

        return saved;
    }

    public boolean cancelBooking(Integer bookingId, Integer accountId) {
        Booking booking = getBookingById(bookingId);
        if (booking != null && booking.getAccount().getId().equals(accountId)
                && "NEW".equalsIgnoreCase(booking.getStatus())) {
            booking.setStatus("CANCELLED");
            bookingRepository.save(booking);
            return true;
        }
        return false;
    }

    public boolean isValidStatusTransition(String currentStatus, String newStatus) {
        if (currentStatus == null || newStatus == null) {
            return false;
        }
        String curr = currentStatus.trim().toUpperCase();
        String next = newStatus.trim().toUpperCase();

        return switch (curr) {
            case "NEW" -> next.equals("CONFIRMED") || next.equals("CANCELLED");
            case "CONFIRMED" -> next.equals("DONE") || next.equals("CANCELLED");
            default -> false; // DONE và CANCELLED không cho phép đổi nữa
        };
    }

    // Trả về true/false để Controller báo lỗi cụ thể khi chuyển trạng thái không
    // hợp lệ
    public boolean updateStatusSafely(Integer bookingId, String newStatus) {
        Booking booking = getBookingById(bookingId);
        if (booking == null || !isValidStatusTransition(booking.getStatus(), newStatus)) {
            return false;
        }
        booking.setStatus(newStatus.trim().toUpperCase());
        bookingRepository.save(booking);
        return true;
    }

    public void updateStatus(Integer bookingId, String status) {
        updateStatusSafely(bookingId, status);
    }

    // Chống IDOR: Chỉ trả về Booking nếu user có quyền xem
    public Booking getBookingDetailForUser(Integer bookingId, UserInfoDto user) {
        if (bookingId == null || user == null) {
            return null;
        }
        Booking booking = getBookingById(bookingId);
        if (booking == null) {
            return null;
        }

        // 1. Admin được xem tất cả
        if (user.isAdmin()) {
            return booking;
        }

        // 2. Chính chủ (Sinh viên đặt đơn) được xem đơn của mình
        if (booking.getAccount() != null && booking.getAccount().getId().equals(user.getId())) {
            return booking;
        }

        // 3. Chuyên viên được xem nếu có tên trong danh sách chi tiết của đơn này
        if (user.isConsultant() && user.getConsultantId() != null && booking.getBookingDetails() != null) {
            boolean assigned = booking.getBookingDetails().stream()
                    .anyMatch(d -> d.getConsultant() != null
                            && d.getConsultant().getId().equals(user.getConsultantId()));
            if (assigned) {
                return booking;
            }
        }

        return null; // Không có quyền -> chặn
    }// Tính tổng tiền của 1 đơn đặt lịch

    public BigDecimal getTotalAmount(Booking booking) {
        if (booking == null || booking.getBookingDetails() == null) {
            return BigDecimal.ZERO;
        }
        return booking.getBookingDetails().stream()
                .map(d -> d.getPrice() != null ? d.getPrice() : BigDecimal.ZERO)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public List<ConsultationPackage> getBookedPackagesByAccountId(Integer accountId) {
        return bookingDetailRepo.findBookedPackagesByAccountId(accountId);
    }
}