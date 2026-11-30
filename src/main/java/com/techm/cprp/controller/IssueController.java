package com.techm.cprp.controller;

import java.io.IOException;
import java.util.List;
import java.util.Optional;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;

import com.techm.cprp.entity.Issue;
import com.techm.cprp.entity.IssueCategory;
import com.techm.cprp.entity.IssueStatus;
import com.techm.cprp.entity.Profile;
import com.techm.cprp.entity.User;
import com.techm.cprp.repository.IssueCategoryRepository;
import com.techm.cprp.service.IssueService;
import com.techm.cprp.service.PaymentService;
import com.techm.cprp.service.ProfileService;

import jakarta.servlet.http.HttpSession;

@Controller
public class IssueController {

	private final IssueService issueService;
	private final IssueCategoryRepository categoryRepository;
	private final ProfileService profileService;
	private final PaymentService paymentService;

	public IssueController(IssueService issueService, IssueCategoryRepository categoryRepository,
			ProfileService profileService, PaymentService paymentService) { // injected
		this.issueService = issueService;
		this.categoryRepository = categoryRepository;
		this.profileService = profileService;
		this.paymentService = paymentService;
	}

	/**
	 * Main issues page. Accepts
	 * ?view=overview|create|mine|reports|payments|notifications Default view is
	 * "overview".
	 */
	@GetMapping({ "/issues", "/issues/" })
	public String issuesMenu(Model model, HttpSession session,
			@RequestParam(name = "view", required = false, defaultValue = "overview") String view) {

		// 1) require login
		User logged = (User) session.getAttribute("loggedInUser");
		if (logged == null) {
			return "redirect:/signin";
		}

		// 2) common model attributes
		model.addAttribute("loggedInUser", logged);

		// categories for create dropdown
		List<IssueCategory> categories = categoryRepository.findAll();
		model.addAttribute("categories", categories);

		// empty Issue used for form-binding
		model.addAttribute("issueForm", new Issue());

		// fetch the user's issues
		List<Issue> myIssues = issueService.findByReporterId(logged.getId()); // ensure this method exists
		model.addAttribute("myIssues", myIssues);

		// 3) load profile and compute displayName (safe)
		Optional<Profile> profileOpt = profileService.findByUserId(logged.getId());
		Profile profile = profileOpt.orElse(null);
		model.addAttribute("profile", profile);

		String displayName;
		if (profile != null && profile.getFirstName() != null && !profile.getFirstName().isBlank()) {
			String last = profile.getLastName() == null ? "" : " " + profile.getLastName();
			displayName = profile.getFirstName() + last;
		} else {
			displayName = (logged.getUsername() != null) ? logged.getUsername()
					: (logged.getEmail() != null ? logged.getEmail() : "User");
		}
		model.addAttribute("displayName", displayName);

		// 4) compute counts in the controller (avoid SpEL streams/lambdas in Thymeleaf)
		int totalIssues = (myIssues == null) ? 0 : myIssues.size();
		int resolvedCount = 0;
		int inProgressCount = 0;
		int pendingCount = 0;

		if (myIssues != null) {
			for (Issue iss : myIssues) {
				if (iss == null || iss.getStatus() == null)
					continue;
				switch (iss.getStatus()) {
				case RESOLVED:
					resolvedCount++;
					break;
				case IN_PROGRESS:
					inProgressCount++;
					break;
				case REPORTED:
				case FORWARDED:
				case ASSIGNED:
					// treat these as pending (customize if you want different grouping)
					pendingCount++;
					break;
				default:
					// optionally treat unknown as pending
					break;
				}
			}
		}

		model.addAttribute("loggedInUser", logged);
		model.addAttribute("totalIssues", totalIssues);
		model.addAttribute("resolvedCount", resolvedCount);
		model.addAttribute("inProgressCount", inProgressCount);
		model.addAttribute("pendingCount", pendingCount);

		// 5) active view normalization
		String v = (view == null) ? "overview" : view.toLowerCase();
		switch (v) {
		case "overview":
		case "create":
		case "mine":
		case "reports":
		case "payments":
		case "notifications":
			model.addAttribute("activeView", v);
			break;
		default:
			model.addAttribute("activeView", "overview");
		}
		
		// <-- NEW: when user visits the payments view, provide the user's payments to the model
        if ("payments".equalsIgnoreCase(v)) {
            model.addAttribute("payments", paymentService.findByUser(logged));
        }

		// 6) return template path (adjust if your template path differs)
		return "pages/user-issuePage"; // or "issues/issues-main" — set to your actual template path
	}

