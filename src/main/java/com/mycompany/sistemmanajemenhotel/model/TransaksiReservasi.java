package com.mycompany.sistemmanajemenhotel.model;

import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDate;

/**
 * Layanan pencatatan transaksi check-in dan penulisan riwayat ke berkas log teks.
 */
public class TransaksiReservasi {
    public static final String DEFAULT_FILE_LOG = "log_reservasi.txt";

    /**
     * Memproses check-in tamu ke kamar dan mencatat log transaksi ke berkas teks.
     *
     * @param tamu          objek {@link Tamu} yang melakukan check-in
     * @param kamar         objek {@link Kamar} yang dipesan
     * @param tanggalMasuk  tanggal check-in
     * @param lamaMalam     jumlah malam menginap
     * @param pathLog       lokasi berkas log transaksi
     * @return ringkasan struk reservasi
     * @throws IOException jika gagal menulis ke berkas log
     */
    public static String catatReservasi(Tamu tamu, Kamar kamar, LocalDate tanggalMasuk,
            int lamaMalam, String pathLog) throws IOException {
        double totalBiaya = kamar.getHargaPerMalam() * lamaMalam;
        kamar.setTerisi(true);

        if (kamar instanceof DapatDipesan) {
            ((DapatDipesan) kamar).prosesPesanKhusus();
        }

        StringBuilder struk = new StringBuilder();
        struk.append("Tamu      : ").append(tamu.getNama()).append(" (NIK: ").append(tamu.getNik()).append(")\n");
        struk.append("Kamar     : ").append(kamar.getNomorKamar()).append(" [").append(kamar.getKategori()).append("]\n");
        struk.append("Check-In  : ").append(tanggalMasuk).append(" (").append(lamaMalam).append(" malam)\n");
        struk.append(String.format("Total     : Rp%,.2f\n", totalBiaya));
        struk.append("Status    : Check-In Berhasil.");

        try (FileWriter writer = new FileWriter(pathLog, true)) {
            writer.write("[" + tanggalMasuk + "] NIK: " + tamu.getNik() + " (" + tamu.getNama()
                    + ") | Kamar: " + kamar.getNomorKamar() + " | Total: Rp" + totalBiaya + "\n");
        }
        return struk.toString();
    }
}