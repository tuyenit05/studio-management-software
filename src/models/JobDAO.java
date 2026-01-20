/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package models;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.util.ArrayList;
import java.util.List;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.time.LocalDateTime;

/**
 *
 * @author Dang dinh duc
 */
public class JobDAO {
    private Connection connect;
    
    public JobDAO() {
        this.connect = (Connection) Connector.getConnection();
    }    
    
    public boolean addJob(String userId, String jobName, String jobDetail, int status) {
        String sql = "INSERT INTO jobs(job_name, job_detail, status, user_id, created_at) VALUES (?,?,?,?,?)";
        Timestamp ts = Timestamp.valueOf(LocalDateTime.now());
        try {
            PreparedStatement ps = (PreparedStatement) this.connect.prepareStatement(sql);
            ps.setString(1, jobName);
            ps.setString(2, jobDetail);
            ps.setInt(3, status);
            ps.setString(4, userId);
            ps.setTimestamp(5, ts);
            ps.executeUpdate();
            return true;
        } catch(Exception e) {
            e.printStackTrace();
            return false;
        }
    }
    
    public List<Job> listJob(int employeeNumber) {
        String sql = "SELECT * FROM jobs WHERE user_id = ? AND status <> 0 ORDER BY id DESC";
        try {
            PreparedStatement ps = (PreparedStatement) this.connect.prepareStatement(sql);
            ps.setInt(1, employeeNumber);
            // Nhan du lieu tra ve tu SQL
            ResultSet rs = ps.executeQuery();
            List<Job> jobs = new ArrayList<>();
            while(rs.next()) {
                int id = rs.getInt("id");
                String jobName = rs.getString("job_name");
                String jobDetail = rs.getString("job_detail");
                int status = rs.getInt("status");
                int userId = rs.getInt("user_id");
                String created_at = rs.getString("created_at");
                // Khoi tao 1 doi tuong 
                // gan doi tuong do vao 1 mang de tra ve cho view
                jobs.add(new Job(id, jobName, jobDetail, status, userId, created_at));
            }
            return jobs;
        } catch(Exception e) {
            e.printStackTrace();
            return null;
        }      
    }
    
    public boolean updateJob(int id, String jobName, String jobDetail, int status) {
        String sql = "UPDATE jobs SET job_name = ?, job_detail = ?, status = ?, updated_at = NOW() WHERE id = ?";
        try {
            PreparedStatement ps = (PreparedStatement) this.connect.prepareStatement(sql);
            ps.setString(1, jobName);
            ps.setString(2, jobDetail);
            ps.setInt(3, status);
            ps.setInt(4, id);
            ps.executeUpdate();
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }
    
    public boolean deleteJob(int id) {
        String sql = "UPDATE jobs SET status = 0 WHERE id = ?";
        try {
            PreparedStatement ps = connect.prepareStatement(sql);
            ps.setInt(1, id);
            ps.executeUpdate();
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

}
