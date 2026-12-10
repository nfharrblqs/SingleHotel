package com.example.singlehotel;

public class Tamu {
    private String _id;
    private String id_tamu;
    private String nik;
    private String no_hp;
    private String nama_tamu;
    private String email;

    public Tamu(String id_tamu, String nik, String no_hp, String nama_tamu, String email){
        this.id_tamu = id_tamu;
        this.nik = nik;
        this.no_hp = no_hp;
        this.nama_tamu = nama_tamu;
        this.email = email;
    }

    public String getId(){
        return _id;
    }
    public String getId_tamu() {
        return id_tamu;
    }

    public String getNik() {
        return nik;
    }

    public String getNo_hp() {
        return no_hp;
    }

    public String getNama_tamu() {
        return nama_tamu;
    }

    public String getEmail() {
        return email;
    }
}
