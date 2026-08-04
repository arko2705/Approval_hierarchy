package com.example.approvalhierarchy.service;

import com.example.approvalhierarchy.dto.IdentityPostureDTO;
import com.example.approvalhierarchy.dto.PostureSummaryDTO;
import com.example.approvalhierarchy.model.Employee;
import com.example.approvalhierarchy.model.Request;
import com.example.approvalhierarchy.model.User;
import com.example.approvalhierarchy.repository.EmployeeRepository;
import com.example.approvalhierarchy.repository.RequestRepository;
import com.example.approvalhierarchy.repository.UserRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.stream.Collectors;

/**
 * ISPM (Identity Security Posture Management) Service.
 * 
 * Evaluates the security posture of all identities in the system by computing
 * risk scores based on multiple indicators, detecting orphan accounts and
 * ghost identities, and producing aggregate posture metrics.
 * 
 * Risk Scoring Methodology:
 * - Each identity starts at 0 (perfect score)
 * - Risk factors add points (higher = more risky)
 * - Score is capped at 100
 * - Risk levels: LOW (0-24), MEDIUM (25-49), HIGH (50-69), CRITICAL (70-100)
 */
@Service
public class PostureService {

    private final EmployeeRepository employeeRepository;
    private final UserRepository userRepository;
    private final RequestRepository requestRepository;

    public PostureService(EmployeeRepository employeeRepository,
                          UserRepository userRepository,
                          RequestRepository requestRepository) {
        this.employeeRepository = employeeRepository;
        this.userRepository = userRepository;
        this.requestRepository = requestRepository;
    }

    /**
     * Evaluate the identity security posture of all employees in the system.
     * Returns a list of IdentityPostureDTO sorted by risk score (highest first).
     */
    @Transactional(readOnly = true)
    public List<IdentityPostureDTO> evaluateAllIdentities() {
        List<Employee> allEmployees = employeeRepository.findAll();
        List<IdentityPostureDTO> postures = new ArrayList<>();

        for (Employee employee : allEmployees) {
            postures.add(evaluateSingleIdentity(employee));
        }

        // Sort by risk score descending (highest risk first)
        postures.sort(Comparator.comparingInt(IdentityPostureDTO::getRiskScore).reversed());
        return postures;
    }

    /**
     * Evaluate the security posture of a single employee identity.
     * Computes a risk score based on multiple indicators.
     */
    private IdentityPostureDTO evaluateSingleIdentity(Employee employee) {
        IdentityPostureDTO dto = new IdentityPostureDTO();
        dto.setEmployeeId(employee.getId());
        dto.setEmployeeName(employee.getName());
        dto.setEmail(employee.getEmail());
        dto.setDepartment(employee.getDepartment());
        dto.setPosition(employee.getPosition());

        int riskScore = 0;

        // --- Risk Factor 1: No manager assigned (unmanaged identity) ---
        if (employee.getManager() == null) {
            boolean hasSubordinates = !employee.getSubordinates().isEmpty();
            if (hasSubordinates) {
                // Top-level executive — moderate risk (critical account, single point of failure)
                riskScore += 10;
                dto.addRiskFactor("Top-level executive account (no oversight)");
            } else {
                // No manager AND no subordinates — high risk (completely unmanaged)
                riskScore += 20;
                dto.addRiskFactor("Unmanaged identity — no manager assigned");
            }
            dto.setHasManager(false);
        } else {
            dto.setHasManager(true);
        }

        // --- Risk Factor 2: User account linkage check ---
        User userAccount = employee.getUserAccount();
        if (userAccount == null) {
            // Ghost identity — employee exists but cannot log in
            riskScore += 25;
            dto.addRiskFactor("Ghost identity — no user account linked");
            dto.setHasUserAccount(false);
        } else {
            dto.setHasUserAccount(true);
            dto.setLinkedUsername(userAccount.getUsername());

            // Collect role names
            List<String> roleNames = userAccount.getRoles().stream()
                    .map(role -> role.getName())
                    .collect(Collectors.toList());
            dto.setRoles(roleNames);

            // --- Risk Factor 3: Has ADMIN role (elevated privilege) ---
            if (roleNames.contains("ADMIN")) {
                riskScore += 15;
                dto.addRiskFactor("Holds ADMIN role — elevated privilege");
            }

            // --- Risk Factor 4: Multiple roles (potential SoD violation) ---
            if (userAccount.getRoles().size() > 1) {
                riskScore += 10;
                dto.addRiskFactor("Multiple roles assigned (" + roleNames.size() + ") — potential SoD violation");
            }

            // --- Risk Factor 5: Role-position mismatch ---
            if (roleNames.contains("MANAGER") && (employee.getSubordinates() == null || employee.getSubordinates().isEmpty())) {
                riskScore += 10;
                dto.addRiskFactor("MANAGER role but no subordinates — role-position mismatch");
            }
        }

        // --- Risk Factor 6: Missing department (uncategorized identity) ---
        if (employee.getDepartment() == null || employee.getDepartment().trim().isEmpty()) {
            riskScore += 15;
            dto.addRiskFactor("No department assigned — uncategorized identity");
        }

        // --- Risk Factor 7: Missing position ---
        if (employee.getPosition() == null || employee.getPosition().trim().isEmpty()) {
            riskScore += 10;
            dto.addRiskFactor("No position defined — incomplete identity profile");
        }

        // --- Risk Factor 8: Pending requests backlog ---
        long pendingCount = requestRepository.countByApproverIdAndStatus(
                employee.getId(), Request.RequestStatus.PENDING);
        if (pendingCount > 5) {
            riskScore += 10;
            dto.addRiskFactor("High pending request backlog (" + pendingCount + " requests) — approval bottleneck");
        } else if (pendingCount > 0) {
            riskScore += 5;
            dto.addRiskFactor(pendingCount + " pending request(s) awaiting action");
        }

        // Cap the score at 100
        riskScore = Math.min(riskScore, 100);
        dto.setRiskScore(riskScore);
        dto.setRiskLevel(IdentityPostureDTO.computeRiskLevel(riskScore));

        return dto;
    }

