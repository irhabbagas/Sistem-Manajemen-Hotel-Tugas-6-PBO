package com.mycompany.sistemmanajemenhotel;

import java.util.InputMismatchException;
import java.util.Scanner;

public class SistemManajemenHotel {

    public static void main(String[] args) {
        Scanner scanner = new Scanner(System.in);
        Hotel hotelGrand = new Hotel("Grand Hotel Lampung");
        boolean isRunning = true;

        hotelGrand.bukaHotel();
        hotelGrand.muatDataDariFile();

        if (hotelGrand.getJumlahKamar() == 0) {
            try {
                hotelGrand.tambahKamar(new KamarReguler("101", 350000, "Single Bed"));
                hotelGrand.tambahKamar(new KamarReguler("102", 500000, "Double Bed"));
                hotelGrand.tambahKamar(new KamarSuite("201", 1200000, true));
                hotelGrand.tambahKamar(new KamarExecutive("301", 2500000, "Meja Rapat & Proyektor"));

                hotelGrand.tambahTamu(new Tamu("187101001", "Budi Santoso"));
                hotelGrand.tambahTamu(new Tamu("187101002", "Siti Aminah"));
            } catch (Exception e) {
                System.out.println("Gagal menginisialisasi data awal: " + e.getMessage());
            }
        }

        System.out.println("=========================================");
        System.out.println("    SELAMAT DATANG DI HOTEL MANAGER      ");
        System.out.println("=========================================");

        while (isRunning) {
            System.out.println("\n--- MENU UTAMA ---");
            System.out.println("1. Tambah Kamar Baru");
            System.out.println("2. Lihat Daftar Kamar");
            System.out.println("3. Cari Kamar");
            System.out.println("4. Kelola Tamu Hotel");
            System.out.println("5. Reservasi Kamar (Demo Association & Write Log)");
            System.out.println("6. Baca File Log Reservasi (Demo File I/O Teks)");
            System.out.println("7. Simpan Data & Keluar (Demo Serialization)");
            System.out.print("Pilih Menu (1-7): ");

            try {
                int pilihan = scanner.nextInt();
                scanner.nextLine();

                switch (pilihan) {
                    case 1:
                        System.out.println("\n-- Pilih Jenis Kamar --");
                        System.out.println("1. Kamar Reguler");
                        System.out.println("2. Kamar Suite");
                        System.out.println("3. Kamar Executive");
                        System.out.print("Pilihan (1/2/3): ");
                        int jenis = scanner.nextInt();
                        scanner.nextLine();

                        System.out.print("Masukkan Nomor Kamar : ");
                        String nomor = scanner.nextLine();
                        System.out.print("Masukkan Harga/Malam : ");
                        double harga = scanner.nextDouble();
                        scanner.nextLine();

                        if (jenis == 1) {
                            System.out.print("Masukkan Tipe Ranjang: ");
                            hotelGrand.tambahKamar(new KamarReguler(nomor, harga, scanner.nextLine()));
                        } else if (jenis == 2) {
                            System.out.print("Memiliki Jacuzzi? (true/false): ");
                            hotelGrand.tambahKamar(new KamarSuite(nomor, harga, scanner.nextBoolean()));
                            scanner.nextLine();
                        } else if (jenis == 3) {
                            System.out.print("Masukkan Fasilitas Bisnis: ");
                            hotelGrand.tambahKamar(new KamarExecutive(nomor, harga, scanner.nextLine()));
                        } else {
                            System.out.println("Jenis kamar tidak valid!");
                        }
                        break;

                    case 2:
                        System.out.println("\n--- Daftar Seluruh Kamar ---");
                        hotelGrand.lihatSemuaKamar();
                        System.out.print("Tekan Enter untuk melanjutkan...");
                        scanner.nextLine();
                        break;

                    case 3:
                        System.out.println("\n-- Fitur Cari Kamar --");
                        System.out.print("Masukkan Nomor Kamar: ");
                        String kataKunci = scanner.nextLine();

                        try {
                            hotelGrand.cariKamar(kataKunci);
                        } catch (KamarTidakDitemukanException e) {
                            System.out.println("Peringatan: " + e.getMessage());
                        }

                        System.out.print("Tekan Enter untuk melanjutkan...");
                        scanner.nextLine();
                        break;

                    case 4:
                        System.out.println("\n-- Kelola Tamu Hotel --");
                        System.out.println("1. Tambah Tamu");
                        System.out.println("2. Cari Tamu");
                        System.out.println("3. Lihat Semua");
                        System.out.print("Pilih: ");
                        int menuA = scanner.nextInt();
                        scanner.nextLine();

                        if (menuA == 1) {
                            System.out.print("Masukkan NIK: ");
                            String nik = scanner.nextLine();
                            System.out.print("Masukkan Nama: ");
                            String nama = scanner.nextLine();
                            hotelGrand.tambahTamu(new Tamu(nik, nama));
                        } else if (menuA == 2) {
                            System.out.print("NIK yg dicari: ");
                            hotelGrand.cariTamu(scanner.nextLine());
                        } else if (menuA == 3) {
                            hotelGrand.lihatSemuaTamu();
                        } else {
                            System.out.println("Pilihan tidak valid!");
                        }

                        System.out.print("Tekan Enter untuk melanjutkan...");
                        scanner.nextLine();
                        break;

                    case 5:
                        System.out.println("\n-- Sistem Reservasi Kamar --");
                        System.out.print("Masukkan NIK Pemesan: ");
                        String inputNik = scanner.nextLine();

                        Tamu peminjam = hotelGrand.getTamu(inputNik);
                        if (peminjam == null) {
                            System.out.println("Gagal: Tamu belum terdaftar di sistem!");
                        } else if (hotelGrand.getJumlahKamar() == 0) {
                            System.out.println("Gagal: Belum ada kamar yang tersedia.");
                        } else {
                            hotelGrand.lihatSemuaKamar();
                            System.out.print("Pilih Nomor Urut Kamar yg ingin dipesan (1-" + hotelGrand.getJumlahKamar() + "): ");
                            int noKamar = scanner.nextInt() - 1;
                            scanner.nextLine();

                            if (noKamar >= 0 && noKamar < hotelGrand.getJumlahKamar()) {
                                Kamar itemPinjam = hotelGrand.getKamarInt(noKamar);
                                TransaksiReservasi.prosesReservasi(peminjam, itemPinjam);
                            } else {
                                System.out.println("Nomor urut kamar tidak valid!");
                            }
                        }

                        System.out.print("Tekan Enter untuk melanjutkan...");
                        scanner.nextLine();
                        break;

                    case 6:
                        hotelGrand.bacaLogReservasi();
                        System.out.print("Tekan Enter untuk melanjutkan...");
                        scanner.nextLine();
                        break;

                    case 7:
                        System.out.println("\nMenyimpan sesi ke penyimpanan permanen...");
                        hotelGrand.simpanDataKeFile();
                        System.out.println("Terima kasih telah menggunakan Sistem Manajemen Hotel!");
                        isRunning = false;
                        break;

                    default:
                        System.out.println("Pilihan tidak valid! Silahkan pilih angka 1-7.");
                        break;
                }
            } catch (InputMismatchException e) {
                System.out.println("\n[FATAL ERROR] Input tidak valid! Anda harus memasukkan angka.");
                scanner.nextLine();
            } catch (Exception e) {
                System.out.println("\n[ERROR SISTEM] Terjadi kegagalan: " + e.getMessage());
            }
        }
        scanner.close();
    }
}