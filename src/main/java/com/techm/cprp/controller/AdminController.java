package com.techm.cprp.controller;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;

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
import com.techm.cprp.repository.IssueCategoryRepository;
import com.techm.cprp.repository.IssueRepository;
import com.techm.cprp.repository.UserRepository;

import jakarta.servlet.http.HttpSession;

@Controller
@RequestMapping("/admin")
public class AdminController {

	@Autowired
	private PasswordEncoder passwordEncoder; // inject
    private final IssueRepository issueRepository;
    private final UserRepository userRepository;
    private final IssueCategoryRepository categoryRepository;

    public AdminController(IssueRepository issueRepository,
                           UserRepository userRepository,
                           IssueCategoryRepository categoryRepository) {
        this.issueRepository = issueRepository;
        this.userRepository = userRepository;
        this.categoryRepository = categoryRepository;
    }

    // Require admin on each admin endpoint
    private boolean requireAdmin(HttpSession session) {
        User logged = (User) session.getAttribute("loggedInUser");
        return logged != null && (logged.getRole() == Role.ADMIN || "ADMIN".equalsIgnoreCase(String.valueOf(logged.getRole())));
    }

    @GetMapping("/dashboard")
    public String showAdminDashboard(HttpSession session) {
        if (!requireAdmin(session)) return "redirect:/signin";
        return "dashboard/admin-dashboard";
    }

    /**
     * Main admin page. Use ?section=dashboard|users|categories|heads|issues|notifications|payments|staff
     */
    @GetMapping({"", "/"})
    public String adminHome(@RequestParam(name = "section", required = false, defaultValue = "dashboard") String section,
                            Model model,
                            HttpSession session) {

        // require login (session check)
        User logged = (User) session.getAttribute("loggedInUser");
        if (logged == null || logged.getRole() != Role.ADMIN) {
            return "redirect:/signin";
        }

        // fetch lists
        List<Issue> issues = issueRepository.findAll();
        List<User> users = userRepository.findAll();
        List<IssueCategory> categories = categoryRepository.findAll();
        List<User> heads = userRepository.findByRole(Role.HEAD);

        // counts
        long total = issues.size();
        long resolved = issueRepository.countByStatus(IssueStatus.RESOLVED);
        long inProgress = issueRepository.countByStatus(IssueStatus.IN_PROGRESS);
        long pending = issueRepository.countByStatus(IssueStatus.REPORTED)
                       + issueRepository.countByStatus(IssueStatus.FORWARDED)
                       + issueRepository.countByStatus(IssueStatus.ASSIGNED);

        // unassigned issues (not forwarded/assigned/resolved) - show recent ones
        List<Issue> unassigned = issues.stream()
                .filter(i -> i.getStatus() == IssueStatus.REPORTED || i.getForwardedTo() == null)
                .sorted((a,b) -> {
                    if (a.getReportedAt() == null) return 1;
                    if (b.getReportedAt() == null) return -1;
                    return b.getReportedAt().compareTo(a.getReportedAt());
                })
                .limit(10)
                .collect(Collectors.toList());

        // display name for header
        String displayName = logged.getUsername();
        model.addAttribute("displayName", displayName);

        // Pass data according to section
        model.addAttribute("section", section);
        model.addAttribute("issues", issues);
        // Manage Users: show citizens only
        List<User> citizens = users.stream().filter(u -> u.getRole() == Role.CITIZEN).collect(Collectors.toList());
        model.addAttribute("users", citizens);

        model.addAttribute("categories", categories);
        model.addAttribute("heads", heads);

        // staff lists (users with Role.STAFF)
        List<User> staffApproved = users.stream().filter(u -> u.getRole() == Role.STAFF && Boolean.TRUE.equals(u.isApproved())).collect(Collectors.toList());
        List<User> staffPending = users.stream().filter(u -> u.getRole() == Role.STAFF && !Boolean.TRUE.equals(u.isApproved())).collect(Collectors.toList());
        model.addAttribute("staffList", staffApproved);
        model.addAttribute("pendingStaffRequests", staffPending);

        model.addAttribute("totalIssues", total);
        model.addAttribute("resolvedCount", resolved);
        model.addAttribute("inProgressCount", inProgress);
        model.addAttribute("pendingCount", pending);

        model.addAttribute("unassignedIssues", unassigned);

        return "dashboard/admin-dashboard";
    }

   
    @GetMapping("/logout")
    public String adminLogout(HttpSession session) {
        session.invalidate();
        return "redirect:/signin"; // back to login page
    }

