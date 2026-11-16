package com.mycompany.sistemmanajemenhotel;

import java.io.Serializable;

public class Tamu implements Serializable {
    private static final long serialVersionUID = 1L;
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