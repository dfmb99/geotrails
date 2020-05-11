package com.example.geotrails.Utils;

import java.io.Serializable;

public class UserUtil implements Serializable {

    private String username;
    private String email;
    private String name;
    private String password;
    private String cellPhone;
    private String phone;
    private String city;
    private String district;
    private String address;
    private String dateOfBirth;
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

    public void setPhone(String phone) {
        this.phone = phone;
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

    public void setPhoto(String photo) {
        this.photo = photo;
    }


    public void addOptionalFields(String phone, String city, String district, String address, String birthDate, String photo) {
        this.phone = phone;
        this.city = city;
        this.district = district;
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

    public String getCellPhone() {
        return this.cellPhone;
    }

    public String getCity() {
        return this.city;
    }

    public String getDistrict() {
        return this.district;
    }

    public String getAddress() {
        return this.address;
    }

    public String getPhone() {
        return this.phone;
    }

    public String getDateOfBirth() {
        return this.dateOfBirth;
    }

    public Long getStart() {
        return this.start;
    }

    public String getPhoto() {
        return this.photo;
    }

}
