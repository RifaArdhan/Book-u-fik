package com.perpustakaan.database;

import java.sql.*;
import com.perpustakaan.model.Buku;
import com.perpustakaan.model.Peminjaman;
import com.perpustakaan.model.Anggota;
import java.util.ArrayList;
import java.util.List;

public class DatabaseHelper {
    private static final String DB_URL = "jdbc:sqlite:perpustakaan.db";
    
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(DB_URL);
    }
    
    public static void initializeDatabase() {
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {
            
            // Tabel Users untuk login
            String createUsersTable = 
                "CREATE TABLE IF NOT EXISTS users (" +
                "    id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "    username TEXT UNIQUE NOT NULL," +
                "    password TEXT NOT NULL," +
                "    nama_lengkap TEXT NOT NULL," +
                "    role TEXT DEFAULT 'user'," +
                "    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP" +
                ")";
            stmt.execute(createUsersTable);
            
            // Tabel Buku
            String createBukuTable = 
                "CREATE TABLE IF NOT EXISTS buku (" +
                "    id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "    kode_buku TEXT UNIQUE NOT NULL," +
                "    judul TEXT NOT NULL," +
                "    pengarang TEXT NOT NULL," +
                "    penerbit TEXT NOT NULL," +
                "    tahun_terbit INTEGER NOT NULL," +
                "    stok INTEGER NOT NULL DEFAULT 0," +
                "    kategori TEXT," +
                "    isbn TEXT," +
                "    deskripsi TEXT" +
                ")";
            stmt.execute(createBukuTable);
            
            // Tabel Anggota
            String createAnggotaTable = 
                "CREATE TABLE IF NOT EXISTS anggota (" +
                "    id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "    nomor_anggota TEXT UNIQUE NOT NULL," +
                "    nama TEXT NOT NULL," +
                "    alamat TEXT NOT NULL," +
                "    telepon TEXT NOT NULL," +
                "    email TEXT," +
                "    tanggal_daftar DATE DEFAULT CURRENT_DATE" +
                ")";
            stmt.execute(createAnggotaTable);
            
            // Tabel Peminjaman
            String createPeminjamanTable = 
                "CREATE TABLE IF NOT EXISTS peminjaman (" +
                "    id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "    id_buku INTEGER NOT NULL," +
                "    id_anggota INTEGER NOT NULL," +
                "    tanggal_pinjam DATE NOT NULL," +
                "    tanggal_kembali DATE," +
                "    status TEXT NOT NULL DEFAULT 'Dipinjam'," +
                "    FOREIGN KEY (id_buku) REFERENCES buku(id)," +
                "    FOREIGN KEY (id_anggota) REFERENCES anggota(id)" +
                ")";
            stmt.execute(createPeminjamanTable);
            
            // Insert default users
            insertDefaultUsers();
            
            // Insert sample data jika tabel masih kosong
            insertSampleDataIfEmpty();
            
            System.out.println("Database initialized successfully!");
            
        } catch (SQLException e) {
            System.err.println("Error initializing database: " + e.getMessage());
            e.printStackTrace();
        }
    }
    
    private static void insertDefaultUsers() {
        String checkUser = "SELECT COUNT(*) FROM users WHERE username = ?";
        String insertUser = "INSERT INTO users (username, password, nama_lengkap, role) VALUES (?, ?, ?, ?)";
        
        try (Connection conn = getConnection()) {
            
            // Insert Admin
            try (PreparedStatement checkStmt = conn.prepareStatement(checkUser)) {
                checkStmt.setString(1, "admin");
                ResultSet rs = checkStmt.executeQuery();
                
                if (rs.getInt(1) == 0) {
                    try (PreparedStatement insertStmt = conn.prepareStatement(insertUser)) {
                        insertStmt.setString(1, "admin");
                        insertStmt.setString(2, "admin123");
                        insertStmt.setString(3, "Administrator");
                        insertStmt.setString(4, "admin");
                        insertStmt.executeUpdate();
                        System.out.println("✓ Admin user created (username: admin, password: admin123)");
                    }
                }
            }
            
            // Insert Demo User
            try (PreparedStatement checkStmt = conn.prepareStatement(checkUser)) {
                checkStmt.setString(1, "demo");
                ResultSet rs = checkStmt.executeQuery();
                
                if (rs.getInt(1) == 0) {
                    try (PreparedStatement insertStmt = conn.prepareStatement(insertUser)) {
                        insertStmt.setString(1, "demo");
                        insertStmt.setString(2, "demo123");
                        insertStmt.setString(3, "Demo User");
                        insertStmt.setString(4, "user");
                        insertStmt.executeUpdate();
                        System.out.println("✓ Demo user created (username: demo, password: demo123)");
                    }
                }
            }
            
        } catch (SQLException e) {
            System.err.println("Error inserting default users: " + e.getMessage());
        }
    }
    
    /**
     * Verifikasi login user
     * @param username Username
     * @param password Password
     * @return true jika login berhasil, false jika gagal
     */
    public static boolean verifyLogin(String username, String password) {
        String query = "SELECT password FROM users WHERE username = ?";
        
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            
            pstmt.setString(1, username);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                String storedPassword = rs.getString("password");
                // Dalam produksi, gunakan password hashing (BCrypt, dll)
                return storedPassword.equals(password);
            }
            
            return false;
            
        } catch (SQLException e) {
            System.err.println("Error verifying login: " + e.getMessage());
            return false;
        }
    }
    
    /**
     * Registrasi user baru
     */
    public static boolean registerUser(String username, String password, String namaLengkap) {
        String query = "INSERT INTO users (username, password, nama_lengkap, role) VALUES (?, ?, ?, 'user')";
        
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            
            pstmt.setString(1, username);
            pstmt.setString(2, password); // Dalam produksi, hash password terlebih dahulu
            pstmt.setString(3, namaLengkap);
            pstmt.executeUpdate();
            
            return true;
            
        } catch (SQLException e) {
            System.err.println("Error registering user: " + e.getMessage());
            return false;
        }
    }
    
    private static void insertSampleDataIfEmpty() {
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement()) {
            
            // Cek apakah tabel buku kosong
            ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM buku");
            if (rs.getInt(1) == 0) {
                // Insert sample books dengan kode_buku
                String[] sampleBooks = {
                    "INSERT INTO buku (kode_buku, judul, pengarang, penerbit, tahun_terbit, stok, kategori, isbn, deskripsi) VALUES " +
                    "('BK001', 'Laskar Pelangi', 'Andrea Hirata', 'Bentang Pustaka', '2005', '5', 'Fiksi', '978-979-3062-79-2', 'Novel tentang perjuangan anak-anak di Belitung')",
                    
                    "INSERT INTO buku (kode_buku, judul, pengarang, penerbit, tahun_terbit, stok, kategori, isbn, deskripsi) VALUES " +
                    "('BK002', 'Bumi Manusia', 'Pramoedya Ananta Toer', 'Hasta Mitra', '1980', '3', 'Fiksi', '978-979-4150-11-1', 'Novel sejarah Indonesia')",
                    
                    "INSERT INTO buku (kode_buku, judul, pengarang, penerbit, tahun_terbit, stok, kategori, isbn, deskripsi) VALUES " +
                    "('BK003', 'Perahu Kertas', 'Dee Lestari', 'Bentang Pustaka', '2009', '4', 'Fiksi', '978-979-3062-87-7', 'Novel romantis tentang mimpi dan cinta')",
                    
                    "INSERT INTO buku (kode_buku, judul, pengarang, penerbit, tahun_terbit, stok, kategori, isbn, deskripsi) VALUES " +
                    "('BK004', 'Negeri 5 Menara', 'Ahmad Fuadi', 'Gramedia', '2009', '6', 'Fiksi', '978-979-22-4717-8', 'Kisah inspiratif santri di pesantren')",
                    
                    "INSERT INTO buku (kode_buku, judul, pengarang, penerbit, tahun_terbit, stok, kategori, isbn, deskripsi) VALUES " +
                    "('BK005', 'Sang Pemimpi', 'Andrea Hirata', 'Bentang Pustaka', '2006', '4', 'Fiksi', '978-979-3062-83-9', 'Sekuel Laskar Pelangi')",
                    
                    "INSERT INTO buku (kode_buku, judul, pengarang, penerbit, tahun_terbit, stok, kategori, isbn, deskripsi) VALUES " +
                    "('BK006', 'The Psychology of Money', 'Morgan Housel', 'Harriman House', '2020', '5', 'Non-Fiksi', '978-0-85719-698-9', 'Buku tentang psikologi keuangan')",
                    
                    "INSERT INTO buku (kode_buku, judul, pengarang, penerbit, tahun_terbit, stok, kategori, isbn, deskripsi) VALUES " +
                    "('BK007', 'Atomic Habits', 'James Clear', 'Avery', '2018', '7', 'Non-Fiksi', '978-0-7352-1129-2', 'Panduan membangun kebiasaan baik')",
                    
                    "INSERT INTO buku (kode_buku, judul, pengarang, penerbit, tahun_terbit, stok, kategori, isbn, deskripsi) VALUES " +
                    "('BK008', 'Sapiens', 'Yuval Noah Harari', 'Harper', '2015', '3', 'Non-Fiksi', '978-0-06-231609-7', 'Sejarah singkat umat manusia')"
                };
                
                for (String sql : sampleBooks) {
                    stmt.executeUpdate(sql);
                }
                
                System.out.println("✓ Sample books inserted successfully!");
            }
            
            // Cek apakah tabel anggota kosong
            rs = stmt.executeQuery("SELECT COUNT(*) FROM anggota");
            if (rs.getInt(1) == 0) {
                String[] sampleMembers = {
                    "INSERT INTO anggota (nomor_anggota, nama, alamat, telepon, email) VALUES " +
                    "('AGT001', 'Budi Santoso', 'Jl. Merdeka No. 10, Jakarta', '08123456789', 'budi@email.com')",
                    
                    "INSERT INTO anggota (nomor_anggota, nama, alamat, telepon, email) VALUES " +
                    "('AGT002', 'Siti Nurhaliza', 'Jl. Sudirman No. 20, Bandung', '08234567890', 'siti@email.com')",
                    
                    "INSERT INTO anggota (nomor_anggota, nama, alamat, telepon, email) VALUES " +
                    "('AGT003', 'Ahmad Yani', 'Jl. Gatot Subroto No. 30, Surabaya', '08345678901', 'ahmad@email.com')"
                };
                
                for (String sql : sampleMembers) {
                    stmt.executeUpdate(sql);
                }
                
                System.out.println("✓ Sample members inserted successfully!");
            }
            
        } catch (SQLException e) {
            System.err.println("Error inserting sample data: " + e.getMessage());
        }
    }
    
    // ==================== CRUD BUKU ====================
    
    public static List<Buku> getAllBuku() {
        List<Buku> bukuList = new ArrayList<>();
        String query = "SELECT * FROM buku ORDER BY judul";
        
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            
            while (rs.next()) {
                Buku buku = new Buku(
                    rs.getInt("id"),
                    rs.getString("kode_buku"),
                    rs.getString("judul"),
                    rs.getString("pengarang"),
                    rs.getString("penerbit"),
                    rs.getInt("tahun_terbit"),
                    rs.getInt("stok")
                );
                
                // Set optional fields jika ada
                try {
                    buku.setKategori(rs.getString("kategori"));
                    buku.setIsbn(rs.getString("isbn"));
                    buku.setDeskripsi(rs.getString("deskripsi"));
                } catch (SQLException e) {
                    // Kolom optional mungkin tidak ada di schema lama
                }
                
                bukuList.add(buku);
            }
            
        } catch (SQLException e) {
            System.err.println("Error getting all books: " + e.getMessage());
        }
        
        return bukuList;
    }
    
    public static boolean insertBuku(Buku buku) {
        String query = "INSERT INTO buku (kode_buku, judul, pengarang, penerbit, tahun_terbit, stok, kategori, isbn, deskripsi) " +
                      "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            
            pstmt.setString(1, buku.getKodeBuku());
            pstmt.setString(2, buku.getJudul());
            pstmt.setString(3, buku.getPengarang());
            pstmt.setString(4, buku.getPenerbit());
            pstmt.setInt(5, buku.getTahunTerbit());
            pstmt.setInt(6, buku.getStok());
            pstmt.setString(7, buku.getKategori());
            pstmt.setString(8, buku.getIsbn());
            pstmt.setString(9, buku.getDeskripsi());
            
            pstmt.executeUpdate();
            return true;
            
        } catch (SQLException e) {
            System.err.println("Error inserting book: " + e.getMessage());
            return false;
        }
    }
    
    public static boolean updateBuku(Buku buku) {
        String query = "UPDATE buku SET kode_buku=?, judul=?, pengarang=?, penerbit=?, " +
                      "tahun_terbit=?, stok=?, kategori=?, isbn=?, deskripsi=? WHERE id=?";
        
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            
            pstmt.setString(1, buku.getKodeBuku());
            pstmt.setString(2, buku.getJudul());
            pstmt.setString(3, buku.getPengarang());
            pstmt.setString(4, buku.getPenerbit());
            pstmt.setInt(5, buku.getTahunTerbit());
            pstmt.setInt(6, buku.getStok());
            pstmt.setString(7, buku.getKategori());
            pstmt.setString(8, buku.getIsbn());
            pstmt.setString(9, buku.getDeskripsi());
            pstmt.setInt(10, buku.getId());
            
            pstmt.executeUpdate();
            return true;
            
        } catch (SQLException e) {
            System.err.println("Error updating book: " + e.getMessage());
            return false;
        }
    }
    
    public static boolean deleteBuku(int id) {
        String query = "DELETE FROM buku WHERE id=?";
        
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            
            pstmt.setInt(1, id);
            pstmt.executeUpdate();
            return true;
            
        } catch (SQLException e) {
            System.err.println("Error deleting book: " + e.getMessage());
            return false;
        }
    }
    
    // ==================== CRUD ANGGOTA ====================
    
    public static List<Anggota> getAllAnggota() {
        List<Anggota> anggotaList = new ArrayList<>();
        String query = "SELECT * FROM anggota ORDER BY nama";
        
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            
            while (rs.next()) {
                Anggota anggota = new Anggota(
                    rs.getInt("id"),
                    rs.getString("nomor_anggota"),
                    rs.getString("nama"),
                    rs.getString("alamat"),
                    rs.getString("telepon")
                );
                
                // Set email jika ada
                try {
                    String email = rs.getString("email");
                    if (email != null) {
                        anggota.setEmail(email);
                    }
                } catch (SQLException e) {
                    // Email mungkin tidak ada di schema lama
                }
                
                anggotaList.add(anggota);
            }
            
        } catch (SQLException e) {
            System.err.println("Error getting all members: " + e.getMessage());
        }
        
        return anggotaList;
    }
    
    public static boolean insertAnggota(Anggota anggota) {
        String query = "INSERT INTO anggota (nomor_anggota, nama, alamat, telepon, email) VALUES (?, ?, ?, ?, ?)";
        
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            
            pstmt.setString(1, anggota.getNomorAnggota());
            pstmt.setString(2, anggota.getNama());
            pstmt.setString(3, anggota.getAlamat());
            pstmt.setString(4, anggota.getTelepon());
            pstmt.setString(5, anggota.getEmail() != null ? anggota.getEmail() : "");
            
            pstmt.executeUpdate();
            return true;
            
        } catch (SQLException e) {
            System.err.println("Error inserting member: " + e.getMessage());
            return false;
        }
    }
    
    public static boolean updateAnggota(Anggota anggota) {
        String query = "UPDATE anggota SET nomor_anggota=?, nama=?, alamat=?, telepon=?, email=? WHERE id=?";
        
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            
            pstmt.setString(1, anggota.getNomorAnggota());
            pstmt.setString(2, anggota.getNama());
            pstmt.setString(3, anggota.getAlamat());
            pstmt.setString(4, anggota.getTelepon());
            pstmt.setString(5, anggota.getEmail() != null ? anggota.getEmail() : "");
            pstmt.setInt(6, anggota.getId());
            
            pstmt.executeUpdate();
            return true;
            
        } catch (SQLException e) {
            System.err.println("Error updating member: " + e.getMessage());
            return false;
        }
    }
    
    public static boolean deleteAnggota(int id) {
        String query = "DELETE FROM anggota WHERE id=?";
        
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            
            pstmt.setInt(1, id);
            pstmt.executeUpdate();
            return true;
            
        } catch (SQLException e) {
            System.err.println("Error deleting member: " + e.getMessage());
            return false;
        }
    }
    
    // ==================== CRUD PEMINJAMAN ====================
    
    public static List<Peminjaman> getAllPeminjaman() {
        List<Peminjaman> peminjamanList = new ArrayList<>();
        String query = 
            "SELECT p.*, b.judul, a.nama " + 
            "FROM peminjaman p " + 
            "JOIN buku b ON p.id_buku = b.id " + 
            "JOIN anggota a ON p.id_anggota = a.id " + 
            "ORDER BY p.tanggal_pinjam DESC";
        
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            
            while (rs.next()) {
                Peminjaman peminjaman = new Peminjaman(
                    rs.getString("id"),
                    rs.getString("id_buku"),
                    rs.getString("id_anggota"),
                    rs.getString("tanggal_pinjam"),
                    rs.getString("tanggal_kembali"),
                    rs.getString("status")
                );
                peminjaman.setJudulBuku(rs.getString("judul"));
                peminjaman.setNamaAnggota(rs.getString("nama"));
                peminjamanList.add(peminjaman);
            }
            
        } catch (SQLException e) {
            System.err.println("Error getting all loans: " + e.getMessage());
        }
        
        return peminjamanList;
    }
    
    public static boolean insertPeminjaman(Peminjaman peminjaman) {
        String query = "INSERT INTO peminjaman (id_buku, id_anggota, tanggal_pinjam, status) VALUES (?, ?, ?, ?)";
        
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            
            pstmt.setInt(1, peminjaman.getIdBuku());
            pstmt.setInt(2, peminjaman.getIdAnggota());
            pstmt.setString(3, peminjaman.getTanggalPinjam());
            pstmt.setString(4, peminjaman.getStatus());
            
            pstmt.executeUpdate();
            
            // Update stok buku (kurangi 1)
            updateStokBuku(peminjaman.getIdBuku(), -1);
            
            return true;
            
        } catch (SQLException e) {
            System.err.println("Error inserting loan: " + e.getMessage());
            return false;
        }
    }
    
    public static boolean updatePeminjaman(Peminjaman peminjaman) {
        String query = "UPDATE peminjaman SET tanggal_kembali=?, status=? WHERE id=?";
        
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            
            pstmt.setString(1, peminjaman.getTanggalKembali());
            pstmt.setString(2, peminjaman.getStatus());
            pstmt.setString(3, peminjaman.getId());
            
            pstmt.executeUpdate();
            
            // Jika status berubah menjadi Dikembalikan, update stok buku (tambah 1)
            if ("Dikembalikan".equals(peminjaman.getStatus())) {
                updateStokBuku(peminjaman.getIdBuku(), 1);
            }
            
            return true;
            
        } catch (SQLException e) {
            System.err.println("Error updating loan: " + e.getMessage());
            return false;
        }
    }
    
    public static boolean deletePeminjaman(int id) {
        String query = "DELETE FROM peminjaman WHERE id=?";
        
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            
            pstmt.setInt(1, id);
            pstmt.executeUpdate();
            return true;
            
        } catch (SQLException e) {
            System.err.println("Error deleting loan: " + e.getMessage());
            return false;
        }
    }
    
    private static void updateStokBuku(int idBuku, int delta) {
        String query = "UPDATE buku SET stok = stok + ? WHERE id = ?";
        
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            
            pstmt.setInt(1, delta);
            pstmt.setInt(2, idBuku);
            pstmt.executeUpdate();
            
        } catch (SQLException e) {
            System.err.println("Error updating book stock: " + e.getMessage());
        }
    }
    
    // ==================== STATISTIK DASHBOARD ====================
    
    public static int getTotalBuku() {
        String query = "SELECT COUNT(*) FROM buku";
        return getCount(query);
    }
    
    public static int getTotalAnggota() {
        String query = "SELECT COUNT(*) FROM anggota";
        return getCount(query);
    }
    
    public static int getTotalPeminjamanAktif() {
        String query = "SELECT COUNT(*) FROM peminjaman WHERE status = 'Dipinjam'";
        return getCount(query);
    }
    
    public static int getTotalStokBuku() {
        String query = "SELECT SUM(stok) FROM buku";
        return getCount(query);
    }
    
    private static int getCount(String query) {
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            
            if (rs.next()) {
                return rs.getInt(1);
            }
            
        } catch (SQLException e) {
            System.err.println("Error getting count: " + e.getMessage());
        }
        
        return 0;
    }
    
    // ==================== HELPER METHODS ====================
    
    /**
     * Generate nomor anggota otomatis
     */
    public static String generateNomorAnggota() {
        String query = "SELECT COUNT(*) FROM anggota";
        int count = getCount(query) + 1;
        return String.format("AGT%03d", count);
    }
    
    /**
     * Generate kode buku otomatis
     */
    public static String generateKodeBuku() {
        String query = "SELECT COUNT(*) FROM buku";
        int count = getCount(query) + 1;
        return String.format("BK%03d", count);
    }
    
    /**
     * Cek apakah buku tersedia untuk dipinjam
     */
    public static boolean isBukuTersedia(int idBuku) {
        String query = "SELECT stok FROM buku WHERE id = ?";
        
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            
            pstmt.setInt(1, idBuku);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return rs.getInt("stok") > 0;
            }
            
        } catch (SQLException e) {
            System.err.println("Error checking book availability: " + e.getMessage());
        }
        
        return false;
    }
    
    /**
     * Get buku by ID
     */
    public static Buku getBukuById(int id) {
        String query = "SELECT * FROM buku WHERE id = ?";
        
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            
            pstmt.setInt(1, id);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                Buku buku = new Buku(
                    rs.getInt("id"),
                    rs.getString("kode_buku"),
                    rs.getString("judul"),
                    rs.getString("pengarang"),
                    rs.getString("penerbit"),
                    rs.getInt("tahun_terbit"),
                    rs.getInt("stok")
                );
                
                try {
                    buku.setKategori(rs.getString("kategori"));
                    buku.setIsbn(rs.getString("isbn"));
                    buku.setDeskripsi(rs.getString("deskripsi"));
                } catch (SQLException e) {
                    // Optional fields
                }
                
                return buku;
            }
            
        } catch (SQLException e) {
            System.err.println("Error getting book by ID: " + e.getMessage());
        }
        
        return null;
    }
    
    /**
     * Get anggota by ID
     */
    public static Anggota getAnggotaById(int id) {
        String query = "SELECT * FROM anggota WHERE id = ?";
        
        try (Connection conn = getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            
            pstmt.setInt(1, id);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                Anggota anggota = new Anggota(
                    rs.getInt("id"),
                    rs.getString("nomor_anggota"),
                    rs.getString("nama"),
                    rs.getString("alamat"),
                    rs.getString("telepon")
                );
                
                try {
                    String email = rs.getString("email");
                    if (email != null) {
                        anggota.setEmail(email);
                    }
                } catch (SQLException e) {
                    // Optional field
                }
                
                return anggota;
            }
            
        } catch (SQLException e) {
            System.err.println("Error getting member by ID: " + e.getMessage());
        }
        
        return null;
    }
}