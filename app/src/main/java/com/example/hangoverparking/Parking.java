package com.example.hangoverparking;

import android.media.Image;

import java.util.Date;

public class Parking {
    int id;
    String lat;
    String lng;
    String address;
    Date datetime;
    String country;
    String state;
    String postalcode;
    String city;

    public String getState() {
        return state;
    }

    public void setState(String state) {
        this.state = state;
    }

    public String getPostalcode() {
        return postalcode;
    }

    public void setPostalcode(String postalcode) {
        this.postalcode = postalcode;
    }

    public void setImage(int image) {
        this.image = image;
    }

    int image;

    public Parking(int _id, String _lat, String _lng, String _address, Date _datetime, String _country, String _city){

        id= _id;
        lat=_lat;
        lng=_lng;
        address = _address;
        datetime = _datetime;
        country = _country;
        city = _city;
    }

    public Parking(int _image, String _address, String _lat, String _lng, Date _datetime){
        image=_image;
        address=_address;
        lat=_lat;
        lng=_lng;
        datetime=_datetime;
    }

    public  int getImage(){
        return image;
    }


    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getLat() {
        return lat;
    }

    public void setLat(String lat) {
        this.lat = lat;
    }

    public String getLng() {
        return lng;
    }

    public void setLng(String lng) {
        this.lng = lng;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public Date getDatetime() {
        return datetime;
    }

    public void setDatetime(Date datetime) {
        this.datetime = datetime;
    }

    public String getCountry() {
        return country;
    }

    public void setCountry(String country) {
        this.country = country;
    }

    public String getCity() {
        return city;
    }

    public void setCity(String city) {
        this.city = city;
    }

    public Date getDate() {
        return datetime;
    }
}
