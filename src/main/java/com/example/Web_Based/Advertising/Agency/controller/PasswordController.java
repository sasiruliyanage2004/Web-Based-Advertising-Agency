package com.example.Web_Based.Advertising.Agency.controller;

import com.example.Web_Based.Advertising.Agency.dto.ChangePasswordRequest;
import com.example.Web_Based.Advertising.Agency.model.User;
import com.example.Web_Based.Advertising.Agency.service.UserService;
import jakarta.validation.Valid;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

@Controller
public class PasswordController {

    private final UserService userService;

    public PasswordController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/password/change")
    public String changePasswordForm(Model model) {
        model.addAttribute("form", new ChangePasswordRequest());
        return "auth/change-password";
    }

    @PostMapping("/password/change")
    public String changePassword(@Valid @ModelAttribute("form") ChangePasswordRequest form,
                                 BindingResult bindingResult,
                                 @AuthenticationPrincipal UserDetails principal,
                                 Model model) {
        if (!form.getNewPassword().equals(form.getConfirmNewPassword())) {
            bindingResult.rejectValue("confirmNewPassword", "password.mismatch", "Passwords do not match");
        }
        if (bindingResult.hasErrors()) {
            return "auth/change-password";
        }
        User user = userService.findByUsername(principal.getUsername()).orElseThrow();
        try {
            userService.changePassword(user.getId(), form.getCurrentPassword(), form.getNewPassword());
        } catch (BadCredentialsException ex) {
            bindingResult.rejectValue("currentPassword", "password.invalid", "Current password is incorrect");
            return "auth/change-password";
        }
        return "redirect:/profile?passwordChanged";
    }
}


