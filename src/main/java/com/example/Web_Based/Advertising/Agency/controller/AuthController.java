package com.example.Web_Based.Advertising.Agency.controller;

import com.example.Web_Based.Advertising.Agency.model.User;
import com.example.Web_Based.Advertising.Agency.service.UserService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class AuthController {

    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/login")
    public String loginPage() {
        return "auth/login";
    }

    @GetMapping("/register")
    public String registerForm(Model model) {
        model.addAttribute("user", new User());
        return "auth/register";
    }

    @GetMapping("/privacy-policy")
    public String privacyPolicy() {
        return "auth/privacy-policy";
    }

    @PostMapping("/register")
    public String register(@Valid @ModelAttribute("user") User user,
                           BindingResult bindingResult,
                           Model model) {
        // Custom validation for privacy policy
        if (!user.isPrivacyAccepted()) {
            bindingResult.rejectValue("privacyAccepted", "error.privacyAccepted", "You must accept the privacy policy");
        }

        if (bindingResult.hasErrors()) {
            return "auth/register";
        }

        try {
            String rawPassword = user.getPassword();
            userService.registerClient(user, rawPassword);
            return "redirect:/login?registered";
        } catch (Exception e) {
            model.addAttribute("error", "Registration failed. Please try again.");
            return "auth/register";
        }
    }
}