    /* ----------------- Users ----------------- */

    @PostMapping("/users/{id}/delete")
    public String deleteUser(@PathVariable("id") Long id, RedirectAttributes red, HttpSession session) {
        if (!requireAdmin(session)) return "redirect:/signin";

        userRepository.deleteById(id);
        red.addFlashAttribute("success", "User deleted");
        return "redirect:/admin?section=users";
    }

    /* ----------------- Categories ----------------- */

    @PostMapping("/categories")
    public String createCategory(@RequestParam String name,
                                 @RequestParam(required = false, defaultValue = "") String description,
                                 RedirectAttributes red,
                                 HttpSession session) {
        if (!requireAdmin(session)) return "redirect:/signin";

        IssueCategory c = new IssueCategory();
        c.setName(name);
        c.setDescription(description);
        categoryRepository.save(c);
        red.addFlashAttribute("success", "Category created");
        return "redirect:/admin?section=categories";
    }

    @PostMapping("/categories/{id}/delete")
    public String deleteCategory(@PathVariable Long id, RedirectAttributes red, HttpSession session) {
        if (!requireAdmin(session)) return "redirect:/signin";

        categoryRepository.deleteById(id);
        red.addFlashAttribute("success", "Category deleted");
        return "redirect:/admin?section=categories";
    }

    @PostMapping("/categories/{id}/update")
    public String updateCategory(@PathVariable Long id,
                                 @RequestParam String name,
                                 @RequestParam(required = false, defaultValue = "") String description,
                                 RedirectAttributes red,
                                 HttpSession session) {
        if (!requireAdmin(session)) return "redirect:/signin";

        Optional<IssueCategory> opt = categoryRepository.findById(id);
        if (opt.isPresent()) {
            IssueCategory c = opt.get();
            c.setName(name);
            c.setDescription(description);
            categoryRepository.save(c);
            red.addFlashAttribute("success", "Category updated");
        } else {
            red.addFlashAttribute("error", "Category not found");
        }
        return "redirect:/admin?section=categories";
    }

    /* ----------------- Department Heads ----------------- */

    @PostMapping("/heads")
    public String createHead(@RequestParam String username,
                             @RequestParam String email,
                             @RequestParam String password,
                             @RequestParam(required = false) Long categoryId,
                             RedirectAttributes red,
                             HttpSession session) {
        if (!requireAdmin(session)) return "redirect:/signin";

        User u = new User();
        u.setUsername(username);
        u.setEmail(email);
        u.setPassword(passwordEncoder.encode(password)); // TODO: hash
//        user.setPassword(passwordEncoder.encode(password));
        u.setRole(Role.HEAD);
        u.setEnabled(true);
        u.setApproved(true);

        // 🔹 Save the user first
        userRepository.save(u);

        // 🔹 Now safely assign to category
        if (categoryId != null) {
            categoryRepository.findById(categoryId).ifPresent(cat -> {
                u.setDepartment(cat);
                cat.setDepartmentHead(u);
                categoryRepository.save(cat);
                userRepository.save(u); // re-save user with department
            });
        }

        red.addFlashAttribute("success", "Department head added");
        return "redirect:/admin?section=heads";
    }


