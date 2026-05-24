package com.example.Web_Based.Advertising.Agency.controller;

import com.example.Web_Based.Advertising.Agency.model.Role;
import com.example.Web_Based.Advertising.Agency.model.User;
import com.example.Web_Based.Advertising.Agency.service.UserService;
import java.util.List;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
@RequestMapping("/admin")
public class AdminController {

    private final UserService userService;

    public AdminController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/users")
    public String listUsers(@RequestParam(value = "role", required = false) Role role, Model model) {
        List<User> users = userService.listUsers(role);
        model.addAttribute("users", users);
        model.addAttribute("roles", Role.values());
        model.addAttribute("selectedRole", role);
        return "admin/users";
    }

    @PostMapping("/users/{id}/role")
    public String changeRole(@PathVariable Long id, @RequestParam Role role) {
        userService.updateRole(id, role);
        return "redirect:/admin/users";
    }

    @PostMapping("/users/{id}/enabled")
    public String toggleEnabled(@PathVariable Long id, @RequestParam boolean enabled) {
        userService.toggleEnabled(id, enabled);
        return "redirect:/admin/users";
    }
}


