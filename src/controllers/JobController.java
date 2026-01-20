/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package controllers;

import models.JobDAO;

/**
 *
 * @author Dang dinh duc
 */
public class JobController {
    private JobDAO jobDAO;
    
    public JobController() {
        this.jobDAO = new JobDAO();
    }
    
    private int convertStt(String status) {
        if (status.equals("assigne")) {
            return 1;
        } else if (status.equals("confirm")) {
            return 2;
        } else {
            return 3;
        }
    }
    
    public String addJob(String userId, String jobName, String jobDetail, String jobStatus) {
        int status = convertStt(jobStatus);
        boolean store = jobDAO.addJob(userId, jobName, jobDetail, status);
        if (!store) {
            return "System error";
        }
        return "Add job success";
    }
    
    public String updateJob(int id, String jobName, String jobDetail, String jobStatus) {
        JobDAO updateJobDAO = new JobDAO();
        int stt = convertStt(jobStatus);
        boolean update = updateJobDAO.updateJob(id, jobName, jobDetail, stt);
        if(!update) {
            return "Update status fail";
        }
        return "Update job success";
    }
    
    public String deleteJob(int id) {
        JobDAO deleteJobDAO = new JobDAO();
        boolean delete = deleteJobDAO.deleteJob(id);
        if (!delete) {
            return "Delete job fail";
        }
        return "Delete job success";
    }
}
