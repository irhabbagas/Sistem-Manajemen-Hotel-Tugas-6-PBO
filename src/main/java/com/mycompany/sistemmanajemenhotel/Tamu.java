package com.mycompany.sistemmanajemenhotel;

public class Tamu {
    private String nik;
    private String nama;

    public Tamu(String nik, String nama) {
        this.nik = nik;
        this.nama = nama;
    }

    public String getNik() {
        return this.nik;
    }

    public String getNama() {
        return this.nama;
    }
}