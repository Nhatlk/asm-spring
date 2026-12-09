CREATE DATABASE CareerPathBooking;
GO

USE CareerPathBooking;
GO

-- 1. Bảng Accounts
CREATE TABLE Accounts (
    id INT IDENTITY(1,1) PRIMARY KEY,
    username NVARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    fullname NVARCHAR(100) NOT NULL,
    email VARCHAR(100) NOT NULL UNIQUE,
    role NVARCHAR(20) NOT NULL DEFAULT 'STUDENT', -- ADMIN / CONSULTANT / STUDENT
    active BIT NOT NULL DEFAULT 1
);
GO

-- 2. Bảng ConsultationCategories
CREATE TABLE ConsultationCategories (
    id INT IDENTITY(1,1) PRIMARY KEY,
    name NVARCHAR(150) NOT NULL
);
GO

-- 3. Bảng ConsultationPackages
CREATE TABLE ConsultationPackages (
    id INT IDENTITY(1,1) PRIMARY KEY,
    category_id INT NOT NULL,
    name NVARCHAR(150) NOT NULL,
    image NVARCHAR(255),
    price DECIMAL(18,2) NOT NULL,
    duration INT NOT NULL,
    description NVARCHAR(500),
    active BIT NOT NULL DEFAULT 1,
    CONSTRAINT FK_Packages_Categories FOREIGN KEY (category_id)
        REFERENCES ConsultationCategories(id)
);
GO

-- 4. Bảng Consultants (Quan hệ 1-1 với Accounts)
CREATE TABLE Consultants (
    id INT IDENTITY(1,1) PRIMARY KEY,
    account_id INT NOT NULL UNIQUE,
    consultant_name NVARCHAR(150) NOT NULL,
    specialty NVARCHAR(150) NOT NULL,
    active BIT NOT NULL DEFAULT 1,
    CONSTRAINT FK_Consultants_Accounts FOREIGN KEY (account_id)
        REFERENCES Accounts(id)
);
GO

-- 5. Bảng Bookings
CREATE TABLE Bookings (
    id INT IDENTITY(1,1) PRIMARY KEY,
    account_id INT NOT NULL,
    booking_date DATE NOT NULL DEFAULT GETDATE(),
    status NVARCHAR(30) NOT NULL DEFAULT 'NEW', -- NEW / CONFIRMED / DONE / CANCELLED
    note NVARCHAR(255),
    CONSTRAINT FK_Bookings_Accounts FOREIGN KEY (account_id)
        REFERENCES Accounts(id)
);
GO

-- 6. Bảng BookingDetails
CREATE TABLE BookingDetails (
    id INT IDENTITY(1,1) PRIMARY KEY,
    booking_id INT NOT NULL,
    package_id INT NOT NULL,
    consultant_id INT NOT NULL,
    price DECIMAL(18,2) NOT NULL,
    preferred_date DATE NOT NULL,
    preferred_time NVARCHAR(50) NOT NULL,
    paid BIT NOT NULL DEFAULT 0,
    CONSTRAINT FK_BookingDetails_Bookings FOREIGN KEY (booking_id)
        REFERENCES Bookings(id),
    CONSTRAINT FK_BookingDetails_Packages FOREIGN KEY (package_id)
        REFERENCES ConsultationPackages(id),
    CONSTRAINT FK_BookingDetails_Consultants FOREIGN KEY (consultant_id)
        REFERENCES Consultants(id)
);
GO
-- Bảng lưu phiên đăng nhập Remember Me (Series + Token Rotation)
IF OBJECT_ID('dbo.PersistentLogins', 'U') IS NULL
BEGIN
    CREATE TABLE PersistentLogins (
        series      VARCHAR(64)  PRIMARY KEY,
        account_id  INT          NOT NULL,
        token_hash  VARCHAR(64)  NOT NULL,
        last_used   DATETIME2    NOT NULL DEFAULT GETDATE(),
        expires_at  DATETIME2    NOT NULL,
        CONSTRAINT FK_PersistentLogins_Accounts
            FOREIGN KEY (account_id) REFERENCES Accounts(id) ON DELETE CASCADE
    );
END;
GO

-- =========================================================================
-- DỮ LIỆU MẪU (SAMPLE DATA)
-- =========================================================================

