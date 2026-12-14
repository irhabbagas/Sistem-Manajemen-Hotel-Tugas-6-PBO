package com.mycompany.sistemmanajemenhotel;

import com.mycompany.sistemmanajemenhotel.controller.DashboardController;
import com.mycompany.sistemmanajemenhotel.controller.LoginController;
import com.mycompany.sistemmanajemenhotel.model.*;
import com.mycompany.sistemmanajemenhotel.view.DialogHelper;
import java.io.IOException;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyCodeCombination;
import javafx.scene.input.KeyCombination;
import javafx.stage.Stage;

/**
 * Bootstrapper utama aplikasi Sistem Manajemen Hotel berbasis arsitektur JavaFX MVC.
 */
public class SistemManajemenHotel extends Application {
    private static final String PATH_LOGIN_FXML = "/fxml/LoginView.fxml";
    private static final String PATH_DASHBOARD_FXML = "/fxml/DashboardView.fxml";

    private Hotel hotelGrand;
    private Stage primaryStage;

    @Override
    public void start(Stage stage) {
        this.primaryStage = stage;
        this.hotelGrand = new Hotel("Grand Hotel Lampung");

        try {
            hotelGrand.muatDataDariFile();
        } catch (IOException | ClassNotFoundException e) {
            DialogHelper.tampilkanAlert(AlertType.WARNING, "Peringatan Data",
                    "Gagal memuat data awal: " + e.getMessage());
        }

        if (hotelGrand.getJumlahKamar() == 0) {
            isiDataAwal();
        }

        primaryStage.setOnCloseRequest(event -> {
            if (DialogHelper.tampilkanKonfirmasi("Konfirmasi Keluar", "Tutup Aplikasi", "Simpan data dan keluar?")) {
                try {
                    hotelGrand.simpanDataKeFile();
                } catch (IOException e) {
                    DialogHelper.tampilkanAlert(AlertType.ERROR, "Error Simpan", e.getMessage());
                }
            } else {
                event.consume();
            }
        });

        tampilkanLogin();
        primaryStage.show();
    }

    private void isiDataAwal() {
        try {
            KamarReguler k1 = new KamarReguler("101", 350000, "Single Bed");
            k1.setKategori("Standard");
            KamarSuite k2 = new KamarSuite("201", 1200000, true);
            k2.setKategori("VIP Suite");
            KamarExecutive k3 = new KamarExecutive("301", 2500000, "Meja Rapat");
            k3.setKategori("Executive");

            hotelGrand.tambahKamar(k1);
            hotelGrand.tambahKamar(k2);
            hotelGrand.tambahKamar(k3);
            hotelGrand.tambahTamu(new Tamu("187101001", "Budi Santoso", "budi@email.com"));
        } catch (Exception e) {
            DialogHelper.tampilkanAlert(AlertType.ERROR, "Error Inisialisasi", e.getMessage());
        }
    }

    private void tampilkanLogin() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(PATH_LOGIN_FXML));
            Parent root = loader.load();

            LoginController controller = loader.getController();
            controller.setOnLoginSuccess(this::tampilkanDashboard);

            Scene sceneLogin = new Scene(root, 360, 250);
            sceneLogin.setOnKeyPressed(e -> {
                if (e.getCode() == KeyCode.ESCAPE) {
                    controller.handleShortcutReset();
                }
            });

            primaryStage.setTitle("Login - Grand Hotel Lampung");
            primaryStage.setScene(sceneLogin);
            primaryStage.setResizable(false);
            primaryStage.centerOnScreen();
        } catch (IOException e) {
            DialogHelper.tampilkanAlert(AlertType.ERROR, "Error View", "Gagal memuat LoginView.fxml: " + e.getMessage());
        }
    }

    private void tampilkanDashboard(String namaPetugas) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(PATH_DASHBOARD_FXML));
            Parent root = loader.load();

            DashboardController controller = loader.getController();
            controller.initData(hotelGrand, namaPetugas, this::tampilkanLogin);

            Scene sceneDashboard = new Scene(root, 800, 520);
            sceneDashboard.getAccelerators().put(
                    new KeyCodeCombination(KeyCode.S, KeyCombination.CONTROL_DOWN),
                    controller::handleSimpanData
            );

            primaryStage.setTitle("Dashboard - " + hotelGrand.getNamaHotel());
            primaryStage.setScene(sceneDashboard);
            primaryStage.setResizable(true);
            primaryStage.centerOnScreen();
        } catch (IOException e) {
            DialogHelper.tampilkanAlert(AlertType.ERROR, "Error View", "Gagal memuat DashboardView.fxml: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}