package com.example.geotrails.Entities;

import com.fasterxml.jackson.annotation.JsonProperty;

public class ProfileUtil {

    @JsonProperty("username")
    private String username;
    @JsonProperty("name")
    private String name;
    @JsonProperty("email")
    private String email;
    @JsonProperty("pwd")
    private String pwd;

    @JsonProperty("phone")
    private String phone;
    @JsonProperty("city")
    private String city;
    @JsonProperty("district")
    private String district;
    @JsonProperty("country")
    private String country;
    @JsonProperty("address")
    private String address;
    @JsonProperty("birthDate")
    private String birthDate;

    @JsonProperty("startDate")
    private String startDate;
    @JsonProperty("role")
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
