CREATE DATABASE GameCardStore;
GO

USE GameCardStore;
GO

CREATE TABLE USERS (
    MaNguoiDung INT IDENTITY(1,1) PRIMARY KEY,
    TenDangNhap VARCHAR(50) NOT NULL UNIQUE,
    MatKhau VARCHAR(255) NOT NULL,
    Email VARCHAR(100) NOT NULL UNIQUE,
    VaiTro NVARCHAR(20) NOT NULL CHECK (VaiTro IN (N'USER', N'ADMIN')) DEFAULT N'USER'
);
GO

CREATE TABLE CATEGORY (
    MaLoaiThe INT IDENTITY(1,1) PRIMARY KEY,
    TenLoaiThe VARCHAR(100) NOT NULL
);
GO

CREATE TABLE PRODUCT (
    MaThe INT IDENTITY(1,1) PRIMARY KEY,
    TenThe VARCHAR(100) NOT NULL,
    MenhGia DECIMAL(18,2) NOT NULL,
    HinhAnh VARCHAR(255),
    MaLoaiThe INT,
    FOREIGN KEY (MaLoaiThe) REFERENCES CATEGORY	(MaLoaiThe)
        ON DELETE SET NULL
        ON UPDATE CASCADE
);
GO

CREATE TABLE ORDERS (
    MaDonHang INT IDENTITY(1,1) PRIMARY KEY,
    MaNguoiDung INT NOT NULL,
    NgayDat DATETIME DEFAULT GETDATE(),
    TongTien DECIMAL(18,2) NOT NULL,
    TrangThai NVARCHAR(20) NOT NULL
        CHECK (TrangThai IN (N'CHO_XU_LY', N'DA_THANH_TOAN', N'DA_HUY'))
        DEFAULT N'CHO_XU_LY',

    FOREIGN KEY (MaNguoiDung) REFERENCES USERS(MaNguoiDung)
        ON DELETE CASCADE
        ON UPDATE CASCADE
);
GO

CREATE TABLE ORDERDETAIL (
    MaChiTiet INT IDENTITY(1,1) PRIMARY KEY,
    MaDonHang INT NOT NULL,
    MaThe INT NOT NULL,
    SoLuong INT NOT NULL CHECK (SoLuong > 0),
    DonGia DECIMAL(18,2) NOT NULL,

    FOREIGN KEY (MaDonHang) REFERENCES ORDERS(MaDonHang)
        ON DELETE CASCADE
        ON UPDATE CASCADE,

    FOREIGN KEY (MaThe) REFERENCES PRODUCT(MaThe)
        ON DELETE CASCADE
        ON UPDATE CASCADE
);
GO

INSERT INTO USERS (TenDangNhap, MatKhau, Email, VaiTro)
VALUES
('lean2005', '@Hoangan2005', 'lehoangan200504@gmail.com', N'USER'),
('hoangan123', '@Lehoangan123', 'lehoangan1128@gmail.com', N'USER');

INSERT INTO CATEGORY (TenLoaiThe)
VALUES
(N'Thẻ Garena'),
(N'Thẻ Zing'),
(N'Thẻ Gate');

INSERT INTO PRODUCT (TenThe, MenhGia, HinhAnh, MaLoaiThe)
VALUES
(N'Thẻ Garena 50K', 50000, 'garena 50k.jpg', 12),
(N'Thẻ Garena 100K', 100000, 'garena 100k.jpg', 12),
(N'Thẻ Zing 100K', 100000, 'zing 100k.jpg', 13),
(N'Thẻ Garena 20K', 20000, 'garena 20k.jpg', 12),
(N'Thẻ gate', 200000, 'gate.jpg', 14);

INSERT INTO ORDERS (MaNguoiDung, TongTien, TrangThai)
VALUES
(1, 100000, N'CHO_XU_LY'),      
(2, 50000, N'DA_THANH_TOAN'),
(2, 100000, N'CHO_XU_LY');      

INSERT INTO ORDERDETAIL (MaDonHang, MaThe, SoLuong, DonGia)
VALUES
-- Đơn hàng 7 (MaNguoiDung = 1, TongTien = 100000)
(7, 10, 1, 100000),   -- Thẻ Garena 100K x1

-- Đơn hàng 8 (MaNguoiDung = 2, TongTien = 50000)
(8, 9, 1, 50000),     -- Thẻ Garena 50K x1

-- Đơn hàng 9 (MaNguoiDung = 2, TongTien = 100000)
(9, 10, 1, 100000);   -- Thẻ Garena 100K x1


SELECT * FROM USERS;
SELECT * FROM CATEGORY;
SELECT * FROM PRODUCT;
SELECT * FROM ORDERS;
SELECT * FROM ORDERDETAIL;
SELECT TOP 1 * FROM ORDERDETAIL;
