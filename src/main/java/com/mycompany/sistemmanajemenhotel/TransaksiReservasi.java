package com.mycompany.sistemmanajemenhotel;

import java.io.FileWriter;
import java.io.IOException;

public class TransaksiReservasi {
    public static void prosesReservasi(Tamu tamu, Kamar kamar) {
        System.out.println("\n=========================================");
        System.out.println("          STRUK TRANSAKSI RESERVASI       ");
        System.out.println("=========================================");
        System.out.println("Pemesan : " + tamu.getNama() + " (NIK: " + tamu.getNik() + ")");
        System.out.print("Item    : ");
        kamar.tampilkanInfo();
        kamar.layananKamar();

        if (kamar instanceof DapatDipesan) {
            ((DapatDipesan) kamar).prosesPemesanan();
        }

        kamar.setTerisi(true);
        System.out.println("Status  : Berhasil dicatat di sistem hotel.");
        System.out.println("=========================================\n");

        try {
            FileWriter pipaTulis = new FileWriter("log_reservasi.txt", true);
            String log = "Pemesan: " + tamu.getNama() + " (" + tamu.getNik() + ") | Kamar: " + kamar.getNomorKamar() + " | Harga: Rp" + kamar.getHargaPerMalam() + "\n";
            pipaTulis.write(log);
            pipaTulis.close();
            System.out.println("-> [FILE LOG] Riwayat reservasi berhasil dicatat ke log_reservasi.txt");
        } catch (IOException e) {
            System.out.println("Peringatan: Gagal menulis log reservasi ke file. " + e.getMessage());
        }
    }
}