package com.perpustakaan.model;

public class Anggota {
    private int id;
    private String nomorAnggota;
    private String nama;
    private String alamat;
    private String telepon;
    private String email;
    
    public Anggota() {}
    
    public Anggota(int id, String nomorAnggota, String nama, String alamat, String telepon) {
        this.id = id;
        this.nomorAnggota = nomorAnggota;
        this.nama = nama;
        this.alamat = alamat;
        this.telepon = telepon;
    }
    
    // Getters and Setters
    public int getId() { 
        return id; 
    }
    
    public void setId(int id) { 
        this.id = id; 
    }
    
    public String getNomorAnggota() { 
        return nomorAnggota; 
    }
    
    public void setNomorAnggota(String nomorAnggota) { 
        this.nomorAnggota = nomorAnggota; 
    }
    
    public String getNama() { 
        return nama; 
    }
    
    public void setNama(String nama) { 
        this.nama = nama; 
    }
    
    public String getAlamat() { 
        return alamat; 
    }
    
    public void setAlamat(String alamat) { 
        this.alamat = alamat; 
    }
    
    public String getTelepon() { 
        return telepon; 
    }
    
    public void setTelepon(String telepon) { 
        this.telepon = telepon; 
    }
    
    public String getEmail() { 
        return email; 
    }
    
    public void setEmail(String email) { 
        this.email = email; 
    }
}