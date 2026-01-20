/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package models;

/**
 *
 * @author Dang dinh duc
 */
public class Salary {
    private int id;
    private String name;
    private float salary;
    private int month;
    private int year;
    private int status;

    public Salary(int id, String name, float salary, int status) {
        this.id = id;
        this.name = name;
        this.salary = salary;
        this.status = status;
    }

    

    public Salary(int id, String name, float salary, int month, int year, int status) {
        this.id = id;
        this.name = name;
        this.salary = salary;
        this.month = month;
        this.year = year;
        this.status = status;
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

    public float getSalary() {
        return salary;
    }

    public void setSalary(float salary) {
        this.salary = salary;
    }

    public int getMonth() {
        return month;
    }

    public void setMonth(int month) {
        this.month = month;
    }

    public int getYear() {
        return year;
    }

    public void setYear(int year) {
        this.year = year;
    }

    public int getStatus() {
        return status;
    }

    public void setStatus(int status) {
        this.status = status;
    }

    
   
}
