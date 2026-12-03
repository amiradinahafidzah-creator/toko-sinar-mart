package com.sinarmart.model;

public class Pengguna {
    private int id;
    private String nama;
    private String username;
    private String password;
    private String peran;
    private boolean aktif;

    public Pengguna(int id, String nama, String username, String password, String peran, boolean aktif) {
        this.id = id;
        this.nama = nama;
        this.username = username;
        this.password = password;
        this.peran = peran;
        this.aktif = aktif;
    }

    public int getId() { return id; }
    public String getNama() { return nama; }
    public String getUsername() { return username; }
    public String getPassword() { return password; }
    public String getPeran() { return peran; }
    public boolean isAktif() { return aktif; }
}
