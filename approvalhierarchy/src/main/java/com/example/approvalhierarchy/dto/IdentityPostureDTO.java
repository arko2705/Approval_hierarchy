package com.example.approvalhierarchy.dto;

import java.util.ArrayList;
import java.util.List;

/**
 * DTO representing the identity security posture of a single employee/user.
 * Contains the computed risk score, risk level, and individual risk factors.
 * Used by the ISPM (Identity Security Posture Management) dashboard.
 */
public class IdentityPostureDTO {

    private Long employeeId;
    private String employeeName;
    private String email;
    private String department;
    private String position;
    private String linkedUsername; // null if no User account linked
    private int riskScore; // 0-100
    private String riskLevel; // LOW, MEDIUM, HIGH, CRITICAL
    private List<String> riskFactors = new ArrayList<>();
    private boolean hasUserAccount;
    private boolean hasManager;
    private List<String> roles = new ArrayList<>();

    // Constructors
    public IdentityPostureDTO() {
    }

    // Getters and Setters
    public Long getEmployeeId() {
        return employeeId;
    }

    public void setEmployeeId(Long employeeId) {
        this.employeeId = employeeId;
    }

    public String getEmployeeName() {
        return employeeName;
    }

    public void setEmployeeName(String employeeName) {
        this.employeeName = employeeName;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getDepartment() {
        return department;
    }

    public void setDepartment(String department) {
        this.department = department;
    }

    public String getPosition() {
        return position;
    }

    public void setPosition(String position) {
        this.position = position;
    }

    public String getLinkedUsername() {
        return linkedUsername;
    }

    public void setLinkedUsername(String linkedUsername) {
        this.linkedUsername = linkedUsername;
    }

    public int getRiskScore() {
        return riskScore;
    }

    public void setRiskScore(int riskScore) {
        this.riskScore = riskScore;
    }

    public String getRiskLevel() {
        return riskLevel;
    }

    public void setRiskLevel(String riskLevel) {
        this.riskLevel = riskLevel;
    }

    public List<String> getRiskFactors() {
        return riskFactors;
    }

    public void setRiskFactors(List<String> riskFactors) {
        this.riskFactors = riskFactors;
    }

    public void addRiskFactor(String factor) {
        this.riskFactors.add(factor);
    }

    public boolean isHasUserAccount() {
        return hasUserAccount;
    }

    public void setHasUserAccount(boolean hasUserAccount) {
        this.hasUserAccount = hasUserAccount;
    }

    public boolean isHasManager() {
        return hasManager;
    }

    public void setHasManager(boolean hasManager) {
        this.hasManager = hasManager;
    }

    public List<String> getRoles() {
        return roles;
    }

    public void setRoles(List<String> roles) {
        this.roles = roles;
    }

    /**
     * Compute the risk level string from the numeric risk score.
     */
    public static String computeRiskLevel(int score) {
        if (score >= 70) return "CRITICAL";
        if (score >= 50) return "HIGH";
        if (score >= 25) return "MEDIUM";
        return "LOW";
    }
}
