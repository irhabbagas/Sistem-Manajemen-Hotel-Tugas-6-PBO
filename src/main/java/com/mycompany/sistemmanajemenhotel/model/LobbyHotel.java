package com.mycompany.sistemmanajemenhotel.model;

import java.io.Serializable;

public class LobbyHotel implements Serializable {
    private static final long serialVersionUID = 1L;
    private String namaLobby;
    private int kapasitasKursi;

    public LobbyHotel(String namaLobby, int kapasitasKursi) {
        this.namaLobby = namaLobby;
        this.kapasitasKursi = kapasitasKursi;
    }

    public void bukaLobby() {
        System.out.println("- " + this.namaLobby + " dibuka. Kapasitas area tunggu: " + this.kapasitasKursi + " kursi.");
    }
}