package com.perpustakaan.model;

public class Buku {
    private int id;
    private String kodeBuku;
    private String judul;
    private String pengarang;
    private String penerbit;
    private int tahunTerbit;
    private int stok;
    private String kategori;
    private String isbn;
    private String deskripsi;
    
    public Buku() {}
    
    public Buku(int id, String kodeBuku, String judul, String pengarang, String penerbit, int tahunTerbit, int stok) {
        this.id = id;
        this.kodeBuku = kodeBuku;
        this.judul = judul;
        this.pengarang = pengarang;
        this.penerbit = penerbit;
        this.tahunTerbit = tahunTerbit;
        this.stok = stok;
    }
    
    // Getters and Setters
    public int getId() { 
        return id; 
    }
    
    public void setId(int id) { 
        this.id = id; 
    }
    
    public String getKodeBuku() { 
        return kodeBuku; 
    }
    
    public void setKodeBuku(String kodeBuku) { 
        this.kodeBuku = kodeBuku; 
    }
    
    public String getJudul() { 
        return judul; 
    }
    
    public void setJudul(String judul) { 
        this.judul = judul; 
    }
    
    public String getPengarang() { 
        return pengarang; 
    }
    
    public void setPengarang(String pengarang) { 
        this.pengarang = pengarang; 
    }
    
    public String getPenerbit() { 
        return penerbit; 
    }
    
    public void setPenerbit(String penerbit) { 
        this.penerbit = penerbit; 
    }
    
    public int getTahunTerbit() { 
        return tahunTerbit; 
    }
    
    public void setTahunTerbit(int tahunTerbit) { 
        this.tahunTerbit = tahunTerbit; 
    }
    
    public int getStok() { 
        return stok; 
    }
    
    public void setStok(int stok) { 
        this.stok = stok; 
    }
    
    public String getKategori() { 
        return kategori; 
    }
    
    public void setKategori(String kategori) { 
        this.kategori = kategori; 
    }
    
    public String getIsbn() { 
        return isbn; 
    }
    
    public void setIsbn(String isbn) { 
        this.isbn = isbn; 
    }
    
    public String getDeskripsi() { 
        return deskripsi; 
    }
    
    public void setDeskripsi(String deskripsi) { 
        this.deskripsi = deskripsi; 
    }
}