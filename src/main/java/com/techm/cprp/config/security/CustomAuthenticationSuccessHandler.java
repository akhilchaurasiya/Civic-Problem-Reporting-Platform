package com.techm.cprp.config.security;

import java.io.IOException;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.AuthenticationSuccessHandler;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;
import org.springframework.stereotype.Component;

import com.techm.cprp.entity.Role;
import com.techm.cprp.entity.User;
import com.techm.cprp.repository.UserRepository;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

@Component
public class CustomAuthenticationSuccessHandler 
        implements AuthenticationSuccessHandler {

    @Autowired
    private UserRepository userRepository;

    @Override
    public void onAuthenticationSuccess(
            HttpServletRequest request,
            HttpServletResponse response,
            Authentication authentication)
            throws IOException, ServletException {

        // Get authenticated user's email
        String email = authentication.getName();

        // Get selected login tab
        String selectedRole = request.getParameter("role");

        // Get user from database
        User user = userRepository.findByEmail(email)
                                  .orElse(null);

        // Validate user
        if (user == null) {

            rejectLogin(request, response, authentication,
                        "invalidUser");

            return;
        }

        // Get actual role from database
        Role actualRole = user.getRole();

        // Citizen tab validation
        if ("CITIZEN".equals(selectedRole)) {

            if (actualRole != Role.CITIZEN) {

                rejectLogin(request, response, authentication,
                            "useAdminTab");

                return;
            }

        }

        // Administrator tab validation
        else if ("ADMIN".equals(selectedRole)) {

            if (actualRole != Role.ADMIN &&
                actualRole != Role.HEAD &&
                actualRole != Role.STAFF) {

                rejectLogin(request, response, authentication,
                            "useCitizenTab");

                return;
            }

        }

        // Invalid or missing role parameter
        else {

            rejectLogin(request, response, authentication,
                        "invalidRole");

            return;
        }

        // Create session only after successful role validation
        HttpSession session = request.getSession(true);

        session.setAttribute("loggedInUser", user);

        // Redirect based on actual user role
        String redirectUrl;

        switch (actualRole) {

            case ADMIN:
                redirectUrl = "/admin/dashboard";
                break;

            case HEAD:
                redirectUrl = "/head/dashboard";
                break;

            case STAFF:
                redirectUrl = "/staff/dashboard";
                break;

            case CITIZEN:
                redirectUrl = "/userDashboard";
                break;

            default:
                rejectLogin(request, response, authentication,
                            "invalidRole");
                return;
        }

        response.sendRedirect(
                request.getContextPath() + redirectUrl
        );
    }

    // Clear authentication and reject incorrect login
    private void rejectLogin(
            HttpServletRequest request,
            HttpServletResponse response,
            Authentication authentication,
            String error) throws IOException {

        SecurityContextLogoutHandler logoutHandler =
                new SecurityContextLogoutHandler();

        logoutHandler.logout(
                request, response, authentication
        );

        response.sendRedirect(
                request.getContextPath()
                + "/signin?error=" + error
        );
    }
}