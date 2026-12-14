package com.mycompany.sistemmanajemenhotel.model;

public class KamarReguler extends Kamar {
    private static final long serialVersionUID = 1L;
    private String tipeRanjang;

    public KamarReguler(String nomorKamar, double hargaPerMalam, String tipeRanjang) {
        super(nomorKamar, hargaPerMalam);
        if (tipeRanjang == null || tipeRanjang.isBlank()) {
            throw new IllegalArgumentException("Tipe ranjang tidak boleh kosong.");
        }
        this.tipeRanjang = tipeRanjang.trim();
    }

    @Override
    public String getInfoTeks() {
        return String.format("[REGULER] No. Kamar: %s | Harga: Rp%,.2f | Status: %s | Ranjang: %s",
                nomorKamar, hargaPerMalam, getStatusTeks(), tipeRanjang);
    }
}