package com.mycompany.sistemmanajemenhotel.controller;

import com.mycompany.sistemmanajemenhotel.model.*;
import com.mycompany.sistemmanajemenhotel.view.DialogHelper;
import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;

/**
 * Controller utama yang menjembatani interaksi DashboardView.fxml dengan lapisan Model {@link Hotel}.
 */
public class DashboardController {
    private static final String STYLE_ERROR_BORDER = "-fx-border-color: red;";
    private static final String POLA_NOMOR_KAMAR = "[A-Za-z0-9]{2,6}";
    private static final List<String> DAFTAR_KATEGORI =
            List.of("Standard", "Deluxe", "VIP Suite", "Executive");

    private Hotel hotelGrand;
    private Runnable onLogoutCallback;
    private final List<Integer> indeksTampil = new ArrayList<>();

    @FXML private Label lblJudulHotel;
    @FXML private Label lblPetugas;
    @FXML private Label lblStatus;
    @FXML private Label lblStatistik;

    @FXML private RadioButton rbReguler;
    @FXML private RadioButton rbSuite;
    @FXML private RadioButton rbExecutive;

    @FXML private TextField tfNomor;
    @FXML private Label lblErrorNomor;
    @FXML private TextField tfHarga;
    @FXML private Label lblErrorHarga;
    @FXML private ComboBox<String> cbKategori;
    @FXML private Label lblErrorKategori;
    @FXML private DatePicker dpTanggal;
    @FXML private Label lblErrorTanggal;
    @FXML private Label lblKhusus;
    @FXML private TextField tfKhusus;
    @FXML private Label lblErrorKhusus;
    @FXML private TextArea taCatatan;
    @FXML private CheckBox chkSiapHuni;

    @FXML private TextField tfCari;
    @FXML private ListView<String> lvKamar;

    @FXML
    public void initialize() {
        cbKategori.getItems().addAll(DAFTAR_KATEGORI);
        dpTanggal.setValue(LocalDate.now());
    }

    /**
     * Menyuntikkan referensi Model {@link Hotel} dan callback logout ke Controller.
     *
     * @param hotel       instance {@link Hotel} yang dikelola
     * @param namaPetugas nama petugas yang sedang login
     * @param onLogout    aksi yang dijalankan saat logout
     */
    public void initData(Hotel hotel, String namaPetugas, Runnable onLogout) {
        this.hotelGrand = hotel;
        this.onLogoutCallback = onLogout;
        lblJudulHotel.setText(hotelGrand.getNamaHotel().toUpperCase());
        lblPetugas.setText("Petugas: " + namaPetugas);
        refreshTampilan();
    }

    @FXML
    private void handlePilihJenis(ActionEvent event) {
        if (rbReguler.isSelected()) {
            lblKhusus.setText("Tipe Ranjang:");
            tfKhusus.setPromptText("Contoh: Twin Bed");
        } else if (rbSuite.isSelected()) {
            lblKhusus.setText("Jacuzzi (true/false):");
            tfKhusus.setPromptText("Contoh: true");
        } else {
            lblKhusus.setText("Fasilitas Bisnis:");
            tfKhusus.setPromptText("Contoh: Meja Rapat");
        }
    }

    @FXML
    private void handleAksiForm(ActionEvent event) {
        Button sumber = (Button) event.getSource();
        if ("btnTambah".equals(sumber.getId())) {
            prosesTambahKamar();
        } else {
            resetForm();
            lblStatus.setText("Status: Form direset.");
        }
    }

    @FXML
    private void handleKeyForm(KeyEvent event) {
        if (event.getCode() == KeyCode.ENTER) {
            prosesTambahKamar();
        }
    }

