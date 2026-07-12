package com.pos.models;

public class Pelanggan extends Person {
    private int idPelanggan;
    private String noTelp;
    private String alamat;

    public Pelanggan() {
        super();
    }

    public Pelanggan(int idPelanggan, String nama, String noTelp, String alamat) {
        super(nama);
        this.idPelanggan = idPelanggan;
        this.noTelp = noTelp;
        this.alamat = alamat;
    }

    public int getIdPelanggan() { return idPelanggan; }
    public void setIdPelanggan(int idPelanggan) { this.idPelanggan = idPelanggan; }
    public String getNoTelp() { return noTelp; }
    public void setNoTelp(String noTelp) { this.noTelp = noTelp; }
    public String getAlamat() { return alamat; }
    public void setAlamat(String alamat) { this.alamat = alamat; }

    @Override
    public String getRoleName() {
        return "Customer";
    }
}
