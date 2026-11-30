package com.techm.cprp.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;

import com.techm.cprp.entity.Issue;
import com.techm.cprp.entity.User;
import com.techm.cprp.service.IssueService;
import com.techm.cprp.service.UserService;

import jakarta.servlet.http.HttpSession;


@Controller
public class UserController {

	@Autowired
	private IssueService issueService;
	
	@GetMapping("/home")
	public String showHomePage()
	{
		return "index";
	}
	
	
	@GetMapping("/userDashboard")
	public String showUserDashboard(HttpSession session, Model model, @RequestParam(required = false) String city) {
	    User loggedInUser = (User) session.getAttribute("loggedInUser");

	    if (loggedInUser == null) {
	        return "redirect:/signin"; 
	    }

	    // Fetch issues based on search criteria
	    java.util.List<Issue> allIssues;
	    if (city != null && !city.trim().isEmpty()) {
	        allIssues = issueService.findByLocation(city);
	        model.addAttribute("searchCity", city);
	    } else {
	        allIssues = issueService.findAllIssues();
	    }
	    
	    // Fetch user's own reported issues for the "My Reported Issues" section
	    java.util.List<Issue> myIssues = issueService.findByReporterId(loggedInUser.getId());

	    model.addAttribute("loggedInUser", loggedInUser);
	    model.addAttribute("allIssues", allIssues);
	    model.addAttribute("myIssues", myIssues);
	    return "dashboard/user-dashboard"; 
	}
	


	
}
