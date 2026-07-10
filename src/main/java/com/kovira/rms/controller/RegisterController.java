package com.kovira.rms.controller;

import com.kovira.rms.model.AppUser;
import com.kovira.rms.service.UserService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class RegisterController {

    private final UserService userService;

    public RegisterController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/register")
    public String registerForm(Model model) {

        model.addAttribute("user", new AppUser());

        return "register";
    }

    @PostMapping("/register")
    public String registerUser(
            @ModelAttribute AppUser user) {

        userService.registerBuyer(user);

        return "redirect:/login?registered";
    }
}