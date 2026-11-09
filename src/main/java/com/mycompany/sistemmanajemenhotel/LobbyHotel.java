package com.mycompany.sistemmanajemenhotel;

public class LobbyHotel {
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