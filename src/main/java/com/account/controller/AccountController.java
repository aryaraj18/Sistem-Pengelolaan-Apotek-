package main.java.com.account.controller;

import main.java.com.account.entity.User;
import main.java.com.account.service.UserService;

import java.util.Map;
import java.util.Objects;

public class AccountController {

    private final UserService userService;

    public AccountController(UserService userService) {
        this.userService = Objects.requireNonNull(userService, "UserService tidak boleh null");
    }

    public String loginPage() {
        return "login";
    }

    public String registerForm(Map<String, Object> model) {
        model.put("user", new User());
        return "register";
    }

    public String register(User user, Map<String, Object> model) {
        try {
            userService.registerMember(user);
            return "redirect:/login?registered";
        } catch (IllegalArgumentException e) {
            model.put("error", e.getMessage());
            return "register";
        }
    }

    // Khusus admin (pembatasan akses dicek oleh SecurityConfig.canAccess)
    public String staffList(Map<String, Object> model) {
        model.put("users", userService.findAll());
        return "staff-list";
    }

    public String staffForm(Map<String, Object> model) {
        model.put("user", new User());
        return "staff-form";
    }

    public String createStaff(User user, Map<String, Object> model) {
        try {
            userService.createStaff(user);
            return "redirect:/admin/staff";
        } catch (IllegalArgumentException e) {
            model.put("error", e.getMessage());
            return "staff-form";
        }
    }

    public String toggleActive(Long id) {
        User user = userService.findById(id);
        if (user.isActive()) {
            userService.deactivate(id);
        } else {
            userService.activate(id);
        }
        return "redirect:/admin/staff";
    }
}
