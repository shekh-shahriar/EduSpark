package com.eduspark.model;

import jakarta.persistence.Entity;
import jakarta.persistence.Table;

@Entity
@Table(name = "admins")
public class Admin extends User {

    private String designation;

    public Admin() {
        
    }

    public Admin(String name, String email, String password, String phone, String designation) {
        super(name, email, password, phone);         
        this.designation = designation;
    }

    public String getDesignation() {
        return designation; 
    }
    public void setDesignation(String designation) { 
        this.designation = designation;
    }

    @Override public Role getRole() { 
        return Role.ADMIN;
    }
    @Override public String getDashboardPath() { 
        return "/admin/dashboard";
    }
    @Override public String generateSummary() { 
        return "Admin " + getName() + " (" + designation + ")";
    }
}
