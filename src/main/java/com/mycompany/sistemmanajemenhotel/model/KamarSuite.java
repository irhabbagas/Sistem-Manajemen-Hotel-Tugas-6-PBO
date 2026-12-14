package com.mycompany.sistemmanajemenhotel.model;

/**
 * Merepresentasikan tipe kamar Suite dengan fasilitas Jacuzzi dan dukungan rating.
 */
public class KamarSuite extends Kamar implements DapatDinilai, DapatDipesan {
    private static final long serialVersionUID = 1L;
    private boolean adaJacuzzi;

    public KamarSuite(String nomorKamar, double hargaPerMalam, boolean adaJacuzzi) {
        super(nomorKamar, hargaPerMalam);
        this.adaJacuzzi = adaJacuzzi;
    }

    @Override
    public String getInfoTeks() {
        String jacuzzi = adaJacuzzi ? "Ada" : "Tidak Ada";
        return String.format("[SUITE] No. Kamar: %s | Harga: Rp%,.2f | Status: %s | Jacuzzi: %s",
                nomorKamar, hargaPerMalam, getStatusTeks(), jacuzzi);
    }

    @Override
    public void beriRating(int bintang) {
        System.out.println("-> [ULASAN SUITE] Kamar " + nomorKamar + " mendapat rating " + bintang + "/5.");
    }

    @Override
    public void prosesPesanKhusus() {
        System.out.println("-> [PROSES PESAN] Kamar Suite dipesan dengan jaminan Deposit VIP.");
    }
}