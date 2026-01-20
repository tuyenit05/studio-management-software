/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package models;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author ad
 */
public class CustomerDAO {
    private Connection connect;
    
    public CustomerDAO() {
        this.connect = Connector.getConnection();
    }
    
    public List<Customer> searchCustomer(String keyword) {
        List<Customer> list = new ArrayList<>();
        String sql = "SELECT * FROM customer WHERE phone LIKE ?";
        try {
            PreparedStatement ps = (PreparedStatement) this.connect.prepareStatement(sql);
            ps.setString(1, "%" + keyword + "%");
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                int id = rs.getInt("id");
                String name = rs.getString("name");
                String phone = rs.getString("phone");
                String address = rs.getString("address");
                int packagePhoto = rs.getInt("package_photo");
                list.add(new Customer(id, name, phone, address, packagePhoto));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }
    
    public boolean addCustomer(String name, String phone, String address, int packagePhoto) {
        String sql = "INSERT INTO `customer`(`name`, `phone`, `address`, `package_photo`) VALUES (?,?,?,?)";
        try {
            PreparedStatement ps = (PreparedStatement) this.connect.prepareStatement(sql);
            ps.setString(1, name);
            ps.setString(2, phone);
            ps.setString(3, address);
            ps.setInt(4, packagePhoto);
            ps.executeUpdate();
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
    
    public boolean updateCustomer(int id, String name, String phone, String address, int packagePhoto) {
        String sql = "UPDATE customer SET name = ?, phone = ?, address = ?, package_photo = ? WHERE id = ?";
        try {
            PreparedStatement ps = (PreparedStatement) this.connect.prepareStatement(sql);
            ps.setString(1, name);
            ps.setString(2, phone);
            ps.setString(3, address);
            ps.setInt(4, packagePhoto);
            ps.setInt(5, id);
            ps.executeUpdate();
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
    
    public boolean deleteCustomer(int id) {
        String sql = "DELETE FROM customer WHERE id = ?";
        try {
            PreparedStatement ps = (PreparedStatement) this.connect.prepareStatement(sql);
            ps.setInt(1, id);            
            ps.executeUpdate();
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
}