	/**
	 * Handle issue creation (multipart for optional media)
	 */
	@PostMapping("/issues/create")
	public String submitCreateIssue(Issue issueForm,
			@RequestParam(name = "mediaFile", required = false) MultipartFile mediaFile, Model model,
			HttpSession session) {
		User logged = (User) session.getAttribute("loggedInUser");
		if (logged == null) {
			System.out.println("DEBUG: No logged-in user. Redirecting to signin.");
			return "redirect:/signin";
		}

		// maximum allowed by controller (in bytes) — keep lower or equal to property
		// above
		final long MAX_BYTES = 5 * 1024 * 1024L; // 5 MB

		// validate file size early
		if (mediaFile != null && !mediaFile.isEmpty()) {
			System.out.println("DEBUG: Uploaded file name=" + mediaFile.getOriginalFilename() + " size="
					+ mediaFile.getSize() + " bytes");
			if (mediaFile.getSize() > MAX_BYTES) {
				System.out.println(
						"ERROR: Uploaded file too large (" + mediaFile.getSize() + " bytes). Limit is " + MAX_BYTES);
				model.addAttribute("error", "Uploaded file is too large. Max allowed is 5 MB.");
				model.addAttribute("categories", categoryRepository.findAll());
				model.addAttribute("issueForm", issueForm);
				model.addAttribute("loggedInUser", logged);
				model.addAttribute("activeView", "create");
				return "pages/user-issuePage";
			}
		}

		// attach reporter and default fields
		issueForm.setReportedBy(logged);
		issueForm.setStatus(IssueStatus.REPORTED);
		issueForm.setReportedAt(java.time.LocalDateTime.now());

		// load category if provided
		if (issueForm.getForwardedTo() != null && issueForm.getForwardedTo().getId() != null) {
			Optional<IssueCategory> catOpt = categoryRepository.findById(issueForm.getForwardedTo().getId());
			catOpt.ifPresent(issueForm::setForwardedTo);
		}

		try {
			System.out.println("DEBUG: Attempting to save issue -> Title: " + issueForm.getTitle() + ", User: "
					+ logged.getUsername());

			issueService.createIssue(issueForm, mediaFile); // ensure service actually saves

			System.out.println("SUCCESS: Issue saved successfully! Title: " + issueForm.getTitle());
			model.addAttribute("success", "Issue submitted successfully.");

			return "redirect:/issues?view=mine";

		} catch (IOException e) {
			System.out.println("ERROR: Failed to save issue due to IO: " + e.getMessage());
			model.addAttribute("error", "Failed to save uploaded file: " + e.getMessage());
		} catch (Exception e) {
			System.out.println("ERROR: Unexpected error while saving issue: " + e.getMessage());
			e.printStackTrace();
			model.addAttribute("error", "Failed to create issue: " + e.getMessage());
		}

		// on error re-populate page
		model.addAttribute("categories", categoryRepository.findAll());
		model.addAttribute("issueForm", issueForm);
		model.addAttribute("loggedInUser", logged);
		model.addAttribute("myIssues", issueService.findByReporterId(logged.getId()));
		model.addAttribute("activeView", "create");
		return "pages/user-issuePage";
	}

	/**
	 * (Optional) View details of a single issue — if you want a dedicated detail
	 * page. Uncomment and implement a template at issues/issue-detail.html if
	 * needed.
	 */
	@GetMapping("/issues/view/{id}")
	public String viewIssue(@PathVariable("id") Long id, Model model, HttpSession session) {
		User logged = (User) session.getAttribute("loggedInUser");
		if (logged == null) {
			return "redirect:/signin";
		}

		// If your service exposes a findById method you can use it; otherwise use
		// repository directly.
		// For now attempt to fetch via the issueService if available.
		// If you don't have a service method, add one: issueService.findById(id)
		try {
			// We'll try to fetch through the service via a method named findById (optional)
			// If you do not have it, remove this block and implement as needed.
			Issue issue = null;
			try {
				// reflection-like safe attempt (if your service has findById)
				issue = (Issue) issueService.getClass().getMethod("findById", Long.class).invoke(issueService, id);
			} catch (NoSuchMethodException ignored) {
				// service has no findById; skip — you can add this method to IssueService/impl
			}

			if (issue == null) {
				// fallback: show a simple "not found" message on the main page (or create a
				// dedicated not-found page)
				model.addAttribute("loggedInUser", logged);
				model.addAttribute("categories", categoryRepository.findAll());
				model.addAttribute("issueForm", new Issue());
				model.addAttribute("myIssues", issueService.findByReporterId(logged.getId()));
				model.addAttribute("activeView", "mine");
				model.addAttribute("error", "Issue not found or detail view not implemented yet.");
				return "pages/user-issuePage";
			}

			model.addAttribute("issue", issue);
			model.addAttribute("loggedInUser", logged);
			return "pages/user-issuePage"; // create this template if you want a detail page
		} catch (Exception ex) {
			// If anything fails, redirect back to issues list
			return "redirect:/issues?view=mine";
		}
	}
}
