package com.example.approvalhierarchy.controller;

import com.example.approvalhierarchy.dto.IdentityPostureDTO;
import com.example.approvalhierarchy.dto.PostureSummaryDTO;
import com.example.approvalhierarchy.model.Employee;
import com.example.approvalhierarchy.model.User;
import com.example.approvalhierarchy.service.PostureService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

import java.util.List;

/**
 * ISPM (Identity Security Posture Management) Controller.
 * 
 * Provides admin-only endpoints for viewing identity risk scores,
 * orphan account findings, and aggregate security posture metrics.
 * 
 * Accessible only to users with the ADMIN role.
 */
@Controller
@RequestMapping("/posture")
@PreAuthorize("hasRole('ADMIN')")
public class PostureController {

    private final PostureService postureService;

    public PostureController(PostureService postureService) {
        this.postureService = postureService;
    }

    /**
     * Main ISPM dashboard — shows aggregate posture summary and
     * per-identity risk scores sorted by risk (highest first).
     */
    @GetMapping
    public String postureDashboard(Model model) {
        // Compute aggregate summary
        PostureSummaryDTO summary = postureService.computePostureSummary();
        model.addAttribute("summary", summary);

        // Get all identity postures (sorted by risk score desc)
        List<IdentityPostureDTO> identities = postureService.evaluateAllIdentities();
        model.addAttribute("identities", identities);

        return "posture/dashboard";
    }

    /**
     * Findings page — detailed view of orphan user accounts and
     * ghost employee records that need remediation.
     */
    @GetMapping("/findings")
    public String postureFindings(Model model) {
        // Orphan accounts: User records with no linked Employee
        List<User> orphanUsers = postureService.getOrphanUserAccounts();
        model.addAttribute("orphanUsers", orphanUsers);

        // Ghost employees: Employee records with no linked User account
        List<Employee> ghostEmployees = postureService.getGhostEmployees();
        model.addAttribute("ghostEmployees", ghostEmployees);

        // Also pass summary for context
        PostureSummaryDTO summary = postureService.computePostureSummary();
        model.addAttribute("summary", summary);

        return "posture/findings";
    }
}
