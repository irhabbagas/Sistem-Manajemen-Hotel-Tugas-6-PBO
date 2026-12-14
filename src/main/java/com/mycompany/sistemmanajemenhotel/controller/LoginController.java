package com.mycompany.sistemmanajemenhotel.controller;

import java.util.function.Consumer;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

/**
 * Controller untuk menangani otentikasi petugas pada halaman LoginView.fxml.
 */
public class LoginController {
    private static final String USERNAME_PETUGAS = "admin";
    private static final String PASSWORD_PETUGAS = "1234";

    @FXML private TextField tfUsername;
    @FXML private PasswordField pfPassword;
    @FXML private Label lblInfoLogin;

    private Consumer<String> onLoginSuccess;

    public void setOnLoginSuccess(Consumer<String> onLoginSuccess) {
        this.onLoginSuccess = onLoginSuccess;
    }

    @FXML
    private void handleLogin() {
        String user = tfUsername.getText().trim();
        String pass = pfPassword.getText();

        if (user.equalsIgnoreCase(USERNAME_PETUGAS) && pass.equals(PASSWORD_PETUGAS)) {
            bersihkanForm("Tekan Enter untuk masuk, ESC untuk reset.");
            if (onLoginSuccess != null) {
                onLoginSuccess.accept(user);
            }
        } else {
            lblInfoLogin.setText("Login gagal! Gunakan admin / 1234.");
        }
    }

    @FXML
    private void handleReset() {
        bersihkanForm("Form login dibersihkan.");
    }

    public void handleShortcutReset() {
        bersihkanForm("Shortcut [ESC]: Form direset.");
    }

    private void bersihkanForm(String pesan) {
        tfUsername.clear();
        pfPassword.clear();
        lblInfoLogin.setText(pesan);
    }
}