    @PostMapping("/heads/{id}/delete")
    public String deleteHead(@PathVariable Long id, RedirectAttributes red, HttpSession session) {
        if (!requireAdmin(session)) return "redirect:/signin";

        // remove association from categories before deleting the user
        categoryRepository.findAll().forEach(c -> {
            if (c.getDepartmentHead() != null && Objects.equals(c.getDepartmentHead().getId(), id)) {
                c.setDepartmentHead(null);
                categoryRepository.save(c);
            }
        });

        userRepository.deleteById(id);
        red.addFlashAttribute("success", "Head deleted");
        return "redirect:/admin?section=heads";
    }

    @PostMapping("/heads/{id}/update")
    public String updateHead(@PathVariable Long id,
                             @RequestParam String username,
                             @RequestParam String email,
                             @RequestParam(required = false) String password,
                             RedirectAttributes red,
                             HttpSession session) {
        if (!requireAdmin(session)) return "redirect:/signin";

        Optional<User> opt = userRepository.findById(id);
        if (opt.isPresent()) {
            User u = opt.get();
            u.setUsername(username);
            u.setEmail(email);
            if (password != null && !password.isBlank()) {
                u.setPassword(passwordEncoder.encode(password));
            }
            userRepository.save(u);
            red.addFlashAttribute("success", "Head updated");
        } else {
            red.addFlashAttribute("error", "Head not found");
        }
        return "redirect:/admin?section=heads";
    }

    /* ----------------- Staff ----------------- */

    // Admin adds staff -> auto approved
    @PostMapping("/staff")
    public String addStaffAsAdmin(
            @RequestParam String username,
            @RequestParam String email,
            @RequestParam String password,
            @RequestParam(required = false) Long categoryId,
            RedirectAttributes red,
            HttpSession session) {

        if (!requireAdmin(session)) {
            return "redirect:/signin";
        }

        if (userRepository.existsByEmail(email)) {
            red.addFlashAttribute("error", "Email already registered");
            return "redirect:/admin?section=staff";
        }

        if (password.isBlank()) {
            red.addFlashAttribute("error", "Password is required");
            return "redirect:/admin?section=staff";
        }

        User u = new User();

        u.setUsername(username);
        u.setEmail(email);
        u.setPassword(passwordEncoder.encode(password));
        u.setRole(Role.STAFF);
        u.setEnabled(true);
        u.setApproved(true);

        if (categoryId != null) {
            categoryRepository.findById(categoryId)
                    .ifPresent(u::setDepartment);
        }

        userRepository.save(u);

        red.addFlashAttribute("success", "Staff added and approved");

        return "redirect:/admin?section=staff";
    }


    // Approve pending staff (created by heads)
    @PostMapping("/staff/{id}/approve")
    public String approveStaff(@PathVariable Long id, RedirectAttributes red, HttpSession session) {
        if (!requireAdmin(session)) return "redirect:/signin";

        Optional<User> opt = userRepository.findById(id);
        if (opt.isPresent()) {
            User u = opt.get();
            u.setApproved(true);
            userRepository.save(u);
            red.addFlashAttribute("success", "Staff approved");
        } else {
            red.addFlashAttribute("error", "Staff not found");
        }
        return "redirect:/admin?section=staff";
    }

    @PostMapping("/staff/{id}/delete")
    public String deleteStaff(
            @PathVariable Long id,
            RedirectAttributes red,
            HttpSession session) {

        if (!requireAdmin(session)) {
            return "redirect:/signin";
        }

        Optional<User> opt = userRepository.findById(id);

        if (opt.isEmpty() || opt.get().getRole() != Role.STAFF) {

            red.addFlashAttribute("error", "Staff not found");

            return "redirect:/admin?section=staff";
        }

        User staff = opt.get();

        staff.setEnabled(false);

        userRepository.save(staff);

        red.addFlashAttribute(
                "success", "Staff deactivated successfully");

        return "redirect:/admin?section=staff";
    }
}
