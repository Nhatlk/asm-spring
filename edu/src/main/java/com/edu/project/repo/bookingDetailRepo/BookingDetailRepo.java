package com.edu.project.repo.bookingDetailRepo;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.edu.project.entity.BookingDetail;
import com.edu.project.entity.ConsultationPackage;

public interface BookingDetailRepo extends JpaRepository<BookingDetail, Integer> {

    @Query("SELECT DISTINCT d.consultationPackage FROM BookingDetail d WHERE d.booking.account.id = :accountId AND d.booking.status <> 'CANCELLED'")
    List<ConsultationPackage> findBookedPackagesByAccountId(@Param("accountId") Integer accountId);

    List<BookingDetail> findByBooking_Id(Integer bookingId);

    List<BookingDetail> findByConsultant_Id(Integer consultantId);

    List<BookingDetail> findByConsultationPackage_Id(Integer packageId);

    List<BookingDetail> findByPaid(Boolean paid);

    List<BookingDetail> findByPreferredDate(LocalDate preferredDate);

    public interface ReportItem {
        String getGroupName();

        Long getTotalBookings();

        BigDecimal getTotalRevenue();
    }

    @Query("SELECT d.consultationPackage.name AS groupName, COUNT(d.id) AS totalBookings, SUM(d.price) AS totalRevenue "
            +
            "FROM BookingDetail d " +
            "WHERE d.booking.status <> 'CANCELLED' " +
            "GROUP BY d.consultationPackage.name " +
            "ORDER BY SUM(d.price) DESC")
    List<ReportItem> getRevenueByPackage();

    @Query("SELECT d.consultant.consultantName AS groupName, COUNT(d.id) AS totalBookings, SUM(d.price) AS totalRevenue "
            +
            "FROM BookingDetail d " +
            "WHERE d.booking.status <> 'CANCELLED' " +
            "GROUP BY d.consultant.consultantName " +
            "ORDER BY SUM(d.price) DESC")
    List<ReportItem> getRevenueByConsultant();

    /*
     * @Query("Select o form studrny o where o.clazz.id = ?id hoặc :id") :id thì
     * dùng @param
     * List<Student> findById(@Param("id") String id);
     * 
     * 
     */
}