    private void prosesTambahKamar() {
        if (!validasiInputForm()) {
            return;
        }
        try {
            Kamar kamarBaru = buatObjekKamarDariForm();
            hotelGrand.tambahKamar(kamarBaru);
            resetForm();
            refreshTampilan();
            lblStatus.setText("Status: Kamar " + kamarBaru.getNomorKamar() + " berhasil ditambahkan.");
            DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Berhasil",
                    "Kamar " + kamarBaru.getNomorKamar() + " berhasil disimpan.");
        } catch (NumberFormatException e) {
            setError(tfHarga, lblErrorHarga, "Harga harus berupa angka.");
            DialogHelper.tampilkanAlert(AlertType.ERROR, "Error Input", "Harga per malam harus berupa angka!");
        } catch (IllegalArgumentException e) {
            DialogHelper.tampilkanAlert(AlertType.ERROR, "Aturan Bisnis Dilanggar", e.getMessage());
        }
    }

    // Extract Method 1: Validasi form antarmuka
    private boolean validasiInputForm() {
        bersihkanError();
        boolean valid = true;

        String nomor = tfNomor.getText().trim();
        if (nomor.isEmpty()) {
            setError(tfNomor, lblErrorNomor, "Nomor kamar wajib diisi.");
            valid = false;
        } else if (!nomor.matches(POLA_NOMOR_KAMAR)) {
            setError(tfNomor, lblErrorNomor, "Harus 2-6 karakter huruf/angka.");
            valid = false;
        }

        if (tfHarga.getText().trim().isEmpty()) {
            setError(tfHarga, lblErrorHarga, "Harga wajib diisi.");
            valid = false;
        }

        if (cbKategori.getValue() == null) {
            cbKategori.setStyle(STYLE_ERROR_BORDER);
            lblErrorKategori.setText("Pilih kategori kamar.");
            valid = false;
        }

        LocalDate tanggal = dpTanggal.getValue();
        if (tanggal == null || tanggal.isAfter(LocalDate.now())) {
            dpTanggal.setStyle(STYLE_ERROR_BORDER);
            lblErrorTanggal.setText("Tanggal tidak valid.");
            valid = false;
        }

        if (tfKhusus.getText().trim().isEmpty()) {
            setError(tfKhusus, lblErrorKhusus, "Kolom ini wajib diisi.");
            valid = false;
        }

        if (!valid) {
            DialogHelper.tampilkanAlert(AlertType.WARNING, "Validasi Gagal",
                    "Periksa kembali kolom yang berwarna merah.");
        }
        return valid;
    }

    // Extract Method 2: Pembuatan objek Kamar dari input View
    private Kamar buatObjekKamarDariForm() {
        String nomor = tfNomor.getText().trim();
        double harga = Double.parseDouble(tfHarga.getText().trim());
        String khusus = tfKhusus.getText().trim();
        Kamar kamarBaru;

        if (rbReguler.isSelected()) {
            kamarBaru = new KamarReguler(nomor, harga, khusus);
        } else if (rbSuite.isSelected()) {
            if (!khusus.equalsIgnoreCase("true") && !khusus.equalsIgnoreCase("false")) {
                throw new IllegalArgumentException("Jacuzzi harus diisi 'true' atau 'false'!");
            }
            kamarBaru = new KamarSuite(nomor, harga, Boolean.parseBoolean(khusus));
        } else {
            kamarBaru = new KamarExecutive(nomor, harga, khusus);
        }

        kamarBaru.setKategori(cbKategori.getValue());
        kamarBaru.setTanggalTerdaftar(dpTanggal.getValue());
        kamarBaru.setCatatanFasilitas(taCatatan.getText().trim());
        kamarBaru.setSiapHuni(chkSiapHuni.isSelected());
        return kamarBaru;
    }

    @FXML
    private void handleLiveSearch(KeyEvent event) {
        muatDaftarKamar(tfCari.getText());
    }

    @FXML
    private void handleKlikDaftar(MouseEvent event) {
        int idx = lvKamar.getSelectionModel().getSelectedIndex();
        if (idx >= 0 && event.getClickCount() == 2) {
            Kamar k = hotelGrand.getKamarInt(indeksTampil.get(idx));
            DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Detail Kamar",
                    "Kamar " + k.getNomorKamar(), k.getDetailLengkap());
        }
    }

    @FXML
    private void handleCariExact(ActionEvent event) {
        Optional<String> hasil = DialogHelper.tampilkanInputTeks(
                "Cari Kamar", "Pencarian Nomor Kamar", "Masukkan nomor kamar:", "");
        hasil.ifPresent(nomor -> {
            try {
                Kamar k = hotelGrand.cariKamarObjek(nomor);
                DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Ditemukan",
                        "Kamar " + k.getNomorKamar(), k.getDetailLengkap());
            } catch (KamarTidakDitemukanException e) {
                DialogHelper.tampilkanAlert(AlertType.WARNING, "Tidak Ditemukan", e.getMessage());
            }
        });
    }

    @FXML
    private void handleTambahTamu(ActionEvent event) {
        Optional<String> inputNik = DialogHelper.tampilkanInputTeks(
                "Tambah Tamu Baru", "Registrasi Tamu", "Masukkan NIK Tamu (4-16 digit angka):", "");
        inputNik.ifPresent(nik -> {
            Optional<String> inputNama = DialogHelper.tampilkanInputTeks(
                    "Tambah Tamu Baru", "NIK: " + nik.trim(), "Masukkan Nama Lengkap Tamu:", "");
            inputNama.ifPresent(nama -> {
                try {
                    String namaBersih = nama.trim();
                    String email = namaBersih.toLowerCase().replace(" ", "") + "@email.com";
                    hotelGrand.tambahTamu(new Tamu(nik.trim(), namaBersih, email));
                    refreshTampilan();
                    lblStatus.setText("Status: Tamu " + namaBersih + " berhasil ditambahkan.");
                    DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Berhasil",
                            "Tamu " + namaBersih + " terdaftar.");
                } catch (IllegalArgumentException e) {
                    DialogHelper.tampilkanAlert(AlertType.WARNING, "Validasi Gagal", e.getMessage());
                }
            });
        });
    }

    @FXML
    private void handleBeriRating(ActionEvent event) {
        int idx = lvKamar.getSelectionModel().getSelectedIndex();
        if (idx < 0) {
            DialogHelper.tampilkanAlert(AlertType.WARNING, "Peringatan", "Pilih kamar di daftar terlebih dahulu.");
            return;
        }
        int idxAsli = indeksTampil.get(idx);
        Kamar k = hotelGrand.getKamarInt(idxAsli);
        if (!hotelGrand.apakahDapatDinilai(idxAsli)) {
            DialogHelper.tampilkanAlert(AlertType.WARNING, "Tidak Didukung",
                    "Kamar Reguler tidak mendukung rating.");
            return;
        }
        Optional<Integer> rating = DialogHelper.tampilkanPilihan(
                "Beri Rating", "Rating Kamar " + k.getNomorKamar(),
                "Pilih bintang (1-5):", 5, List.of(1, 2, 3, 4, 5));
        rating.ifPresent(bintang -> {
            hotelGrand.beriRatingKamar(idxAsli, bintang);
            lblStatus.setText("Status: Rating " + bintang + "/5 diberikan untuk Kamar " + k.getNomorKamar());
            DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Sukses", "Rating " + bintang + "/5 tersimpan.");
        });
    }

    @FXML
    private void handleCheckIn(ActionEvent event) {
        int idx = lvKamar.getSelectionModel().getSelectedIndex();
        if (idx < 0) {
            DialogHelper.tampilkanAlert(AlertType.WARNING, "Peringatan", "Pilih kamar yang akan dipesan.");
            return;
        }
        int idxAsli = indeksTampil.get(idx);
        Kamar k = hotelGrand.getKamarInt(idxAsli);

        Optional<String> inputNik = DialogHelper.tampilkanInputTeks(
                "Check-In Tamu", "Kamar " + k.getNomorKamar(),
                "Masukkan NIK Tamu terdaftar:", "");
        inputNik.ifPresent(nik -> {
            try {
                String struk = hotelGrand.prosesCheckIn(nik, idxAsli, LocalDate.now());
                refreshTampilan();
                lblStatus.setText("Status: Kamar " + k.getNomorKamar() + " berhasil di-Check-In.");
                DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Check-In Berhasil", "Struk Reservasi", struk);
            } catch (IllegalArgumentException | IllegalStateException e) {
                DialogHelper.tampilkanAlert(AlertType.WARNING, "Check-In Ditolak", e.getMessage());
            } catch (IOException e) {
                DialogHelper.tampilkanAlert(AlertType.ERROR, "Error File Log", e.getMessage());
            }
        });
    }

    @FXML
    private void handleUbahStatusHuni(ActionEvent event) {
        int idx = lvKamar.getSelectionModel().getSelectedIndex();
        if (idx < 0) {
            DialogHelper.tampilkanAlert(AlertType.WARNING, "Peringatan", "Pilih kamar di daftar terlebih dahulu.");
            return;
        }
        int idxAsli = indeksTampil.get(idx);
        hotelGrand.ubahStatusHuniKamar(idxAsli);
        Kamar k = hotelGrand.getKamarInt(idxAsli);
        refreshTampilan();
        lblStatus.setText("Status: Kamar " + k.getNomorKamar() + " sekarang " + k.getStatusTeks() + ".");
    }

    @FXML
    private void handleHapusKamar(ActionEvent event) {
        int idx = lvKamar.getSelectionModel().getSelectedIndex();
        if (idx < 0) {
            DialogHelper.tampilkanAlert(AlertType.WARNING, "Peringatan", "Pilih kamar yang ingin dihapus.");
            return;
        }
        int idxAsli = indeksTampil.get(idx);
        Kamar k = hotelGrand.getKamarInt(idxAsli);
        if (DialogHelper.tampilkanKonfirmasi("Konfirmasi Hapus", "Hapus Kamar " + k.getNomorKamar(),
                "Yakin ingin menghapus kamar ini?")) {
            hotelGrand.hapusKamar(idxAsli);
            refreshTampilan();
            lblStatus.setText("Status: Kamar " + k.getNomorKamar() + " dihapus.");
        }
    }

    @FXML
    private void handleUbahNamaHotel(ActionEvent event) {
        Optional<String> hasil = DialogHelper.tampilkanInputTeks(
                "Ubah Nama Hotel", "Identitas Hotel", "Nama hotel baru:", hotelGrand.getNamaHotel());
        hasil.ifPresent(nama -> {
            try {
                hotelGrand.setNamaHotel(nama);
                lblJudulHotel.setText(hotelGrand.getNamaHotel().toUpperCase());
            } catch (IllegalArgumentException e) {
                DialogHelper.tampilkanAlert(AlertType.WARNING, "Validasi Gagal", e.getMessage());
            }
        });
    }

    @FXML
    public void handleSimpanData() {
        try {
            hotelGrand.simpanDataKeFile();
            lblStatus.setText("Status: Data disimpan ke data_hotel.dat.");
            DialogHelper.tampilkanAlert(AlertType.INFORMATION, "Tersimpan", "Data berhasil disimpan.");
        } catch (IOException e) {
            DialogHelper.tampilkanAlert(AlertType.ERROR, "Gagal Menyimpan", e.getMessage());
        }
    }

    @FXML
    private void handleLogout(ActionEvent event) {
        if (DialogHelper.tampilkanKonfirmasi("Konfirmasi Logout", "Keluar Dashboard", "Simpan data dan kembali ke Login?")) {
            try {
                hotelGrand.simpanDataKeFile();
            } catch (IOException e) {
                DialogHelper.tampilkanAlert(AlertType.ERROR, "Error Simpan", e.getMessage());
            }
            if (onLogoutCallback != null) onLogoutCallback.run();
        }
    }

    private void refreshTampilan() {
        muatDaftarKamar(tfCari.getText());
        lblStatistik.setText("Kamar: " + hotelGrand.getJumlahKamar() + " | Tamu: " + hotelGrand.getJumlahTamu());
    }

    private void muatDaftarKamar(String filter) {
        lvKamar.getItems().clear();
        indeksTampil.clear();
        String kunci = (filter == null) ? "" : filter.trim().toLowerCase();
        List<Kamar> semua = hotelGrand.getDaftarKamar();

        for (int i = 0; i < semua.size(); i++) {
            Kamar k = semua.get(i);
            if (kunci.isEmpty() || k.getInfoTeks().toLowerCase().contains(kunci)
                    || k.getKategori().toLowerCase().contains(kunci)) {
                lvKamar.getItems().add(k.getInfoTeks() + " [" + k.getKategori() + "]");
                indeksTampil.add(i);
            }
        }
    }

    private void setError(TextField tf, Label lbl, String pesan) {
        tf.setStyle(STYLE_ERROR_BORDER);
        lbl.setText(pesan);
    }

    private void bersihkanError() {
        tfNomor.setStyle(""); lblErrorNomor.setText("");
        tfHarga.setStyle(""); lblErrorHarga.setText("");
        cbKategori.setStyle(""); lblErrorKategori.setText("");
        dpTanggal.setStyle(""); lblErrorTanggal.setText("");
        tfKhusus.setStyle(""); lblErrorKhusus.setText("");
    }

    private void resetForm() {
        bersihkanError();
        tfNomor.clear();
        tfHarga.clear();
        cbKategori.setValue(null);
        dpTanggal.setValue(LocalDate.now());
        tfKhusus.clear();
        taCatatan.clear();
        chkSiapHuni.setSelected(true);
    }
}