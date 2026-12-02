package com.techm.cprp.controller;

import java.util.List;
import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.techm.cprp.entity.Issue;
import com.techm.cprp.entity.IssueCategory;
import com.techm.cprp.entity.IssueStatus;
import com.techm.cprp.entity.Role;
import com.techm.cprp.entity.User;
import com.techm.cprp.repository.IssueRepository;
import com.techm.cprp.repository.IssueCategoryRepository;
import com.techm.cprp.repository.UserRepository;
import com.techm.cprp.service.IssueService;

import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/head")
public class DepartmentHeadController {

	@Autowired
	private PasswordEncoder passwordEncoder; // inject
	
    private final IssueRepository issueRepository;
    private final UserRepository userRepository;
    private final IssueCategoryRepository categoryRepository;
    private final IssueService issueService;

    public DepartmentHeadController(IssueRepository issueRepository,
                                    UserRepository userRepository,
                                    IssueCategoryRepository categoryRepository,
                                    IssueService issueService) {
        this.issueRepository = issueRepository;
        this.userRepository = userRepository;
        this.categoryRepository = categoryRepository;
        this.issueService = issueService;
    }

    private User requireHead(HttpSession session) {
        User u = (User) session.getAttribute("loggedInUser");
        if (u == null || u.getRole() != Role.HEAD) return null;
        return u;
    }

    @GetMapping("/dashboard")
    public String dashboard(@RequestParam(name = "section", required = false, defaultValue = "dashboard") String section,
                            @RequestParam(name = "editId", required = false) Long editId,
                            Model model,
                            HttpSession session) {

        User head = requireHead(session);
        if (head == null) {
            return "redirect:/signin";
        }

        model.addAttribute("displayName", head.getUsername());
        model.addAttribute("section", section);

        IssueCategory dept = head.getDepartment();

        List<Issue> issues = (dept != null) ? issueService.findByForwardedTo(dept) : List.of();
        model.addAttribute("issues", issues);

        List<User> staffList = (dept != null)
                ? userRepository.findByDepartmentAndRole(dept, Role.STAFF)
                : List.of();
        model.addAttribute("staffList", staffList);

        if (editId != null) {
            Optional<User> opt = userRepository.findById(editId);
            if (opt.isPresent()) {
                User s = opt.get();
                if (s.getDepartment() != null && dept != null && s.getDepartment().getId().equals(dept.getId())) {
                    model.addAttribute("editStaff", s);
                }
            }
        }

        model.addAttribute("totalIssues", issues.size());
        model.addAttribute("openCount", issues.stream().filter(i -> i.getStatus() == null || i.getStatus() == IssueStatus.REPORTED).count());

        return "dashboard/head-dashboard";
    }

    @PostMapping("/staff")
    public String addStaff(@RequestParam String username,
                           @RequestParam String email,
                           @RequestParam String password,
                           RedirectAttributes red,
                           HttpSession session) {
        User head = requireHead(session);
        if (head == null) return "redirect:/signin";

        User s = new User();
        s.setUsername(username);
        s.setEmail(email);
        s.setPassword(passwordEncoder.encode(password));
        s.setRole(Role.STAFF);
        s.setEnabled(true);
        s.setApproved(true);
        s.setDepartment(head.getDepartment());

        userRepository.save(s);
        red.addFlashAttribute("success", "Staff added");
        return "redirect:/head/dashboard?section=staff";
    }

    @PostMapping("/staff/{id}/update")
    public String updateStaff(@PathVariable Long id,
                              @RequestParam String username,
                              @RequestParam String email,
                              @RequestParam(required = false) String password,
                              RedirectAttributes red,
                              HttpSession session) {
        User head = requireHead(session);
        if (head == null) return "redirect:/signin";

        Optional<User> opt = userRepository.findById(id);
        if (opt.isEmpty()) {
            red.addFlashAttribute("error", "Staff not found");
            return "redirect:/head/dashboard?section=staff";
        }

        User staff = opt.get();
        IssueCategory dept = head.getDepartment();

        if (staff.getDepartment() == null || dept == null || !staff.getDepartment().getId().equals(dept.getId())) {
            red.addFlashAttribute("error", "Not authorized");
            return "redirect:/head/dashboard?section=staff";
        }

        staff.setUsername(username);
        staff.setEmail(email);
        if (password != null && !password.isBlank()) {
            staff.setPassword(passwordEncoder.encode(password));
        }
        userRepository.save(staff);
        red.addFlashAttribute("success", "Staff updated");
        return "redirect:/head/dashboard?section=staff";
    }

    @PostMapping("/staff/{id}/delete")
    public String deleteStaff(@PathVariable Long id, RedirectAttributes red, HttpSession session) {
        User head = requireHead(session);
        if (head == null) return "redirect:/signin";

        Optional<User> opt = userRepository.findById(id);
        if (opt.isEmpty()) {
            red.addFlashAttribute("error", "Staff not found");
            return "redirect:/head/dashboard?section=staff";
        }
        User staff = opt.get();
        IssueCategory dept = head.getDepartment();

        if (staff.getDepartment() == null || dept == null || !staff.getDepartment().getId().equals(dept.getId())) {
            red.addFlashAttribute("error", "Not authorized to delete this staff");
            return "redirect:/head/dashboard?section=staff";
        }

        staff.setEnabled(false);
        userRepository.save(staff);

        red.addFlashAttribute(
                "success", "Staff deactivated successfully");
        return "redirect:/head/dashboard?section=staff";
    }

