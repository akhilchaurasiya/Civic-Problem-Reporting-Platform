package com.techm.cprp.controller;

import java.io.File;
import java.io.IOException;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.techm.cprp.entity.Issue;
import com.techm.cprp.entity.IssueStatus;
import com.techm.cprp.entity.IssueStatusHistory;
import com.techm.cprp.entity.Role;
import com.techm.cprp.entity.User;
import com.techm.cprp.service.IssueService;

import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/staff")
public class StaffController {

    private final IssueService issueService;
    private final String uploadDir = System.getProperty("user.dir") + File.separator + "uploads";

    public StaffController(IssueService issueService) {
        this.issueService = issueService;
        new File(uploadDir).mkdirs();
    }

    private User requireStaff(HttpSession session) {
        User u = (User) session.getAttribute("loggedInUser");
        if (u == null || u.getRole() != Role.STAFF) return null;
        return u;
    }

    // inside StaffController
    @GetMapping("/dashboard")
    public String dashboard(@RequestParam(name = "section", required = false, defaultValue = "dashboard") String section,
                            Model model, HttpSession session) {
        User staff = requireStaff(session);
        if (staff == null) return "redirect:/signin";

        List<Issue> assigned = issueService.findByAssignedToId(staff.getId());

        int total = (assigned == null) ? 0 : assigned.size();
        int inProgressCount = 0, resolvedCount = 0;
        if (assigned != null) {
            for (Issue i : assigned) {
                if (i == null || i.getStatus() == null) continue;
                switch (i.getStatus()) {
                    case IN_PROGRESS: inProgressCount++; break;
                    case RESOLVED_BY_STAFF:
                    case VERIFIED:
                    case RESOLVED: resolvedCount++; break;
                    default: break;
                }
            }
        }

        // prepare resolved list separately (only resolved statuses)
        List<Issue> resolvedIssues = (assigned == null)
                ? List.of()
                : assigned.stream()
                          .filter(i -> i != null && i.getStatus() != null &&
                              (i.getStatus() == IssueStatus.RESOLVED_BY_STAFF
                               || i.getStatus() == IssueStatus.VERIFIED
                               || i.getStatus() == IssueStatus.RESOLVED))
                          .collect(Collectors.toList());

        model.addAttribute("displayName", staff.getUsername());
        model.addAttribute("section", section);
        model.addAttribute("assignedIssues", assigned);
        model.addAttribute("resolvedIssues", resolvedIssues); // NEW
        model.addAttribute("staff", staff);
        model.addAttribute("totalIssues", total);
        model.addAttribute("inProgressCount", inProgressCount);
        model.addAttribute("resolvedCount", resolvedCount);

        return "dashboard/staff-dashboard";
    }
    
    


    /**
     * Quick action: mark a task IN_PROGRESS
     */
    @PostMapping("/issues/{id}/mark-in-progress")
    public String markInProgress(@PathVariable Long id, HttpSession session, RedirectAttributes red) {
        User staff = requireStaff(session);
        if (staff == null) return "redirect:/signin";

        try {
            Issue issue = issueService.findById(id)
                    .orElseThrow(() -> new RuntimeException("Issue not found"));

            if (issue.getAssignedTo() == null || !Objects.equals(issue.getAssignedTo().getId(), staff.getId())) {
                red.addFlashAttribute("error", "This issue is not assigned to you.");
                return "redirect:/staff/dashboard?section=issues";
            }

            issue.setStatus(IssueStatus.IN_PROGRESS);
            issueService.save(issue);

            // also add status history
            IssueStatusHistory hist = new IssueStatusHistory();
            hist.setIssue(issue);
            hist.setStatus(IssueStatus.IN_PROGRESS);
            hist.setChangedAt(LocalDateTime.now());
            hist.setChangedBy(staff);
            issueService.saveStatusHistory(hist);

            red.addFlashAttribute("success", "Issue marked as In Progress.");
        } catch (Exception ex) {
            red.addFlashAttribute("error", "Failed to update status: " + ex.getMessage());
        }

        return "redirect:/staff/dashboard?section=issues";
    }


   
    /**
     * Full update: staff marks resolved_by_staff OR IN_PROGRESS etc.
     * Accepts newStatus param (one of IssueStatus enum names), comment and proofImage.
     */
    @PostMapping("/issues/{id}/update-status")
    public String updateStatus(@PathVariable Long id,
                               @RequestParam(name = "newStatus") String newStatus,
                               @RequestParam(name = "comment", required = false) String comment,
                               @RequestParam(name = "proofImage", required = false) MultipartFile proofImage,
                               RedirectAttributes red, HttpSession session) {
        User staff = requireStaff(session);
        if (staff == null) return "redirect:/signin";

        try {
            Issue issue = issueService.findById(id)
                    .orElseThrow(() -> new RuntimeException("Issue not found"));

            if (issue.getAssignedTo() == null || !Objects.equals(issue.getAssignedTo().getId(), staff.getId())) {
                red.addFlashAttribute("error", "This issue is not assigned to you.");
                return "redirect:/staff/dashboard?section=update";
            }

            // File upload
            String storedPath = null;
            if (proofImage != null && !proofImage.isEmpty()) {
                String filename = System.currentTimeMillis() + "_" + StringUtils.cleanPath(proofImage.getOriginalFilename());
                File dest = new File(uploadDir, filename);
                proofImage.transferTo(dest);
                storedPath = "/uploads/" + filename;
            }

            // Convert string to enum
            IssueStatus statusEnum = IssueStatus.valueOf(newStatus);

            // Update Issue
            issue.setStatus(statusEnum);
            if (statusEnum == IssueStatus.RESOLVED_BY_STAFF) {
                issue.setResolvedAt(LocalDateTime.now());
            }
            if (comment != null && !comment.isBlank()) issue.setResolutionDetails(comment);
            if (storedPath != null) issue.setResolvedImageUrl(storedPath);
            issueService.save(issue);

            // Save history
            IssueStatusHistory hist = new IssueStatusHistory();
            hist.setIssue(issue);
            hist.setStatus(statusEnum);
            hist.setChangedAt(LocalDateTime.now());
            hist.setComment(comment);
            hist.setImageUrl(storedPath);
            hist.setChangedBy(staff);
            issueService.saveStatusHistory(hist);

            red.addFlashAttribute("success", "Issue updated successfully with status: " + newStatus);
        } catch (Exception ex) {
            red.addFlashAttribute("error", "Update failed: " + ex.getMessage());
        }

        return "redirect:/staff/dashboard?section=issues";
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/signin";
    }
}
