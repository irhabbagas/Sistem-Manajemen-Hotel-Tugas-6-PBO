package com.mycompany.sistemmanajemenhotel;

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
    }
}