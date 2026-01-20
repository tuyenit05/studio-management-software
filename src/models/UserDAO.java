/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package models;

import java.sql.Statement;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;


/**
 *
 * @author Dang dinh duc
 */
public class UserDAO {
    // Ket noi toi DB
    private Connection connect;
    
    public UserDAO() {
        this.connect = (Connection) Connector.getConnection();
    }
    
    public List<User> listUser() {
        // Thuc hien lenh truy van CSDL
        String sql = "SELECT * FROM users WHERE status = 1 AND role = 0 ORDER BY id ASC";
        try {
            // Thuc thi SQL
            PreparedStatement ps = (PreparedStatement) this.connect.prepareStatement(sql);
            // Nhan du lieu tra ve tu CSDL
            ResultSet rs = ps.executeQuery();
            List<User> users = new ArrayList<>();
            while(rs.next()) {
                int id = rs.getInt("id");
                String name = rs.getString("name");
                String email = rs.getString("email");
                String address = rs.getString("address");
                String phone = rs.getString("phone");
                // Khoi tao 1 doi tuong
                // Gan doi tuong do vao 1 mang de tra ve cho view
                users.add(new User(id, name, email, address, phone));
            }  
            return users;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }
    
    public boolean addUser(String name, String email, String address, String phone) {
        String sql = "INSERT INTO users(name, email, address, phone, role, password, status, created_at) VALUES(?,?,?,?,0,0,1, NOW())";
        try {
            PreparedStatement ps= this.connect.prepareStatement(sql);
            ps.setString(1, name);
            ps.setString(2, email);
            ps.setString(3, address);
            ps.setString(4, phone);
            ps.executeUpdate();
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    
    public boolean updateUser(int id, String fullName, String email, String address, String phone) {
        String sql = "UPDATE users SET name = ?, email = ?, address = ?, phone = ?, updated_at = NOW() WHERE id = ?";
        try {
            // Update thông tin user
            PreparedStatement ps = this.connect.prepareStatement(sql);
            ps.setString(1, fullName);
            ps.setString(2, email);
            ps.setString(3, address);
            ps.setString(4, phone);
            ps.setInt(5, id);
            ps.executeUpdate();
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    
    public boolean deleteEditor(int idUser) {
        String sql = "UPDATE users SET status = 0, updated_at = NOW() WHERE id = ?";
        try {
            PreparedStatement ps = connect.prepareStatement(sql);
            ps.setInt(1, idUser);
            ps.executeUpdate();
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
    
    public List<JobStatistic> jobStatistic(int editorId) {
        String sql = "SELECT id, created_at FROM jobs WHERE user_id = ? AND status = 3";
        try {
            PreparedStatement ps = connect.prepareStatement(sql);
            ps.setInt(1, editorId);
            ResultSet rs = ps.executeQuery();
            List<JobStatistic> statistic = new ArrayList<>();
            Map<String, Integer> monthCount = new TreeMap<>(); // TreeMap để sắp xếp tháng
            while (rs.next()) {
                Timestamp ts = rs.getTimestamp("created_at");
                Calendar cal = Calendar.getInstance();
                cal.setTime(new Date(ts.getTime()));
                String month = cal.get(Calendar.YEAR) + "-" + (cal.get(Calendar.MONTH) + 1);
                monthCount.put(month, monthCount.getOrDefault(month, 0) + 1);
            }
            for (Map.Entry<String, Integer> entry : monthCount.entrySet()) {
                statistic.add(new JobStatistic(entry.getKey(), entry.getValue()));
            }
            return statistic;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }
    
    public boolean checkPassword(int userId, String password) {
        String sql = "SELECT id FROM users WHERE id = ? AND password = ?";
        try {
            PreparedStatement ps = connect.prepareStatement(sql);
            ps.setInt(1, userId);
            ps.setString(2, password);
            ResultSet rs = ps.executeQuery();
            return rs.next(); // ton tai thi dung mat khau
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    // 
    public boolean updatePassword(int userId, String newPassword) {
        String sql = "UPDATE users SET password = ? WHERE id = ?";
        try {
            PreparedStatement ps = connect.prepareStatement(sql);
            ps.setString(1, newPassword);
            ps.setInt(2, userId);
            return ps.executeUpdate() > 0; // >0 là update thành công
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }
    
//    public boolean resetPassword(int userId, String newPassword) {
//        String sql = "UPDATE users SET password = ? WHERE id = ?";
//        try {
//            PreparedStatement ps = connect.prepareStatement(sql);
//            ps.setString(1, newPassword);
//            ps.setInt(2, userId);
//            return ps.executeUpdate() > 0;
//        } catch (Exception e) {
//            e.printStackTrace();
//        }
//        return false;
//    }

}
