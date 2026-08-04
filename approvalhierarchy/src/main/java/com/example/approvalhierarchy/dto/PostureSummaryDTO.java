package com.example.approvalhierarchy.dto;

/**
 * DTO representing the aggregate identity security posture summary.
 * Provides organization-wide ISPM metrics for the dashboard.
 */
public class PostureSummaryDTO {

    private long totalIdentities;
    private double averageRiskScore;
    private long criticalRiskCount;
    private long highRiskCount;
    private long mediumRiskCount;
    private long lowRiskCount;
    private long orphanUserAccounts;    // Users with no Employee
    private long ghostEmployees;         // Employees with no User account
    private long usersWithMultipleRoles; // Potential SoD violations
    private long unmanagedIdentities;    // Employees with no manager
    private String postureGrade;         // A, B, C, D, F

    public PostureSummaryDTO() {
    }

    // Getters and Setters
    public long getTotalIdentities() {
        return totalIdentities;
    }

    public void setTotalIdentities(long totalIdentities) {
        this.totalIdentities = totalIdentities;
    }

    public double getAverageRiskScore() {
        return averageRiskScore;
    }

    public void setAverageRiskScore(double averageRiskScore) {
        this.averageRiskScore = averageRiskScore;
    }

    public long getCriticalRiskCount() {
        return criticalRiskCount;
    }

    public void setCriticalRiskCount(long criticalRiskCount) {
        this.criticalRiskCount = criticalRiskCount;
    }

    public long getHighRiskCount() {
        return highRiskCount;
    }

    public void setHighRiskCount(long highRiskCount) {
        this.highRiskCount = highRiskCount;
    }

    public long getMediumRiskCount() {
        return mediumRiskCount;
    }

    public void setMediumRiskCount(long mediumRiskCount) {
        this.mediumRiskCount = mediumRiskCount;
    }

    public long getLowRiskCount() {
        return lowRiskCount;
    }

    public void setLowRiskCount(long lowRiskCount) {
        this.lowRiskCount = lowRiskCount;
    }

    public long getOrphanUserAccounts() {
        return orphanUserAccounts;
    }

    public void setOrphanUserAccounts(long orphanUserAccounts) {
        this.orphanUserAccounts = orphanUserAccounts;
    }

    public long getGhostEmployees() {
        return ghostEmployees;
    }

    public void setGhostEmployees(long ghostEmployees) {
        this.ghostEmployees = ghostEmployees;
    }

    public long getUsersWithMultipleRoles() {
        return usersWithMultipleRoles;
    }

    public void setUsersWithMultipleRoles(long usersWithMultipleRoles) {
        this.usersWithMultipleRoles = usersWithMultipleRoles;
    }

    public long getUnmanagedIdentities() {
        return unmanagedIdentities;
    }

    public void setUnmanagedIdentities(long unmanagedIdentities) {
        this.unmanagedIdentities = unmanagedIdentities;
    }

    public String getPostureGrade() {
        return postureGrade;
    }

    public void setPostureGrade(String postureGrade) {
        this.postureGrade = postureGrade;
    }

    /**
     * Compute the posture grade from the average risk score.
     * Lower average risk = better grade.
     */
    public static String computeGrade(double avgRiskScore) {
        if (avgRiskScore <= 15) return "A";
        if (avgRiskScore <= 30) return "B";
        if (avgRiskScore <= 50) return "C";
        if (avgRiskScore <= 70) return "D";
        return "F";
    }
}
