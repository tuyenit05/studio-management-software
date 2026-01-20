/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package controllers;

import java.time.LocalDate;
import java.util.List;
import javax.swing.JOptionPane;
import models.Salary;
import models.SalaryDAO;

/**
 *
 * @author ad
 */
public class SalaryController {
    private SalaryDAO salaryDAO;
    
    public SalaryController() {
        this.salaryDAO = new SalaryDAO();
    }
    
    // update status = 1
    public void paySalary(int Id, int month, int year) {
        boolean store = salaryDAO.payMonthSalary(Id, month, year);
    }
        
    // user tim kiem
    public List<Salary> findSalary(int userId, int month, int year) {
        return salaryDAO.findByMonthYear(userId, month, year);
    }
    
    // admin them moi
    public void addSalary(int userId, float salary, int month, int year) {
        // Kiểm tra salary đã tồn tại chưa
        boolean exists = salaryDAO.checkSalary(userId, month, year);
        if (!exists) {
            // Nếu chưa tồn tại thêm mới
            salaryDAO.addSalary(userId, salary, month, year);
        } else {
            JOptionPane.showMessageDialog(null, "Bảng lương của nhân viên đã tồn tại");
            System.out.println("Salary đã tồn tại cho userId=" + userId);
        }
    }
    
    public void updateSalary(int idUser, float salary, int month, int year) {
        boolean update = salaryDAO.updateSalary(idUser, salary, month, year);
    }
    
    public void deleteSalary(int idSalary) {
        boolean delete = salaryDAO.deleteSalary(idSalary);
    }
}
