package com.mycompany.sistemmanajemenhotel.model;

import java.io.*;
import java.time.LocalDate;
import java.util.*;

/**
 * Mengelola koleksi {@link Kamar}, data {@link Tamu}, aturan validasi bisnis hotel,
 * transaksi check-in, serta persistensi data menggunakan File I/O.
 *
 * @author Tim SistemManajemenHotel
 * @version 2.0
 */
public class Hotel {
    private static final String DEFAULT_FILE_DATABASE = "data_hotel.dat";
    private static final String DEFAULT_FILE_LOG = TransaksiReservasi.DEFAULT_FILE_LOG;
    private static final int RATING_MINIMAL = 1;
    private static final int RATING_MAKSIMAL = 5;
    private static final int PANJANG_MINIMAL_NAMA = 3;

    private String namaHotel;
    private final String fileDatabase;
    private final String fileLog;
    private ArrayList<Kamar> daftarKamar;
    private HashMap<String, Tamu> dataTamu;

    public Hotel(String namaHotel) {
        this(namaHotel, DEFAULT_FILE_DATABASE, DEFAULT_FILE_LOG);
    }

    public Hotel(String namaHotel, String fileDatabase, String fileLog) {
        this.namaHotel = namaHotel;
        this.fileDatabase = fileDatabase;
        this.fileLog = fileLog;
        this.daftarKamar = new ArrayList<>();
        this.dataTamu = new HashMap<>();
    }

    public String getNamaHotel() { return namaHotel; }

    public void setNamaHotel(String namaHotel) {
        if (namaHotel == null || namaHotel.trim().length() < PANJANG_MINIMAL_NAMA) {
            throw new IllegalArgumentException("Nama hotel minimal " + PANJANG_MINIMAL_NAMA + " karakter.");
        }
        this.namaHotel = namaHotel.trim();
    }

    public int getJumlahKamar() { return daftarKamar.size(); }
    public int getJumlahTamu() { return dataTamu.size(); }

    public List<Kamar> getDaftarKamar() {
        return Collections.unmodifiableList(daftarKamar);
    }

    public List<Tamu> getDaftarTamu() {
        return Collections.unmodifiableList(new ArrayList<>(dataTamu.values()));
    }

    public Kamar getKamarInt(int index) {
        if (index < 0 || index >= daftarKamar.size()) {
            throw new IndexOutOfBoundsException("Indeks kamar tidak valid.");
        }
        return daftarKamar.get(index);
    }

    public Tamu getTamu(String nik) {
        return dataTamu.get(nik);
    }

    /**
     * Menambahkan kamar baru setelah memeriksa keunikan nomor kamar.
     *
     * @param kamarBaru objek {@link Kamar} yang akan ditambahkan
     * @throws IllegalArgumentException jika nomor kamar sudah terdaftar atau null
     */
    public void tambahKamar(Kamar kamarBaru) {
        if (kamarBaru == null) {
            throw new IllegalArgumentException("Objek kamar tidak boleh null.");
        }
        for (Kamar k : daftarKamar) {
            if (k.getNomorKamar().equalsIgnoreCase(kamarBaru.getNomorKamar())) {
                throw new IllegalArgumentException("Nomor kamar " + kamarBaru.getNomorKamar() + " sudah terdaftar!");
            }
        }
        daftarKamar.add(kamarBaru);
    }

    public void hapusKamar(int index) {
        if (index < 0 || index >= daftarKamar.size()) {
            throw new IndexOutOfBoundsException("Indeks kamar tidak valid.");
        }
        daftarKamar.remove(index);
    }

    /**
     * Mendaftarkan tamu baru ke dalam sistem dengan pencegahan duplikasi NIK.
     *
     * @param tamuBaru objek {@link Tamu} baru
     * @throws IllegalArgumentException jika NIK sudah terdaftar
     */
    public void tambahTamu(Tamu tamuBaru) {
        if (tamuBaru == null) {
            throw new IllegalArgumentException("Objek tamu tidak boleh null.");
        }
        if (dataTamu.containsKey(tamuBaru.getNik())) {
            throw new IllegalArgumentException("NIK " + tamuBaru.getNik() + " sudah terdaftar!");
        }
        dataTamu.put(tamuBaru.getNik(), tamuBaru);
    }

    public Kamar cariKamarObjek(String nomor) throws KamarTidakDitemukanException {
        if (nomor == null || nomor.isBlank()) {
            throw new KamarTidakDitemukanException("Nomor kamar pencarian tidak boleh kosong.");
        }
        for (Kamar k : daftarKamar) {
            if (k.getNomorKamar().equalsIgnoreCase(nomor.trim())) {
                return k;
            }
        }
        throw new KamarTidakDitemukanException("Kamar nomor '" + nomor + "' tidak ditemukan.");
    }

    public boolean apakahDapatDinilai(int index) {
        return getKamarInt(index) instanceof DapatDinilai;
    }

    public void beriRatingKamar(int index, int bintang) {
        if (bintang < RATING_MINIMAL || bintang > RATING_MAKSIMAL) {
            throw new IllegalArgumentException("Rating harus antara " + RATING_MINIMAL + " hingga " + RATING_MAKSIMAL + ".");
        }
        Kamar target = getKamarInt(index);
        if (!(target instanceof DapatDinilai)) {
            throw new IllegalStateException("Kamar " + target.getNomorKamar() + " tidak mendukung penilaian rating.");
        }
        ((DapatDinilai) target).beriRating(bintang);
    }

    public void ubahStatusHuniKamar(int index) {
        Kamar target = getKamarInt(index);
        target.setSiapHuni(!target.isSiapHuni());
    }

    /**
     * Memvalidasi aturan check-in kamar dan mencatat transaksi reservasi.
     *
     * @param nik          NIK tamu yang melakukan check-in
     * @param indexKamar   indeks kamar dalam daftar
     * @param tanggalMasuk tanggal check-in
     * @return teks struk reservasi
     * @throws IOException              jika gagal menulis file log
     * @throws IllegalArgumentException jika tamu tidak terdaftar
     * @throws IllegalStateException    jika kamar sedang terisi atau dalam perbaikan
     */
    public String prosesCheckIn(String nik, int indexKamar, LocalDate tanggalMasuk) throws IOException {
        Tamu tamu = dataTamu.get(nik.trim());
        if (tamu == null) {
            throw new IllegalArgumentException("NIK '" + nik + "' belum terdaftar.");
        }
        Kamar kamar = getKamarInt(indexKamar);
        if (kamar.isTerisi() || !kamar.isSiapHuni()) {
            throw new IllegalStateException("Kamar " + kamar.getNomorKamar() + " tidak tersedia (terisi/perbaikan).");
        }
        return TransaksiReservasi.catatReservasi(tamu, kamar, tanggalMasuk, 1, fileLog);
    }

    public void simpanDataKeFile() throws IOException {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(fileDatabase))) {
            oos.writeObject(daftarKamar);
            oos.writeObject(dataTamu);
        }
    }

    @SuppressWarnings("unchecked")
    public void muatDataDariFile() throws IOException, ClassNotFoundException {
        File fileDb = new File(fileDatabase);
        if (!fileDb.exists()) {
            return;
        }
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(fileDb))) {
            this.daftarKamar = (ArrayList<Kamar>) ois.readObject();
            this.dataTamu = (HashMap<String, Tamu>) ois.readObject();
        }
    }
}