package com.perpustakaan.model;

public class Peminjaman {
    private String id;
    private String kodeBuku;
    private String judulBuku;
    private String peminjam;
    private String tanggalPinjam;
    private String status;
    
    public Peminjaman(String id, String kodeBuku, String judulBuku, String peminjam, String tanggalPinjam, String status) {
        this.id = id;
        this.kodeBuku = kodeBuku;
        this.judulBuku = judulBuku;
        this.peminjam = peminjam;
        this.tanggalPinjam = tanggalPinjam;
        this.status = status;
    }
    
    // Getters
    public String getId() { return id; }
    public String getKodeBuku() { return kodeBuku; }
    public String getJudulBuku() { return judulBuku; }
    public String getPeminjam() { return peminjam; }
    public String getTanggalPinjam() { return tanggalPinjam; }
    public String getStatus() { return status; }
    
    // Setters
    public void setId(String id) { this.id = id; }
    public void setKodeBuku(String kodeBuku) { this.kodeBuku = kodeBuku; }
    public void setJudulBuku(String judulBuku) { this.judulBuku = judulBuku; }
    public void setPeminjam(String peminjam) { this.peminjam = peminjam; }
    public void setTanggalPinjam(String tanggalPinjam) { this.tanggalPinjam = tanggalPinjam; }
    public void setStatus(String status) { this.status = status; }

    public int getIdBuku() {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }

    public String getTanggalKembali() {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }

    public int getIdAnggota() {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }

    public void setNamaAnggota(String string) {
        throw new UnsupportedOperationException("Not supported yet."); // Generated from nbfs://nbhost/SystemFileSystem/Templates/Classes/Code/GeneratedMethodBody
    }
}