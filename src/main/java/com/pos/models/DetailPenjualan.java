package com.pos.models;

public class DetailPenjualan {
    private int idDetail;
    private int idPenjualan;
    private int idBarang;
    private double harga;
    private int jumlah;
    private double subtotal;

    // Additional info for UI
    private String namaBarang;

    public DetailPenjualan() {}

    public int getIdDetail() { return idDetail; }
    public void setIdDetail(int idDetail) { this.idDetail = idDetail; }
    public int getIdPenjualan() { return idPenjualan; }
    public void setIdPenjualan(int idPenjualan) { this.idPenjualan = idPenjualan; }
    public int getIdBarang() { return idBarang; }
    public void setIdBarang(int idBarang) { this.idBarang = idBarang; }
    public double getHarga() { return harga; }
    public void setHarga(double harga) { this.harga = harga; }
    public int getJumlah() { return jumlah; }
    public void setJumlah(int jumlah) { this.jumlah = jumlah; }
    public double getSubtotal() { return subtotal; }
    public void setSubtotal(double subtotal) { this.subtotal = subtotal; }
    
    public String getNamaBarang() { return namaBarang; }
    public void setNamaBarang(String namaBarang) { this.namaBarang = namaBarang; }
}