    /**
     * Get orphan user accounts — User records with no linked Employee.
     * These are accounts that exist in the authentication system but have
     * no corresponding identity in the employee directory.
     */
    @Transactional(readOnly = true)
    public List<User> getOrphanUserAccounts() {
        return userRepository.findByEmployeeIsNull();
    }

    /**
     * Get ghost employee records — Employee records with no linked User account.
     * These are identities that exist in the directory but have no way to
     * authenticate (potential stale/abandoned records).
     */
    @Transactional(readOnly = true)
    public List<Employee> getGhostEmployees() {
        return employeeRepository.findByUserAccountIsNull();
    }

    /**
     * Compute the aggregate posture summary for the entire organization.
     * This provides the headline metrics for the ISPM dashboard.
     */
    @Transactional(readOnly = true)
    public PostureSummaryDTO computePostureSummary() {
        List<IdentityPostureDTO> allPostures = evaluateAllIdentities();
        PostureSummaryDTO summary = new PostureSummaryDTO();

        summary.setTotalIdentities(allPostures.size());

        // Compute average risk score
        double avgScore = allPostures.stream()
                .mapToInt(IdentityPostureDTO::getRiskScore)
                .average()
                .orElse(0.0);
        summary.setAverageRiskScore(Math.round(avgScore * 10.0) / 10.0); // 1 decimal place

        // Count by risk level
        long critical = allPostures.stream().filter(p -> "CRITICAL".equals(p.getRiskLevel())).count();
        long high = allPostures.stream().filter(p -> "HIGH".equals(p.getRiskLevel())).count();
        long medium = allPostures.stream().filter(p -> "MEDIUM".equals(p.getRiskLevel())).count();
        long low = allPostures.stream().filter(p -> "LOW".equals(p.getRiskLevel())).count();

        summary.setCriticalRiskCount(critical);
        summary.setHighRiskCount(high);
        summary.setMediumRiskCount(medium);
        summary.setLowRiskCount(low);

        // Orphan counts
        summary.setOrphanUserAccounts(getOrphanUserAccounts().size());
        summary.setGhostEmployees(getGhostEmployees().size());

        // SoD violations (users with multiple roles)
        long multiRoleCount = allPostures.stream()
                .filter(p -> p.getRoles().size() > 1)
                .count();
        summary.setUsersWithMultipleRoles(multiRoleCount);

        // Unmanaged identities
        long unmanagedCount = allPostures.stream()
                .filter(p -> !p.isHasManager())
                .count();
        summary.setUnmanagedIdentities(unmanagedCount);

        // Compute posture grade
        summary.setPostureGrade(PostureSummaryDTO.computeGrade(avgScore));

        return summary;
    }
}
