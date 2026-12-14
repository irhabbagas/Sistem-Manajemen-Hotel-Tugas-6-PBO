package com.mycompany.sistemmanajemenhotel.model;

/**
 * Merepresentasikan tipe kamar Executive dengan fasilitas bisnis khusus.
 */
public class KamarExecutive extends Kamar implements DapatDinilai, DapatDipesan {
    private static final long serialVersionUID = 1L;
    private String fasilitasBisnis;

    public KamarExecutive(String nomorKamar, double hargaPerMalam, String fasilitasBisnis) {
        super(nomorKamar, hargaPerMalam);
        if (fasilitasBisnis == null || fasilitasBisnis.isBlank()) {
            throw new IllegalArgumentException("Fasilitas bisnis tidak boleh kosong.");
        }
        this.fasilitasBisnis = fasilitasBisnis.trim();
    }

    @Override
    public String getInfoTeks() {
        return String.format("[EXECUTIVE] No. Kamar: %s | Harga: Rp%,.2f | Status: %s | Bisnis: %s",
                nomorKamar, hargaPerMalam, getStatusTeks(), fasilitasBisnis);
    }

    @Override
    public void beriRating(int bintang) {
        System.out.println("-> [ULASAN EXECUTIVE] Kamar " + nomorKamar + " mendapat rating " + bintang + "/5.");
    }

    @Override
    public void prosesPesanKhusus() {
        System.out.println("-> [PROSES PESAN] Kamar Executive dipesan untuk keperluan bisnis.");
    }
}