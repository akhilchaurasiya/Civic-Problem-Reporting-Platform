package com.techm.cprp.controller;
	
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
	import org.springframework.web.bind.annotation.PostMapping;
	import org.springframework.web.bind.annotation.RequestParam;
	
	import com.techm.cprp.entity.Role;
	import com.techm.cprp.entity.User;
	import com.techm.cprp.service.UserService;
	
	import jakarta.servlet.http.HttpSession;
	
	@Controller
	public class AuthController {
	
		@Autowired
	    private UserService userService;
		
		@Autowired
		private PasswordEncoder passwordEncoder; // inject
		
		@GetMapping("/signin")
		public String showSignInPage()
		{
			return "signin";
		}
		
		@GetMapping("/signup")
		public String showSignUpPage()
		{
			return "signup";
		}
	
		
		@PostMapping("/signup")
	    public String signup(@RequestParam("userName") String userName, @RequestParam("email") String email,
	                         @RequestParam("phone") String phone,@RequestParam("password") String password,
	                         @RequestParam("confirmPassword") String confirmPassword,
	                         Model model) {
	
	        if (!password.equals(confirmPassword)) {
	            model.addAttribute("error", "Passwords do not match");
	            return "signup";
	        }
	
	        if (userService.emailExists(email)) {
	            model.addAttribute("error", "Email already registered");
	            return "signup";
	        }
	
	        User user = new User();
	        user.setUsername(userName);
	        user.setEmail(email);
	        user.setPassword(passwordEncoder.encode(password)); // Hash later
	        user.setRole(Role.CITIZEN);
	        user.setEnabled(true);
	        user.setApproved(true);
	
	        userService.registerUser(user);
	        return "redirect:/signin";
			}
	
//	    @PostMapping("/signin")
//	    public String signin(@RequestParam String email,@RequestParam String password,@RequestParam String role,
//		                         HttpSession session, Model model) {
//	
//		     User user = userService.authenticate(email, password);
//		     
//		     if (user == null) {
//		          model.addAttribute("error", "Invalid credentials");
//		            return "signin";
//		       }
//		     
//		  // Enforce tab-role rules
//		        if ("CITIZEN".equalsIgnoreCase(role)) {
//		            if (user.getRole() != Role.CITIZEN) {
//		                model.addAttribute("error", "Use the Administrator tab to login as Admin / Head / Staff.");
//		                return "signin";
//		            }
//		            // store in session and redirect to citizen dashboard
//		            session.setAttribute("loggedInUser", user);
//		            return "redirect:/userDashboard";
//		        }
//
//		        if ("ADMIN".equalsIgnoreCase(role)) {
//		            if (user.getRole() == Role.CITIZEN) {
//		                model.addAttribute("error", "Administrator tab is for Admin, Department Head and Staff only.");
//		                return "signin";
//		            }
//
//		            // store in session and redirect by actual role
//		            session.setAttribute("loggedInUser", user);
//
//		            if (user.getRole() == Role.ADMIN) {
//		                return "redirect:/admin/dashboard";
//		            } else if (user.getRole() == Role.HEAD) {
//		                return "redirect:/head/dashboard";
//		            } else if (user.getRole() == Role.STAFF) {
//		                return "redirect:/staff/dashboard";
//		            } else {
//		                // fallback
//		                return "redirect:/home";
//		            }
//		        }
//
//		        model.addAttribute("error", "Invalid sign-in method.");
//		        return "signin";
//
//		    }
//	    
	    @GetMapping("/logout")
	    public String logout(HttpSession session) {
	        session.invalidate();
	        return "redirect:/signin";
	    }
	    
	  

	    
	    
	}
