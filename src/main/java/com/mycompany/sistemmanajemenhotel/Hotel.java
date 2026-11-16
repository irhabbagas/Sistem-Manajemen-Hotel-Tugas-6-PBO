package com.mycompany.sistemmanajemenhotel;

import java.io.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Scanner;

public class Hotel {
    private String namaHotel;
    private LobbyHotel lobbyUtama;
    private ArrayList<Kamar> daftarKamar;
    private HashMap<String, Tamu> dataTamu;

    public Hotel(String namaHotel) {
        this.namaHotel = namaHotel;
        this.lobbyUtama = new LobbyHotel("Lobby Utama & Executive Lounge", 40);
        this.daftarKamar = new ArrayList<>();
        this.dataTamu = new HashMap<>();
    }

    public void bukaHotel() {
        System.out.println("\n*** Menginisialisasi Sistem " + this.namaHotel + " ***");
        this.lobbyUtama.bukaLobby();
    }

    public void simpanDataKeFile() {
        try {
            FileOutputStream fileKeluar = new FileOutputStream("data_hotel.dat");
            ObjectOutputStream mesinPembeku = new ObjectOutputStream(fileKeluar);

            mesinPembeku.writeObject(this.daftarKamar);
            mesinPembeku.writeObject(this.dataTamu);

            mesinPembeku.close();
            fileKeluar.close();
            System.out.println("-> [SYSTEM LOG] Seluruh data berhasil disimpan (Serialization) ke dalam Harddisk (data_hotel.dat)!");
        } catch (Exception e) {
            System.out.println("-> [SYSTEM ERROR] Gagal menyimpan data: " + e.getMessage());
        }
    }

    @SuppressWarnings("unchecked")
    public void muatDataDariFile() {
        try {
            File cekFile = new File("data_hotel.dat");
            if (!cekFile.exists()) {
                return;
            }

            FileInputStream fileMasuk = new FileInputStream(cekFile);
            ObjectInputStream mesinPembangkit = new ObjectInputStream(fileMasuk);

            this.daftarKamar = (ArrayList<Kamar>) mesinPembangkit.readObject();
            this.dataTamu = (HashMap<String, Tamu>) mesinPembangkit.readObject();

            Kamar.totalKamarDibuat = this.daftarKamar.size();

            mesinPembangkit.close();
            fileMasuk.close();
            System.out.println("-> [SYSTEM LOG] Data sistem berhasil dimuat ulang (Deserialization) dari penyimpanan.");
        } catch (Exception e) {
            System.out.println("-> [SYSTEM ERROR] Gagal memuat data: " + e.getMessage());
        }
    }

    public void bacaLogReservasi() {
        System.out.println("\n--- Riwayat Log Reservasi (log_reservasi.txt) ---");
        try {
            File fileLog = new File("log_reservasi.txt");
            if (!fileLog.exists()) {
                System.out.println("Belum ada log reservasi hotel.");
                return;
            }

            Scanner mesinBaca = new Scanner(fileLog);
            while (mesinBaca.hasNextLine()) {
                System.out.println(mesinBaca.nextLine());
            }
            mesinBaca.close();
        } catch (FileNotFoundException e) {
            System.out.println("Gagal membuka file log: " + e.getMessage());
        }
    }

    public void tambahKamar(Kamar k) {
        this.daftarKamar.add(k);
        System.out.println("Sukses! Kamar ditambahkan. (Total Kamar: " + this.daftarKamar.size() + ")");
    }

    public void tambahTamu(Tamu t) {
        this.dataTamu.put(t.getNik(), t);
        System.out.println("Berhasil menambahkan data tamu!");
    }

    public void lihatSemuaKamar() {
        if (this.daftarKamar.isEmpty()) {
            System.out.println("Belum ada kamar yang tersimpan.");
            return;
        }
        for (int i = 0; i < this.daftarKamar.size(); i++) {
            System.out.print((i + 1) + ". ");
            this.daftarKamar.get(i).tampilkanInfo();
        }
    }

    public void cariKamar(String nomorKamar) throws KamarTidakDitemukanException {
        System.out.println("\nMencari Kamar dengan Nomor: " + nomorKamar);
        boolean ditemukan = false;
        for (int i = 0; i < this.daftarKamar.size(); i++) {
            if (this.daftarKamar.get(i).getNomorKamar().equalsIgnoreCase(nomorKamar)) {
                this.daftarKamar.get(i).tampilkanInfo();
                ditemukan = true;
            }
        }
        if (!ditemukan) {
            throw new KamarTidakDitemukanException("Gagal: Kamar dengan nomor '" + nomorKamar + "' tidak terdaftar.");
        }
    }

    public void cariTamu(String nik) {
        if (this.dataTamu.containsKey(nik)) {
            System.out.println("Ditemukan! Nama Tamu: " + this.dataTamu.get(nik).getNama());
        } else {
            System.out.println("Tamu dengan NIK tersebut tidak terdaftar.");
        }
    }

    public void lihatSemuaTamu() {
        System.out.println("Total Tamu Terdaftar: " + this.dataTamu.size());
        for (Tamu t : this.dataTamu.values()) {
            System.out.println("- NIK: " + t.getNik() + " | Nama: " + t.getNama());
        }
    }

    public Tamu getTamu(String nik) {
        return this.dataTamu.get(nik);
    }

    public Kamar getKamarInt(int index) {
        return this.daftarKamar.get(index);
    }

    public int getJumlahKamar() {
        return this.daftarKamar.size();
    }
}