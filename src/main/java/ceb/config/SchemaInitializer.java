package ceb.config;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.Random;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.CommandLineRunner;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import ceb.security.CardCryptoService;

/**
 * Idempotent SQL Server schema migration and initial game card vault seeding.
 * Preserves existing data in GameCardStore while adding missing v2.0 tables and columns.
 */
@Component
public class SchemaInitializer implements CommandLineRunner {

    @Autowired
    private JdbcTemplate jdbc;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private CardCryptoService cardCrypto;

    @Override
    public void run(String... args) {
        migrateColumns();
        createTables();
        fixBrokenDiacritics();
        seedAdminAndWallets();
        seedVouchers();
        seedSampleCardVault();
    }

    private void migrateColumns() {
        // USERS extensions
        execIgnoreIfExists("IF COL_LENGTH('USERS', 'SoDuVi') IS NULL ALTER TABLE USERS ADD SoDuVi DECIMAL(18,2) NOT NULL DEFAULT 500000");
        execIgnoreIfExists("IF COL_LENGTH('USERS', 'TrangThai') IS NULL ALTER TABLE USERS ADD TrangThai VARCHAR(20) NOT NULL DEFAULT 'ACTIVE'");
        execIgnoreIfExists("IF COL_LENGTH('USERS', 'NgayTao') IS NULL ALTER TABLE USERS ADD NgayTao DATETIME NOT NULL DEFAULT GETDATE()");

        // Widen MatKhau for BCrypt (60 chars)
        execIgnoreIfExists("ALTER TABLE USERS ALTER COLUMN MatKhau VARCHAR(255) NOT NULL");

        // CATEGORY extensions
        execIgnoreIfExists("ALTER TABLE CATEGORY ALTER COLUMN TenLoaiThe NVARCHAR(150) NOT NULL");
        execIgnoreIfExists("IF COL_LENGTH('CATEGORY', 'NhaPhatHanh') IS NULL ALTER TABLE CATEGORY ADD NhaPhatHanh NVARCHAR(100) NULL");
        execIgnoreIfExists("IF COL_LENGTH('CATEGORY', 'MoTa') IS NULL ALTER TABLE CATEGORY ADD MoTa NVARCHAR(500) NULL");

        // PRODUCT extensions
        execIgnoreIfExists("ALTER TABLE PRODUCT ALTER COLUMN TenThe NVARCHAR(150) NOT NULL");
        execIgnoreIfExists("IF COL_LENGTH('PRODUCT', 'GiaBan') IS NULL ALTER TABLE PRODUCT ADD GiaBan DECIMAL(18,2) NULL");
        execIgnoreIfExists("IF COL_LENGTH('PRODUCT', 'NhaPhatHanh') IS NULL ALTER TABLE PRODUCT ADD NhaPhatHanh NVARCHAR(100) NULL");
        execIgnoreIfExists("IF COL_LENGTH('PRODUCT', 'MoTa') IS NULL ALTER TABLE PRODUCT ADD MoTa NVARCHAR(500) NULL");
        execIgnoreIfExists("IF COL_LENGTH('PRODUCT', 'NguongCanhBao') IS NULL ALTER TABLE PRODUCT ADD NguongCanhBao INT NOT NULL DEFAULT 5");
        execIgnoreIfExists("IF COL_LENGTH('PRODUCT', 'TrangThai') IS NULL ALTER TABLE PRODUCT ADD TrangThai BIT NOT NULL DEFAULT 1");

        // ORDERS extensions
        execIgnoreIfExists("IF COL_LENGTH('ORDERS', 'OrderCode') IS NULL ALTER TABLE ORDERS ADD OrderCode VARCHAR(30) NULL");
        execIgnoreIfExists("IF COL_LENGTH('ORDERS', 'GiamGia') IS NULL ALTER TABLE ORDERS ADD GiamGia DECIMAL(18,2) NOT NULL DEFAULT 0");
        execIgnoreIfExists("IF COL_LENGTH('ORDERS', 'VoucherCode') IS NULL ALTER TABLE ORDERS ADD VoucherCode VARCHAR(50) NULL");
        execIgnoreIfExists("IF COL_LENGTH('ORDERS', 'PaymentMethod') IS NULL ALTER TABLE ORDERS ADD PaymentMethod VARCHAR(30) NOT NULL DEFAULT 'WALLET'");

        // Drop legacy restrictive CHECK constraint on ORDERS.TrangThai if present and replace with v2.0 constraint
        execIgnoreIfExists("""
            DECLARE @ckName NVARCHAR(200);
            SELECT @ckName = cc.name
            FROM sys.check_constraints cc
            JOIN sys.columns c ON cc.parent_object_id = c.object_id AND cc.parent_column_id = c.column_id
            WHERE cc.parent_object_id = OBJECT_ID('ORDERS') AND c.name = 'TrangThai' AND cc.name <> 'CK_ORDERS_TrangThai_V2';
            IF @ckName IS NOT NULL EXEC('ALTER TABLE ORDERS DROP CONSTRAINT [' + @ckName + ']');
            IF NOT EXISTS (SELECT 1 FROM sys.check_constraints WHERE name = 'CK_ORDERS_TrangThai_V2')
            ALTER TABLE ORDERS ADD CONSTRAINT CK_ORDERS_TrangThai_V2 CHECK (TrangThai IN (
                N'PENDING', N'PENDING_PAYMENT', N'PAID', N'DELIVERED', N'REFUNDED', N'CANCELLED',
                N'CHO_XU_LY', N'DA_THANH_TOAN', N'DA_HUY'
            ));
            """);
    }

