package com.mycompany.sistemmanajemenhotel.model;

import java.io.Serializable;

/**
 * Merepresentasikan data entitas tamu hotel beserta validasi identitas.
 */
public class Tamu implements Serializable {
    private static final long serialVersionUID = 1L;
    public static final String POLA_NIK = "\\d{4,16}";
    public static final String POLA_EMAIL = "^[\\w.-]+@[\\w.-]+\\.[a-zA-Z]{2,}$";

    private String nik;
    private String nama;
    private String email;

    public Tamu(String nik, String nama, String email) {
        if (nik == null || !nik.trim().matches(POLA_NIK)) {
            throw new IllegalArgumentException("NIK harus berupa 4 hingga 16 digit angka.");
        }
        if (nama == null || nama.trim().length() < 3) {
            throw new IllegalArgumentException("Nama tamu minimal 3 karakter.");
        }
        if (email == null || !email.trim().matches(POLA_EMAIL)) {
            throw new IllegalArgumentException("Format email tamu tidak valid.");
        }
        this.nik = nik.trim();
        this.nama = nama.trim();
        this.email = email.trim();
    }

    public String getNik() { return nik; }
    public String getNama() { return nama; }
    public String getEmail() { return email; }
}