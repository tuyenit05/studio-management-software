/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package controllers;

import java.util.List;
import models.Customer;
import models.CustomerDAO;

/**
 *
 * @author ad
 */
public class CustomerController {
    private CustomerDAO customerDAO;
    
    public CustomerController() {
        this.customerDAO = new CustomerDAO();
    }
    
    public List<Customer> search(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return customerDAO.searchCustomer("");
        }
        return customerDAO.searchCustomer(keyword.trim());
    }
    
    public String addCustomer(String name, String phone, String address, int packagePhoto) {
        boolean add = customerDAO.addCustomer(name, phone, address, packagePhoto);
        if (!add) {
            return "Add customer fail";
        }
        return "Add customer success";
    }
    
    public String updateCustomer(int id, String name, String phone, String address, int packagePhoto) {
        boolean update = customerDAO.updateCustomer(id, name, phone, address, packagePhoto);
        if (!update) {
            return "Update customer fail";
        }
        return "Update customer success";
    }
    
    public String deleteCustomer(int id) {
        boolean delete = customerDAO.deleteCustomer(id);
        if (!delete) {
            return "Delete customer fail";
        }
        return "Delete customer success";
    }
        
}
