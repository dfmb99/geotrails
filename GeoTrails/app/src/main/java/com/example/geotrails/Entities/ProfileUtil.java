package com.example.geotrails.Entities;

public class ProfileUtil {

    private String username;
    private String name;
    private String email;
    private String pwd;
    private String phone;
    private String city;
    private String district;
    private String country;
    private String address;
    private String birthDate;
    private String startDate;
    private int role;

    public ProfileUtil(String username, String name, String email, String pwd){
        this.username = username;
        this.name = name;
        this.email = email;
        this.pwd = pwd;
    }

    public void addOpcionalFields(String phone, String city, String district, String country, String address, String birthDate){
        this.phone = phone;
        this.city = city;
        this.district = district;
        this.country = country;
        this.address = address;
        this.birthDate = birthDate;
    }

    public String getUsername(){
        return this.username;
    }

}