-- 1. Accounts (Id tự tăng từ 1 -> 7)
INSERT INTO Accounts (username, password, fullname, email, role, active) VALUES
('admin',       '123456', N'Quản Trị Viên Hệ Thống',  'admin@fpt.edu.vn',   'ADMIN',      1), -- id = 1
('consultant1', '123456', N'Nguyễn Văn An',           'annv@fpt.edu.vn',    'CONSULTANT', 1), -- id = 2
('consultant2', '123456', N'Trần Thị Bình',           'binhtt@fpt.edu.vn',  'CONSULTANT', 1), -- id = 3
('consultant3', '123456', N'Lê Hoàng Cường',          'cuonglh@fpt.edu.vn', 'CONSULTANT', 1), -- id = 4
('consultant4', '123456', N'Phạm Minh Dung',          'dungpm@fpt.edu.vn',  'CONSULTANT', 1), -- id = 5
('student',     '123456', N'Nguyễn Minh Nhật',        'nhatnm@fpt.edu.vn',  'STUDENT',    1), -- id = 6
('locked',      '123456', N'Tài Khoản Bị Khóa',       'locked@fpt.edu.vn',  'STUDENT',    0); -- id = 7

-- 2. ConsultationCategories (Id tự tăng từ 1 -> 4)
INSERT INTO ConsultationCategories (name) VALUES
(N'Định hướng nghề nghiệp IT'),  -- id = 1
(N'Review CV & Phỏng vấn'),      -- id = 2
(N'Tư vấn lộ trình học tập'),    -- id = 3
(N'Kỹ năng mềm & Tiếng Anh');    -- id = 4

-- 3. Consultants (Liên kết 1-1 với Accounts id 2 -> 5)
INSERT INTO Consultants (account_id, consultant_name, specialty, active) VALUES
(2, N'ThS. Nguyễn Văn An',      N'Kiến trúc sư Phần mềm / Java Backend',       1), -- id = 1
(3, N'Chuyên gia Trần Thị Bình', N'HR Manager / Tuyển dụng IT',                1), -- id = 2
(4, N'TS. Lê Hoàng Cường',      N'Trí tuệ nhân tạo & Data Science',            1), -- id = 3
(5, N'Cô Phạm Minh Dung',       N'Kỹ năng giao tiếp & Phỏng vấn quốc tế',      1); -- id = 4

-- 4. ConsultationPackages (Id tự tăng từ 1 -> 6)
INSERT INTO ConsultationPackages (category_id, name, image, price, duration, description, active) VALUES
(1, N'Tư vấn lộ trình Java Spring Boot 1-1',               'pkg-java.jpg',    350000.00, 60, N'Đánh giá năng lực hiện tại và xây dựng lộ trình trở thành lập trình viên Java Backend thực chiến.', 1),
(2, N'Sửa CV & Phỏng vấn thử vị trí Intern/Fresher',       'pkg-cv.jpg',      250000.00, 45, N'Chỉnh sửa chi tiết CV chuẩn ATS và thực hành phỏng vấn thử 1-1 cùng HR Manager.', 1),
(1, N'Định hướng chuyên ngành AI & Dữ liệu',               'pkg-ai.jpg',      500000.00, 90, N'Giải đáp thắc mắc về cơ hội nghề nghiệp mảng AI, Data Analyst và hướng dẫn chọn đề tài tốt nghiệp.', 1),
(3, N'Chiến lược học tốt và vượt qua kỳ Bảo vệ ASM',       'pkg-study.jpg',   150000.00, 45, N'Hướng dẫn cách tổ chức source code, đọc hiểu luồng MVC và kỹ năng trả lời câu hỏi bảo vệ.', 1),
(4, N'Luyện phỏng vấn Tiếng Anh chuyên ngành IT',          'pkg-english.jpg', 400000.00, 60, N'Rèn luyện phản xạ trả lời các câu hỏi tình huống bằng tiếng Anh khi ứng tuyển công ty đa quốc gia.', 1),
(3, N'Tư vấn chuyển ngành sang Lập trình Web',             'pkg-web.jpg',     300000.00, 60, N'Dành cho sinh viên trái ngành hoặc muốn bắt đầu lại từ gốc với lộ trình cá nhân hóa.', 0);

-- 5. Bookings (Sinh viên id = 6 đặt lịch)
INSERT INTO Bookings (account_id, booking_date, status, note) VALUES
(6, GETDATE(), 'CONFIRMED', N'Em muốn nhờ thầy định hướng lộ trình làm dự án Spring Boot MVC.');

-- 6. BookingDetails
INSERT INTO BookingDetails (booking_id, package_id, consultant_id, price, preferred_date, preferred_time, paid) VALUES
(1, 1, 1, 350000.00, DATEADD(DAY, 3, GETDATE()), N'09:00 - 10:00', 1);
GO