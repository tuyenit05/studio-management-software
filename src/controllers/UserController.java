/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package controllers;

import models.UserDAO;
import java.util.List;
import models.JobStatistic;


/**
 *
 * @author Dang dinh duc
 */
public class UserController {
    private UserDAO userDAO;
    
    public UserController() {
        this.userDAO = new UserDAO();
    }
    
    public String addUser(String fullName, String email, String address, String phone) {
        boolean store = userDAO.addUser(fullName, email, address, phone);
        if (store) {
            return "success";
        }
        return "errors";
    }
    
    public String editUser(int id, String fullName, String email, String address, String phone) {
        boolean store = userDAO.updateUser(id, fullName, email, address, phone);
        if (store) {
            return "success";
        }
        return "errors";
    }
    
    public String delete(int id) {
        if (userDAO.deleteEditor(id)) {
            return "success";
        }
        return "errors";
    }
    
    public List<JobStatistic> jobStatistic(int editorId) {
        UserDAO jobStatistic = new UserDAO();
        return jobStatistic.jobStatistic(editorId);
    }  
    
    public boolean changePassword(int userId, String oldPass, String newPass) {
        if (!userDAO.checkPassword(userId, oldPass)) {
            return false;
        }
        return userDAO.updatePassword(userId, newPass);
    }
}
