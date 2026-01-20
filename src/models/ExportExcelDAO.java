/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package models;

import java.sql.Connection;
import java.util.List;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.ArrayList;
/**
 *
 * @author Dang dinh duc
 */
public class ExportExcelDAO {
    private Connection connect;
    
    public ExportExcelDAO() {
        this.connect = Connector.getConnection();
    }
    
    protected String convertStatus(int status) {
        switch(status) {
            case 1:
                return "assign";
            case 2:
                return "confirm";
            case 3: 
                return "complete";
            default:
                return "";
        }
    }
    
    public List<ExportExcel> exportExcel(String editorId) {
        List<ExportExcel> export = new ArrayList<>();
        String sql = "SELECT * FROM jobs WHERE user_id = ? ORDER BY id DESC";
        try {
            PreparedStatement ps = connect.prepareStatement(sql);
            ps.setString(1, editorId);
            ResultSet rs = ps.executeQuery();
            while(rs.next()) {
                String id = rs.getString("id");
                String name = rs.getString("job_name");
                String detail = rs.getString("job_detail");
                String status = convertStatus(rs.getInt("status"));
                export.add(new ExportExcel(id, name, detail, status));
            }
            return export;
        } catch (Exception e) {
            e.printStackTrace();
            return null;
        }
    }

}