    private void createTables() {
        execIgnoreIfExists("""
            IF OBJECT_ID('CARD_BATCH', 'U') IS NULL
            CREATE TABLE CARD_BATCH (
                MaLo INT IDENTITY(1,1) PRIMARY KEY,
                MaThe INT NOT NULL,
                NhaCungCap NVARCHAR(150) NOT NULL,
                SoLuong INT NOT NULL,
                GiaNhap DECIMAL(18,2) NOT NULL,
                NguoiNhap VARCHAR(100) NOT NULL,
                NgayNhap DATETIME NOT NULL DEFAULT GETDATE(),
                GhiChu NVARCHAR(500) NULL,
                CONSTRAINT FK_CardBatch_Product FOREIGN KEY (MaThe) REFERENCES PRODUCT(MaThe) ON DELETE CASCADE
            )
            """);

        execIgnoreIfExists("""
            IF OBJECT_ID('CARD_CODE', 'U') IS NULL
            CREATE TABLE CARD_CODE (
                MaCode BIGINT IDENTITY(1,1) PRIMARY KEY,
                MaThe INT NOT NULL,
                MaLo INT NOT NULL,
                SerialNumber VARCHAR(80) NOT NULL UNIQUE,
                PinEncrypted VARCHAR(500) NOT NULL,
                PinHash VARCHAR(100) NOT NULL UNIQUE,
                TrangThai VARCHAR(20) NOT NULL DEFAULT 'AVAILABLE',
                HanSuDung DATETIME NULL,
                ReservedOrderId INT NULL,
                ReservedUntil DATETIME NULL,
                CONSTRAINT FK_CardCode_Product FOREIGN KEY (MaThe) REFERENCES PRODUCT(MaThe),
                CONSTRAINT FK_CardCode_Batch FOREIGN KEY (MaLo) REFERENCES CARD_BATCH(MaLo) ON DELETE CASCADE
            )
            """);

        execIgnoreIfExists("""
            IF OBJECT_ID('ORDER_DELIVERED_CARD', 'U') IS NULL
            CREATE TABLE ORDER_DELIVERED_CARD (
                Id INT IDENTITY(1,1) PRIMARY KEY,
                MaChiTiet INT NOT NULL,
                MaCode BIGINT NOT NULL UNIQUE,
                NgayGiao DATETIME NOT NULL DEFAULT GETDATE(),
                CONSTRAINT FK_Delivered_Detail FOREIGN KEY (MaChiTiet) REFERENCES ORDERDETAIL(MaChiTiet) ON DELETE CASCADE,
                CONSTRAINT FK_Delivered_Code FOREIGN KEY (MaCode) REFERENCES CARD_CODE(MaCode)
            )
            """);

        execIgnoreIfExists("""
            IF OBJECT_ID('WALLET_TRANSACTION', 'U') IS NULL
            CREATE TABLE WALLET_TRANSACTION (
                MaGiaoDich INT IDENTITY(1,1) PRIMARY KEY,
                MaNguoiDung INT NOT NULL,
                LoaiGiaoDich VARCHAR(30) NOT NULL,
                SoTien DECIMAL(18,2) NOT NULL,
                SoDuSau DECIMAL(18,2) NOT NULL,
                MoTa NVARCHAR(300) NULL,
                NgayTao DATETIME NOT NULL DEFAULT GETDATE(),
                CONSTRAINT FK_WalletTx_User FOREIGN KEY (MaNguoiDung) REFERENCES USERS(MaNguoiDung) ON DELETE CASCADE
            )
            """);

        execIgnoreIfExists("""
            IF OBJECT_ID('VOUCHER', 'U') IS NULL
            CREATE TABLE VOUCHER (
                MaVoucher INT IDENTITY(1,1) PRIMARY KEY,
                Code VARCHAR(50) NOT NULL UNIQUE,
                LoaiGiam VARCHAR(20) NOT NULL DEFAULT 'PERCENT',
                GiaTriGiam DECIMAL(18,2) NOT NULL,
                DonToiThieu DECIMAL(18,2) NOT NULL DEFAULT 0,
                SoLuotConLai INT NOT NULL DEFAULT 100,
                HanSuDung DATETIME NULL,
                TrangThai BIT NOT NULL DEFAULT 1
            )
            """);

        execIgnoreIfExists("""
            IF OBJECT_ID('SUPPORT_TICKET', 'U') IS NULL
            CREATE TABLE SUPPORT_TICKET (
                MaTicket INT IDENTITY(1,1) PRIMARY KEY,
                MaNguoiDung INT NOT NULL,
                MaDonHang INT NULL,
                MaCode BIGINT NULL,
                TieuDe NVARCHAR(200) NOT NULL,
                NoiDung NVARCHAR(1000) NOT NULL,
                TrangThai VARCHAR(30) NOT NULL DEFAULT 'OPEN',
                PhanHoiAdmin NVARCHAR(1000) NULL,
                NgayTao DATETIME NOT NULL DEFAULT GETDATE(),
                CONSTRAINT FK_Ticket_User FOREIGN KEY (MaNguoiDung) REFERENCES USERS(MaNguoiDung) ON DELETE CASCADE
            )
            """);

        execIgnoreIfExists("""
            IF OBJECT_ID('AUDIT_LOG', 'U') IS NULL
            CREATE TABLE AUDIT_LOG (
                Id BIGINT IDENTITY(1,1) PRIMARY KEY,
                NguoiThucHien VARCHAR(100) NOT NULL,
                HanhDong VARCHAR(80) NOT NULL,
                ChiTiet NVARCHAR(1000) NULL,
                NgayTao DATETIME NOT NULL DEFAULT GETDATE()
            )
            """);
    }