    //
    // NEW: assign an issue to a staff member (head action)
    //
    @PostMapping("/issues/{id}/assign")
    public String assignIssueToStaff(@PathVariable Long id,
                                     @RequestParam("staffId") Long staffId,
                                     RedirectAttributes red,
                                     HttpSession session) {
        User head = requireHead(session);
        if (head == null) return "redirect:/signin";

        Optional<User> staffOpt = userRepository.findById(staffId);
        if (staffOpt.isEmpty()) {
            red.addFlashAttribute("error", "Staff not found");
            return "redirect:/head/dashboard?section=issues";
        }
        User staff = staffOpt.get();
        
        if (staff.getRole() != Role.STAFF
                || !staff.isEnabled()
                || !staff.isApproved()) {

            red.addFlashAttribute(
                    "error", "Staff is inactive or not approved");

            return "redirect:/head/dashboard?section=issues";
        }

        // ensure staff belongs to same department
        IssueCategory dept = head.getDepartment();
        if (dept == null || staff.getDepartment() == null || !dept.getId().equals(staff.getDepartment().getId())) {
            red.addFlashAttribute("error", "Not authorized to assign to this staff");
            return "redirect:/head/dashboard?section=issues";
        }

        try {
            issueService.assignIssueToStaff(id, staffId);
            red.addFlashAttribute("success", "Issue assigned to " + staff.getUsername());
        } catch (Exception ex) {
            red.addFlashAttribute("error", "Failed to assign issue: " + ex.getMessage());
        }
        return "redirect:/head/dashboard?section=issues";
    }

    //
    // NEW: head confirms final resolution (after staff marked resolved)
    //
    @PostMapping("/issues/{id}/confirm")
    public String confirmResolved(@PathVariable Long id,
                                  RedirectAttributes red,
                                  HttpSession session) {
        User head = requireHead(session);
        if (head == null) return "redirect:/signin";

        // fetch and validate issue belongs to head's department
        Optional<Issue> opt = issueService.findById(id);
        if (opt.isEmpty()) {
            red.addFlashAttribute("error", "Issue not found");
            return "redirect:/head/dashboard?section=issues";
        }
        Issue issue = opt.get();
        IssueCategory dept = head.getDepartment();
        if (dept == null || issue.getForwardedTo() == null || !dept.getId().equals(issue.getForwardedTo().getId())) {
            red.addFlashAttribute("error", "Not authorized to confirm this issue");
            return "redirect:/head/dashboard?section=issues";
        }

        try {
            issueService.updateStatus(id, IssueStatus.RESOLVED);
            red.addFlashAttribute("success", "Issue confirmed as resolved");
        } catch (Exception e) {
            red.addFlashAttribute("error", "Failed to update status: " + e.getMessage());
        }
        return "redirect:/head/dashboard?section=issues";
    }

    //
    // NEW: view a specific staff and the issues assigned to them (head-only)
    //
    @GetMapping("/staff/{id}")
    public String viewStaff(@PathVariable Long id, Model model, HttpSession session) {
        User head = requireHead(session);
        if (head == null) return "redirect:/signin";

        IssueCategory dept = head.getDepartment();
        Optional<User> opt = userRepository.findById(id);
        if (opt.isEmpty()) {
            return "redirect:/head/dashboard?section=staff";
        }
        User staff = opt.get();
        if (staff.getDepartment() == null || dept == null || !staff.getDepartment().getId().equals(dept.getId())) {
            return "redirect:/head/dashboard?section=staff";
        }

        // prepare same model as dashboard but with selected staff
        model.addAttribute("displayName", head.getUsername());
        model.addAttribute("section", "staff");

        List<Issue> issues = (dept != null) ? issueService.findByForwardedTo(dept) : List.of();
        model.addAttribute("issues", issues);

        List<User> staffList = (dept != null)
                ? userRepository.findByDepartmentAndRole(dept, Role.STAFF)
                : List.of();
        model.addAttribute("staffList", staffList);

        model.addAttribute("selectedStaff", staff);
        model.addAttribute("staffIssues", issueService.findByAssignedToId(staff.getId()));

        model.addAttribute("totalIssues", issues.size());
        model.addAttribute("openCount", issues.stream().filter(i -> i.getStatus() == null || i.getStatus() == IssueStatus.REPORTED).count());

        return "dashboard/head-dashboard";
    }

    @GetMapping("/profile")
    public String profile(Model model, HttpSession session) {
        User head = requireHead(session);
        if (head == null) return "redirect:/signin";

        model.addAttribute("head", head);
        model.addAttribute("profile", head.getProfile());
        return "dashboard/head-profile";
    }

    @PostMapping("/profile/update")
    public String updateProfile(@RequestParam String username,
                                @RequestParam String email,
                                @RequestParam(required = false) String password,
                                RedirectAttributes red,
                                HttpSession session) {
        User head = requireHead(session);
        if (head == null) return "redirect:/signin";

        head.setUsername(username);
        head.setEmail(email);
        if (password != null && !password.isBlank()) {
            head.setPassword(passwordEncoder.encode(password));
        }
        userRepository.save(head);
        session.setAttribute("loggedInUser", head);
        red.addFlashAttribute("success", "Profile updated");
        return "redirect:/head/profile";
    }

    @GetMapping("/logout")
    public String logout(HttpSession session) {
        session.invalidate();
        return "redirect:/signin";
    }
}
