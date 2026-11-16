package com.mycompany.sistemmanajemenhotel;

import java.io.Serializable;

public abstract class Kamar implements Serializable {
    private static final long serialVersionUID = 1L;
    private String nomorKamar;
    private double hargaPerMalam;
    private boolean terisi;

    public static int totalKamarDibuat = 0;

    public Kamar(String nomorKamar, double hargaPerMalam) throws Exception {
        if (hargaPerMalam <= 0) {
            throw new Exception("Harga kamar harus lebih besar dari 0!");
        }
        this.nomorKamar = nomorKamar;
        this.hargaPerMalam = hargaPerMalam;
        this.terisi = false;
        totalKamarDibuat++;
    }

    public String getNomorKamar() {
        return this.nomorKamar;
    }

    public void setNomorKamar(String nomorKamar) {
        this.nomorKamar = nomorKamar;
    }

    public double getHargaPerMalam() {
        return this.hargaPerMalam;
    }

    public void setHargaPerMalam(double hargaPerMalam) throws Exception {
        if (hargaPerMalam <= 0) {
            throw new Exception("Harga kamar harus lebih besar dari 0!");
        }
        this.hargaPerMalam = hargaPerMalam;
    }

    public boolean isTerisi() {
        return this.terisi;
    }

    public void setTerisi(boolean terisi) {
        this.terisi = terisi;
    }

    public void tampilkanInfo() {
        String status = this.terisi ? "Terisi" : "Kosong";
        System.out.printf("Nomor Kamar: %-6s | Harga/Malam: Rp%,-10.2f | Status: %s", 
                this.nomorKamar, this.hargaPerMalam, status);
    }

    public void layananKamar() {
        System.out.println("-> Layanan Kamar Standar: Pembersihan kamar harian.");
    }

    public abstract void hitungDendaKeterlambatan();
}