    private void fixBrokenDiacritics() {
        // Fix any '?' placeholders created earlier when columns were VARCHAR
        jdbc.update("UPDATE CATEGORY SET TenLoaiThe = N'Thẻ Garena', NhaPhatHanh = N'Garena' WHERE MaLoaiThe = 12 AND (TenLoaiThe LIKE '%?%' OR NhaPhatHanh IS NULL)");
        jdbc.update("UPDATE CATEGORY SET TenLoaiThe = N'Thẻ Zing', NhaPhatHanh = N'VNG' WHERE MaLoaiThe = 13 AND (TenLoaiThe LIKE '%?%' OR NhaPhatHanh IS NULL)");
        jdbc.update("UPDATE CATEGORY SET TenLoaiThe = N'Thẻ Gate', NhaPhatHanh = N'FPT Online' WHERE MaLoaiThe = 14 AND (TenLoaiThe LIKE '%?%' OR NhaPhatHanh IS NULL)");

        // Backfill discounted sale prices & descriptions for products that don't have them yet
        jdbc.update("""
            UPDATE p
            SET GiaBan = ROUND(p.MenhGia * 0.96, -2),
                NhaPhatHanh = COALESCE(p.NhaPhatHanh, c.NhaPhatHanh, N'GameCard Official'),
                MoTa = COALESCE(p.MoTa, N'Thẻ nạp game chính hãng, giao mã Serial & PIN tự động 24/7 ngay sau thanh toán.')
            FROM PRODUCT p
            LEFT JOIN CATEGORY c ON p.MaLoaiThe = c.MaLoaiThe
            WHERE p.GiaBan IS NULL
            """);
    }

