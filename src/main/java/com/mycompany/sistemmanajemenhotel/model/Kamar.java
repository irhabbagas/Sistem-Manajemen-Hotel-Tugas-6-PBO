package com.mycompany.sistemmanajemenhotel.model;

import java.io.Serializable;
import java.time.LocalDate;

/**
 * Kelas abstrak induk yang merepresentasikan entitas kamar hotel beserta aturan dasar.
 *
 * @author Tim SistemManajemenHotel
 * @version 2.0
 */
public abstract class Kamar implements Serializable {
    private static final long serialVersionUID = 1L;
    public static final double HARGA_MINIMAL = 100000.0;
    public static final double HARGA_MAKSIMAL = 50000000.0;

    protected String nomorKamar;
    protected double hargaPerMalam;
    protected boolean terisi = false;
    protected String kategori = "Standard";
    protected LocalDate tanggalTerdaftar;
    protected String catatanFasilitas = "-";
    protected boolean siapHuni = true;

    public Kamar(String nomorKamar, double hargaPerMalam) {
        if (nomorKamar == null || nomorKamar.isBlank()) {
            throw new IllegalArgumentException("Nomor kamar tidak boleh kosong.");
        }
        if (hargaPerMalam < HARGA_MINIMAL || hargaPerMalam > HARGA_MAKSIMAL) {
            throw new IllegalArgumentException("Harga per malam harus antara Rp100.000 hingga Rp50.000.000.");
        }
        this.nomorKamar = nomorKamar.trim();
        this.hargaPerMalam = hargaPerMalam;
    }

    public String getNomorKamar() { return nomorKamar; }
    public double getHargaPerMalam() { return hargaPerMalam; }
    public boolean isTerisi() { return terisi; }
    public void setTerisi(boolean terisi) { this.terisi = terisi; }
    public String getKategori() { return (kategori == null) ? "Standard" : kategori; }
    public void setKategori(String kategori) { this.kategori = kategori; }
    public LocalDate getTanggalTerdaftar() { return tanggalTerdaftar; }
    public void setTanggalTerdaftar(LocalDate tanggalTerdaftar) { this.tanggalTerdaftar = tanggalTerdaftar; }
    public String getCatatanFasilitas() { return (catatanFasilitas == null || catatanFasilitas.isBlank()) ? "-" : catatanFasilitas; }
    public void setCatatanFasilitas(String catatanFasilitas) { this.catatanFasilitas = catatanFasilitas; }
    public boolean isSiapHuni() { return siapHuni; }
    public void setSiapHuni(boolean siapHuni) { this.siapHuni = siapHuni; }

    public String getStatusTeks() {
        if (terisi) return "Terisi";
        if (!siapHuni) return "Perbaikan";
        return "Kosong";
    }

    public abstract String getInfoTeks();

    public String getDetailLengkap() {
        String tgl = (tanggalTerdaftar != null) ? tanggalTerdaftar.toString() : "-";
        return getInfoTeks()
                + "\nKategori         : " + getKategori()
                + "\nTanggal Terdaftar: " + tgl
                + "\nStatus Huni      : " + getStatusTeks()
                + "\nCatatan Fasilitas: " + getCatatanFasilitas();
    }
}