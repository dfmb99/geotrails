package com.example.geotrails.Utils;

import java.io.Serializable;

public class UserUtil implements Serializable {

    String username, email, name, password, phone, city, country, address, dateOfBirth, photo, type;
    long start;
    int role, score;

    public UserUtil(String username) {
        this.username = username;
    }

    public UserUtil(String username, String name, String email, String pwd) {
        this.username = username;
        this.name = name;
        this.email = email;
        this.password = pwd;
    }

    public UserUtil(String username, String name, String email, String photo, String type) {
        this.username = username;
        this.name = name;
        this.email = email;
        this.photo = photo;
        this.type = type;
    }

    public int getScore() {
        return score;
    }

    public UserUtil(String username, String name, String email, String photo, String type, int score) {
        this.username = username;
        this.name = name;
        this.email = email;
        this.photo = photo;
        this.type = type;
        this.score = score;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setCellPhone(String cellPhone) {
        this.phone = cellPhone;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public void setCountry(String country) {
        this.country = country;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public void setPhoto(String photo) {
        this.photo = photo;
    }


    public void addOptionalFields(String cellPhone, String city, String district, String address, String birthDate, String photo) {
        this.phone = cellPhone;
        this.city = city;
        this.country = district;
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
        return this.phone;
    }

    public String getCity() {
        return this.city;
    }

    public String getCountry() {
        return this.country;
    }

    public String getAddress() {
        return this.address;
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