    private void seedAdminAndWallets() {
        Integer adminCount = jdbc.queryForObject(
                "SELECT COUNT(*) FROM USERS WHERE VaiTro = 'ADMIN'", Integer.class);
        if (adminCount == null || adminCount == 0) {
            String hashed = passwordEncoder.encode("Admin@123");
            jdbc.update(
                    "INSERT INTO USERS (TenDangNhap, MatKhau, Email, VaiTro, SoDuVi, TrangThai) VALUES (?, ?, ?, 'ADMIN', 5000000, 'ACTIVE')",
                    "admin", hashed, "admin@gamecard.vn");
        }
    }

    private void seedVouchers() {
        Integer count = jdbc.queryForObject("SELECT COUNT(*) FROM VOUCHER", Integer.class);
        if (count != null && count > 0) {
            return;
        }
        LocalDateTime exp = LocalDateTime.now().plusYears(1);
        jdbc.update("INSERT INTO VOUCHER (Code, LoaiGiam, GiaTriGiam, DonToiThieu, SoLuotConLai, HanSuDung, TrangThai) VALUES ('GAMECARD10', 'PERCENT', 10, 50000, 200, ?, 1)", exp);
        jdbc.update("INSERT INTO VOUCHER (Code, LoaiGiam, GiaTriGiam, DonToiThieu, SoLuotConLai, HanSuDung, TrangThai) VALUES ('TANTHU20K', 'FIXED', 20000, 100000, 100, ?, 1)", exp);
    }

    private void seedSampleCardVault() {
        List<Map<String, Object>> products = jdbc.queryForList("SELECT MaThe, TenThe, MenhGia FROM PRODUCT");
        Random random = new Random(2026);

        for (Map<String, Object> prod : products) {
            Integer maThe = ((Number) prod.get("MaThe")).intValue();
            Integer existingAvailable = jdbc.queryForObject(
                    "SELECT COUNT(*) FROM CARD_CODE WHERE MaThe = ? AND TrangThai = 'AVAILABLE'",
                    Integer.class, maThe);
            if (existingAvailable != null && existingAvailable > 0) {
                continue;
            }

            BigDecimal menhGia = (BigDecimal) prod.get("MenhGia");
            BigDecimal giaNhap = menhGia.multiply(new BigDecimal("0.92"));
            int qty = 10;

            jdbc.update(
                    "INSERT INTO CARD_BATCH (MaThe, NhaCungCap, SoLuong, GiaNhap, NguoiNhap, GhiChu) VALUES (?, ?, ?, ?, ?, ?)",
                    maThe, "NPP Chính Hãng VNPAY/Payoo", qty, giaNhap, "system",
                    "Lô khởi tạo tự động cho " + prod.get("TenThe"));

            Integer maLo = jdbc.queryForObject("SELECT TOP 1 MaLo FROM CARD_BATCH ORDER BY MaLo DESC", Integer.class);
            LocalDateTime expiry = LocalDateTime.now().plusYears(2);

            for (int i = 1; i <= qty; i++) {
                String serial = String.format("GC%03d%04d%04d", maThe, maLo, 1000 + random.nextInt(8999));
                String rawPin = String.format("%04d-%04d-%04d",
                        1000 + random.nextInt(9000),
                        1000 + random.nextInt(9000),
                        1000 + random.nextInt(9000));
                String encrypted = cardCrypto.encrypt(rawPin);
                String hash = cardCrypto.sha256(rawPin);

                jdbc.update(
                        "INSERT INTO CARD_CODE (MaThe, MaLo, SerialNumber, PinEncrypted, PinHash, TrangThai, HanSuDung) VALUES (?, ?, ?, ?, ?, 'AVAILABLE', ?)",
                        maThe, maLo, serial, encrypted, hash, expiry);
            }
        }
    }

    private void execIgnoreIfExists(String sql) {
        jdbc.execute(sql);
    }
}
