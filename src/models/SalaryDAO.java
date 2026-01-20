/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package models;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author ad
 */
public class SalaryDAO {
    private Connection connect;
    
    public SalaryDAO() {
        this.connect = Connector.getConnection();
    }
    
    public boolean checkSalary(int userId, int month, int year) {
        String sql = "SELECT * " +
                    " FROM salary" +
                    " WHERE user_id = ?" +
                    " AND month = ?" +
                    " AND year = ?";
        try {
            PreparedStatement ps = (PreparedStatement) this.connect.prepareStatement(sql);
            ps.setInt(1, userId);
            ps.setInt(2, month);
            ps.setInt(3, year);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }
    
    public void addSalary(int userId, float salary, int month, int year) {
        String sql = "INSERT INTO salary (user_id, status, salary, month, year, created_at) VALUES (?, 0, ?, ?, ?, NOW())";
        try {
            PreparedStatement ps = (PreparedStatement) this.connect.prepareStatement(sql);
            ps.setInt(1, userId);
            ps.setFloat(2, salary);
            ps.setInt(3, month);
            ps.setInt(4, year);
            ps.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    
    public boolean payMonthSalary(int idSalary, int month, int year) {
        String sql = "UPDATE salary SET status = 1, updated_at = NOW() "
           + "WHERE id = ? "
           + "AND month = ? "
           + "AND year = ?";

            //   + "AND status = 0";
        try {
            PreparedStatement ps = (PreparedStatement) this.connect.prepareStatement(sql);
            ps.setInt(1, idSalary);
            ps.setInt(2, month);
            ps.setInt(3, year);
            return ps.executeUpdate() > 0;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }
    
    public List<Salary> listSalary() {
        // Thuc hien lenh truy van CSDL
        String sql = "SELECT salary.id, users.name, salary.salary, salary.month, salary.year, salary.status "
                + "FROM salary JOIN users ON users.id = salary.user_id "
                + "ORDER BY id DESC;";
        try {
            // Thuc thi SQL
            PreparedStatement ps = (PreparedStatement) this.connect.prepareStatement(sql);
            // Nhan du lieu tra ve tu CSDL
            ResultSet rs = ps.executeQuery();
            List<Salary> salaries = new ArrayList<>();
            while(rs.next()) {
                int id = rs.getInt("id");
                String name = rs.getString("name");
                float salary = rs.getFloat("salary");
                int month = rs.getInt("month");
                int year = rs.getInt("year");
                int status = rs.getInt("status");
                // Khoi tao 1 doi tuong
                // Gan doi tuong do vao 1 mang de tra ve cho view
                salaries.add(new Salary(id, name, salary, month, year, status));
            }  
            return salaries;
        } catch (Exception e) {
            e.printStackTrace();
        }
        return null;
    }

    public List<Salary> findByMonthYear(int userId, int month, int year) {
        List<Salary> list = new ArrayList<>();

        String sql = """
            SELECT salary.id, users.name, salary.salary, salary.status
            FROM salary 
            JOIN users ON salary.user_id = users.id
            WHERE salary.user_id = ? AND salary.month = ? AND salary.year = ?
        """;

        try {
            PreparedStatement ps = (PreparedStatement) this.connect.prepareStatement(sql);
            ps.setInt(1, userId);
            ps.setInt(2, month);
            ps.setInt(3, year);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(new Salary(
                    rs.getInt("id"),
                    rs.getString("name"),
                    rs.getFloat("salary"),
                    rs.getInt("status")
                ));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return list;
    }

    public boolean updateSalary(int idUser, float salary, int month, int year) {
        String sql = "UPDATE salary SET salary.salary = ?, updated_at = NOW() WHERE salary.user_id = ? AND month = ? AND year = ?";
        try {
            PreparedStatement ps = this.connect.prepareStatement(sql);
            ps.setFloat(1, salary);
            ps.setInt(2, idUser);
            ps.setInt(3, month);
            ps.setInt(4, year);
            ps.executeUpdate();
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
    
    public boolean deleteSalary(int idSalary) {
        String sql = "DELETE FROM salary WHERE id = ?";
        try {
            PreparedStatement ps = this.connect.prepareStatement(sql);
            ps.setInt(1, idSalary);
            ps.executeUpdate();
            return true;
        } catch(Exception e) {
            e.printStackTrace();
            return false;
        }
    }
    
//    public static void main(String[] args) {
//        SalaryDAO salaryDAO = new SalaryDAO();
//        boolean a = salaryDAO.updateSalary(1, 2000, 1, 2025);
//        System.out.println(a);
//    }
}
