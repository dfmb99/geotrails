package com.example.geotrails.Utils;

import java.io.Serializable;

public class UserUtil implements Serializable {

    private String username;
    private String email;
    private String name;
    private String password;
    private String cellPhone;
    private String city;
    private String district;
    private String address;
    private String dateOfBirth;
    private String country;
    private String photo;
    private long start;
    private int role;

    public UserUtil(String username) {
        this.username = username;
    }

    public UserUtil(String username, String name, String email, String pwd) {
        this.username = username;
        this.name = name;
        this.email = email;
        this.password = pwd;
    }


    public void setEmail(String email) {
        this.email = email;
    }

    public void setCellPhone(String cellPhone) {
        this.cellPhone = cellPhone;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public void setDistrict(String district) {
        this.district = district;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public void setCountry(String country) {
        this.country = country;
    }

    public void addOpcionalFields(String phone, String city, String district, String country, String address, String birthDate, String photo) {
        this.cellPhone = phone;
        this.city = city;
        this.district = district;
        this.country = country;
        this.address = address;
        this.dateOfBirth = birthDate;
        this.photo = photo;
    }

    public String getUsername() {
        return this.username;
    }

    public String getEmail() {
        return this.email;
    }

    public String getName() {
        return this.name;
    }

    public String getCellPhone() {return this.cellPhone; }

    public String getCity() {
        return this.city;
    }

    public String getDistrict() {
        return this.district;
    }

    public String getAddress() {
        return this.address;
    }

    public String getCountry() {
        return this.country;
    }

    public Long getStart() {
        return this.start;
    }

    public String getPhoto(){return this.photo;}

}
