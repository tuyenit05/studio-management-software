/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package controllers;

import javax.swing.JOptionPane;
import models.Login;
import models.LoginDAO;
import models.Session;
import models.User;
import view.UserView;
import view.LoginView;
import view.Admin;

/**
 *
 * @author Dang dinh duc
 */
public class LoginController {
    private LoginDAO loginDAO;
    
    public LoginController() {
        this.loginDAO = new LoginDAO();
    }
    
    public Login login(String email, String password) {
        if (email == null || password == null ||
            email.isEmpty() || password.isEmpty()) {
            return null;
        }
        Login login = loginDAO.login(email, password);
        if (login != null) {
            // session sau khi login 
            Session.getInstance().setUser(
                login.getId(),
                login.getFullName(),
                login.getRole()
            );
        }
        return login; 
    }
}
