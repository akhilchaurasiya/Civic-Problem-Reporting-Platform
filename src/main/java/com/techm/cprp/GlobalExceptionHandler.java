package com.techm.cprp;

import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.multipart.MaxUploadSizeExceededException;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.techm.cprp.entity.User;

import jakarta.servlet.http.HttpSession;

@ControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MaxUploadSizeExceededException.class)
    public String handleMaxSize(MaxUploadSizeExceededException ex, RedirectAttributes redirectAttrs) {
        redirectAttrs.addFlashAttribute("error", "Uploaded file exceeds the maximum allowed size.");
        System.out.println("ERROR: MaxUploadSizeExceededException: " + ex.getMessage());
        // redirect back to create page
        return "redirect:/issues?view=create";
    }
    
    @ModelAttribute
    public void addGlobalAttributes(HttpSession session, Model model) {
        User logged = (User) session.getAttribute("loggedInUser");
        if (logged != null) {
            model.addAttribute("loggedInUser", logged);

            // prefer profile first name if available (adjust if you want otherwise)
            String displayName = logged.getUsername();
            if (logged.getProfile() != null && logged.getProfile().getFirstName() != null
                    && !logged.getProfile().getFirstName().isBlank()) {
                displayName = logged.getProfile().getFirstName();
                if (logged.getProfile().getLastName() != null && !logged.getProfile().getLastName().isBlank()) {
                    displayName += " " + logged.getProfile().getLastName();
                }
            }
            model.addAttribute("displayName", displayName);
        } else {
            // keep model clean if no user in session (optional)
            model.addAttribute("displayName", "Guest");
        }
    }
}