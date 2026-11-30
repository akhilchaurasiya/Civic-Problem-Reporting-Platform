package com.techm.cprp.controller;


import java.time.LocalDateTime;
import java.util.UUID;
import java.util.HexFormat;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import com.techm.cprp.entity.User;
import com.techm.cprp.service.UserService;
import com.techm.cprp.service.impl.MailService;

@Controller
public class PasswordController {

    private final PasswordEncoder passwordEncoder;
    private final UserService userService;
    private final MailService mailService;

    @Value("${app.base-url}")
    private String baseUrl;

    @Value("${app.password-reset.expiry-minutes}")
    private long expiryMinutes;

    public PasswordController(
            PasswordEncoder passwordEncoder,
            UserService userService,
            MailService mailService) {

        this.passwordEncoder = passwordEncoder;
        this.userService = userService;
        this.mailService = mailService;
    }


    // Display forgot password page

    @GetMapping("/forgot-password")
    public String showForgotPasswordForm() {

        return "profile/forgot-password";
    }


    // Generate token and send reset email

    @PostMapping("/forgot-password")
    public String processForgotPassword(
            @RequestParam String email,
            Model model) {

        User user = userService.findByEmail(email.trim());

        String message =
                "If an account exists with this email, "
                + "a password reset link will be sent.";

        if (user == null) {

            model.addAttribute("message", message);

            return "profile/forgot-password";
        }

        // Generate unique reset token
        String token = UUID.randomUUID().toString();

        // Store hashed token in database
        user.setResetToken(hashToken(token));

        // Set token expiry time
        user.setResetTokenExpiry(
                LocalDateTime.now().plusMinutes(expiryMinutes)
        );

        userService.save(user);

        // Generate environment-specific reset link
        String resetLink = baseUrl.replaceAll("/+$", "")
                + "/reset-password?token=" + token;

        String subject = "CivicReport - Password Reset";

        String body =
                "Hello,\n\n"
                + "We received a request to reset your "
                + "CivicReport account password.\n\n"
                + "Click the link below to reset your password:\n\n"
                + resetLink
                + "\n\nThis link will expire in "
                + expiryMinutes + " minutes.\n\n"
                + "If you did not request a password reset, "
                + "please ignore this email.\n\n"
                + "Regards,\n"
                + "CivicReport Team";

        try {

            System.out.println("Attempting to send email...");

            mailService.sendEmail(email, subject, body);

            System.out.println("Email sent successfully!");

        } catch (MailException e) {

            System.err.println("Email sending failed!");
            e.printStackTrace();

            user.setResetToken(null);
            user.setResetTokenExpiry(null);

            userService.save(user);
        }
        model.addAttribute("message", message);

        return "profile/forgot-password";
    }


    // Display reset password page

    @GetMapping("/reset-password")
    public String showResetPasswordForm(
            @RequestParam String token,
            Model model) {

        User user = userService.findByResetToken(
                hashToken(token)
        );

        if (!isValidToken(user)) {

            model.addAttribute("error",
                    "Invalid or expired password reset link.");

            return "profile/reset-password";
        }

        model.addAttribute("token", token);

        return "profile/reset-password";
    }


    // Update user's password

    @PostMapping("/reset-password")
    public String processResetPassword(
            @RequestParam String token,
            @RequestParam String password,
            @RequestParam String confirmPassword,
            Model model,
            RedirectAttributes redirectAttributes) {

        User user = userService.findByResetToken(
                hashToken(token)
        );

        // Validate token
        if (!isValidToken(user)) {

            model.addAttribute("error",
                    "Invalid or expired password reset link.");

            return "profile/reset-password";
        }

        model.addAttribute("token", token);

        // Validate password length
        if (password.length() < 8) {

            model.addAttribute("error",
                    "Password must contain at least 8 characters.");

            return "profile/reset-password";
        }

        // BCrypt password size limit
        if (password.getBytes(StandardCharsets.UTF_8).length > 72) {

            model.addAttribute("error",
                    "Password is too long.");

            return "profile/reset-password";
        }

        // Validate confirm password
        if (!password.equals(confirmPassword)) {

            model.addAttribute("error",
                    "Passwords do not match.");

            return "profile/reset-password";
        }

        // Encrypt new password
        user.setPassword(
                passwordEncoder.encode(password)
        );

        // Invalidate token after successful reset
        user.setResetToken(null);
        user.setResetTokenExpiry(null);

        userService.save(user);

        redirectAttributes.addFlashAttribute(
                "message",
                "Password successfully reset. Please sign in."
        );

        return "redirect:/signin";
    }


    // Validate reset token expiry

    private boolean isValidToken(User user) {

        return user != null
                && user.getResetTokenExpiry() != null
                && user.getResetTokenExpiry()
                       .isAfter(LocalDateTime.now());
    }


    // Hash reset token using SHA-256

    private String hashToken(String token) {

        try {

            MessageDigest digest =
                    MessageDigest.getInstance("SHA-256");

            byte[] hash = digest.digest(
                    token.getBytes(StandardCharsets.UTF_8)
            );

            return HexFormat.of().formatHex(hash);

        } catch (NoSuchAlgorithmException e) {

            throw new IllegalStateException(
                    "Unable to hash reset token", e
            );
        }
    }
}
