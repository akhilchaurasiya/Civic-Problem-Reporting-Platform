package com.techm.cprp.controller;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import com.techm.cprp.entity.Issue;
import com.techm.cprp.entity.IssueStatus;
import com.techm.cprp.entity.Profile;
import com.techm.cprp.entity.User;
import com.techm.cprp.service.IssueService;
import com.techm.cprp.service.ProfileService;
import com.techm.cprp.service.UserService;

import jakarta.servlet.http.HttpSession;

@Controller
public class ProfileController {

    private final ProfileService profileService;
    private final UserService userService;
    private final IssueService issueService;

    public ProfileController(ProfileService profileService,
                             UserService userService,
                             IssueService issueService) {
        this.profileService = profileService;
        this.userService = userService;
        this.issueService = issueService;
    }

    @GetMapping("/userProfile")
    public String showUserProfile(Model model, HttpSession session) {
        User logged = (User) session.getAttribute("loggedInUser");
        if (logged == null) return "redirect:/signin";

        Optional<Profile> pOpt = profileService.findByUserId(logged.getId());
        Profile profile = pOpt.orElseGet(() -> {
            Profile np = new Profile();
            np.setUser(logged);
            np.setFirstName(logged.getUsername());
            return np;
        });

        // fetch issues for counts
        List<Issue> myIssues = issueService.findByReporterId(logged.getId());

        long total = (myIssues == null) ? 0L : myIssues.size();
        long resolved = (myIssues == null) ? 0L
                : myIssues.stream().filter(i -> i.getStatus() == IssueStatus.RESOLVED).count();
        long inProgress = (myIssues == null) ? 0L
                : myIssues.stream().filter(i -> i.getStatus() == IssueStatus.IN_PROGRESS).count();
        long pending = (myIssues == null) ? 0L
                : myIssues.stream().filter(i -> i.getStatus() == IssueStatus.REPORTED || i.getStatus() == IssueStatus.FORWARDED).count();

        model.addAttribute("user", logged);
        model.addAttribute("profile", profile);
        model.addAttribute("myIssues", myIssues);
        model.addAttribute("totalIssuesCount", total);
        model.addAttribute("resolvedCount", resolved);
        model.addAttribute("inProgressCount", inProgress);
        model.addAttribute("pendingCount", pending);

        return "profile/user-profile";
    }

    @PostMapping("/userProfile")
    public String saveUserProfile(@ModelAttribute Profile profileForm,
                                  @RequestParam(name = "imageFile", required = false) MultipartFile imageFile,
                                  Model model,
                                  HttpSession session) {

        User logged = (User) session.getAttribute("loggedInUser");
        if (logged == null) return "redirect:/signin";

        try {
            Profile saved = profileService.saveProfile(logged.getId(), profileForm, imageFile);

            // refresh session user if needed
            User refreshed = userService.findById(logged.getId());
            session.setAttribute("loggedInUser", refreshed);

            // fetch counts again so view shows accurate numbers after save
            var myIssues = issueService.findByReporterId(logged.getId());
            long total = (myIssues == null) ? 0L : myIssues.size();
            long resolved = (myIssues == null) ? 0L
                    : myIssues.stream().filter(i -> i.getStatus() == IssueStatus.RESOLVED).count();
            long inProgress = (myIssues == null) ? 0L
                    : myIssues.stream().filter(i -> i.getStatus() == IssueStatus.IN_PROGRESS).count();
            long pending = (myIssues == null) ? 0L
                    : myIssues.stream().filter(i -> i.getStatus() == IssueStatus.REPORTED || i.getStatus() == IssueStatus.FORWARDED).count();

            model.addAttribute("profile", saved);
            model.addAttribute("user", refreshed);
            model.addAttribute("success", "Profile updated successfully");

            model.addAttribute("myIssues", myIssues);
            model.addAttribute("totalIssuesCount", total);
            model.addAttribute("resolvedCount", resolved);
            model.addAttribute("inProgressCount", inProgress);
            model.addAttribute("pendingCount", pending);

        } catch (IllegalArgumentException | IOException ex) {
            model.addAttribute("profile", profileForm); // show what user entered
            model.addAttribute("user", logged);
            model.addAttribute("error", ex.getMessage());

            // still provide counts (best effort)
            var myIssues = issueService.findByReporterId(logged.getId());
            model.addAttribute("myIssues", myIssues);
            model.addAttribute("totalIssuesCount", myIssues == null ? 0 : myIssues.size());
            model.addAttribute("resolvedCount", myIssues == null ? 0
                    : myIssues.stream().filter(i -> i.getStatus() == IssueStatus.RESOLVED).count());
            model.addAttribute("inProgressCount", myIssues == null ? 0
                    : myIssues.stream().filter(i -> i.getStatus() == IssueStatus.IN_PROGRESS).count());
            model.addAttribute("pendingCount", myIssues == null ? 0
                    : myIssues.stream().filter(i -> i.getStatus() == IssueStatus.REPORTED || i.getStatus() == IssueStatus.FORWARDED).count());
        }

        return "profile/user-profile";
    }
}
