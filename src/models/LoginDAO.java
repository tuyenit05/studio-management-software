/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package models;

import java.sql.Connection;
import java.util.List;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
/**
 *
 * @author Dang dinh duc
 */
public class LoginDAO {
    private Connection connect;
    
    public LoginDAO() {
        this.connect = Connector.getConnection();
    }
    
    public Login login(String email, String password) {
        String sql = "SELECT * FROM users WHERE email = ? AND password = ? AND status = 1";
        try {
            PreparedStatement ps = (PreparedStatement) this.connect.prepareStatement(sql);
            ps.setString(1, email);
            ps.setString(2, password);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                Login login = new Login();
                login.setId(rs.getInt("id"));
                login.setEmail(rs.getString("email"));
                login.setFullName(rs.getString("name"));
                login.setRole(rs.getInt("role"));
                login.setStatus(rs.getInt("status"));
                return login;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }
}
