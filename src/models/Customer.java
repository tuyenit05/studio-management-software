/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package models;

/**
 *
 * @author ad
 */
public class Customer {
    private int id;
    private String name;
    private String phone;
    private String address;
    private int packagePhoto;

    public Customer(int id, String name, String phone, String address, int packagePhoto) {
        this.id = id;
        this.name = name;
        this.phone = phone;
        this.address = address;
        this.packagePhoto = packagePhoto;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getPhone() {
        return phone;
    }

    public void setPhone(String phone) {
        this.phone = phone;
    }

    public String getAddress() {
        return address;
    }

    public void setAddress(String address) {
        this.address = address;
    }

    public int getPackagePhoto() {
        return packagePhoto;
    }

    public void setPackagePhoto(int packagePhoto) {
        this.packagePhoto = packagePhoto;
    }

    
}
