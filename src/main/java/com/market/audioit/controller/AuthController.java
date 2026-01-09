package com.market.audioit.controller;

import com.market.audioit.dao.entities.Role;
import com.market.audioit.dao.entities.User;
import com.market.audioit.service.UserService;
import jakarta.servlet.http.HttpSession;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.util.Optional;

@Controller
public class AuthController {

    @Autowired
    private UserService userService;

    /**
     * Show login page
     */
    @GetMapping("/login")
    public String showLoginPage(Model model,
            @RequestParam(value = "error", required = false) String error,
            @RequestParam(value = "logout", required = false) String logout,
            @RequestParam(value = "registered", required = false) String registered) {
        if (error != null) {
            model.addAttribute("error", "Invalid username or password");
        }
        if (logout != null) {
            model.addAttribute("success", "You have been logged out successfully");
        }
        if (registered != null) {
            model.addAttribute("success", "Account created successfully! Please log in.");
        }
        model.addAttribute("pageTitle", "Login");
        return "auth/login";
    }

    /**
     * Process login
     */
    @PostMapping("/login")
    public String processLogin(@RequestParam String username,
            @RequestParam String password,
            HttpSession session,
            RedirectAttributes redirectAttributes) {
        Optional<User> userOptional = userService.findByUsername(username);

        if (userOptional.isEmpty()) {
            redirectAttributes.addFlashAttribute("error", "Invalid username or password");
            return "redirect:/login?error";
        }

        User user = userOptional.get();

        if (!userService.validatePassword(password, user.getPassword())) {
            redirectAttributes.addFlashAttribute("error", "Invalid username or password");
            return "redirect:/login?error";
        }

        // Store user in session
        session.setAttribute("userId", user.getId());
        session.setAttribute("username", user.getUsername());
        session.setAttribute("isAdmin", user.getRole() == Role.ADMIN);

        redirectAttributes.addFlashAttribute("success", "Welcome back, " + user.getUsername() + "!");
        return "redirect:/";
    }

    /**
     * Show registration page
     */
    @GetMapping("/register")
    public String showRegisterPage(Model model) {
        model.addAttribute("pageTitle", "Create Account");
        model.addAttribute("roles", Role.values());
        return "auth/register";
    }

    /**
     * Process registration
     */
    @PostMapping("/register")
    public String processRegistration(@RequestParam String username,
            @RequestParam String password,
            @RequestParam String confirmPassword,
            @RequestParam(defaultValue = "CLIENT") String role,
            RedirectAttributes redirectAttributes) {
        // Validate password match
        if (!password.equals(confirmPassword)) {
            redirectAttributes.addFlashAttribute("error", "Passwords do not match");
            return "redirect:/register";
        }

        // Validate password length
        if (password.length() < 4) {
            redirectAttributes.addFlashAttribute("error", "Password must be at least 4 characters");
            return "redirect:/register";
        }

        // Validate username length
        if (username.length() < 3) {
            redirectAttributes.addFlashAttribute("error", "Username must be at least 3 characters");
            return "redirect:/register";
        }

        // Check if username exists
        if (userService.usernameExists(username)) {
            redirectAttributes.addFlashAttribute("error", "Username already taken");
            return "redirect:/register";
        }

        try {
            Role userRole = Role.valueOf(role.toUpperCase());
            userService.registerUser(username, password, userRole);
            redirectAttributes.addFlashAttribute("success", "Account created successfully!");
            return "redirect:/login?registered";
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", "Registration failed: " + e.getMessage());
            return "redirect:/register";
        }
    }

    /**
     * Show profile settings page
     */
    @GetMapping("/profile")
    public String showProfilePage(HttpSession session, Model model, RedirectAttributes redirectAttributes) {
        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) {
            redirectAttributes.addFlashAttribute("error", "Please login to access your profile");
            return "redirect:/login";
        }

        Optional<User> userOptional = userService.findById(userId);
        if (userOptional.isEmpty()) {
            session.invalidate();
            return "redirect:/login";
        }

        model.addAttribute("user", userOptional.get());
        model.addAttribute("pageTitle", "Profile Settings");
        return "auth/profile";
    }

    /**
     * Update username
     */
    @PostMapping("/profile/update-username")
    public String updateUsername(
            @RequestParam String newUsername,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) {
            return "redirect:/login";
        }

        if (newUsername.length() < 3) {
            redirectAttributes.addFlashAttribute("error", "Username must be at least 3 characters");
            return "redirect:/profile";
        }

        try {
            User updatedUser = userService.updateUsername(userId, newUsername);
            session.setAttribute("username", updatedUser.getUsername());
            redirectAttributes.addFlashAttribute("success", "Username updated successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }

        return "redirect:/profile";
    }

    /**
     * Update password
     */
    @PostMapping("/profile/update-password")
    public String updatePassword(
            @RequestParam String currentPassword,
            @RequestParam String newPassword,
            @RequestParam String confirmPassword,
            HttpSession session,
            RedirectAttributes redirectAttributes) {

        Long userId = (Long) session.getAttribute("userId");
        if (userId == null) {
            return "redirect:/login";
        }

        if (!newPassword.equals(confirmPassword)) {
            redirectAttributes.addFlashAttribute("error", "New passwords do not match");
            return "redirect:/profile";
        }

        if (newPassword.length() < 4) {
            redirectAttributes.addFlashAttribute("error", "Password must be at least 4 characters");
            return "redirect:/profile";
        }

        try {
            userService.updatePassword(userId, currentPassword, newPassword);
            redirectAttributes.addFlashAttribute("success", "Password updated successfully!");
        } catch (Exception e) {
            redirectAttributes.addFlashAttribute("error", e.getMessage());
        }

        return "redirect:/profile";
    }

    /**
     * Logout
     */
    @GetMapping("/logout")
    public String logout(HttpSession session, RedirectAttributes redirectAttributes) {
        session.invalidate();
        redirectAttributes.addFlashAttribute("success", "You have been logged out successfully");
        return "redirect:/login?logout";
    }
}
