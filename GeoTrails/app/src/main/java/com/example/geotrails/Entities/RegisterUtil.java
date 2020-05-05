package com.example.geotrails.Entities;

import java.io.Serializable;

public class RegisterUtil implements Serializable {

    private String username;
    private String email;
    private String name;
    private String password;
    private String phone;
    private String cellPhone;
    private String city;
    private String district;
    private String address;
    private String dateOfBirth;
    private String country;
    private String start;
    private int role;

    public RegisterUtil(String username, String name, String email, String pwd){
        this.username = username;
        this.name = name;
        this.email = email;
        this.password = pwd;
    }

    public void addOpcionalFields(String phone, String city, String district, String country, String address, String birthDate){
        this.phone = phone;
        this.city = city;
        this.district = district;
        this.country = country;
        this.address = address;
        this.dateOfBirth = birthDate;
    }

    public String getUsername(){
        return this.username;
    }

}
