package org.example.workshop.appuser;

import jakarta.validation.Valid;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

import java.nio.charset.StandardCharsets;
import java.util.Locale;

@Controller
public class AuthController {
    private final AppUserService appUsers;

    public AuthController(AppUserService appUsers) {
        this.appUsers = appUsers;
    }

    @GetMapping("/signup")
    public String showForm(Model model) {
        model.addAttribute("signupForm", new SignupForm("", "", "", ""));
        return "auth/signup";
    }

    @PostMapping("/signup")
    public String register(@Valid @ModelAttribute("signupForm") SignupForm form, BindingResult errors) {
        if (errors.hasErrors()) {
            return "auth/signup";
        }

        if (!form.password().equals(form.confirmPassword())) {
            errors.rejectValue("confirmPassword", "password.mismatch", "The passwords must match.");
        }

        if (form.password().getBytes(StandardCharsets.UTF_8).length > 72) {
            errors.rejectValue("password", "password.tooLong", "Use a shorter password.");
        }

        String email = form.email().strip().toLowerCase(Locale.ROOT);
        if (email.length() > 120) {
            errors.rejectValue("email", "email.tooLong", "Use a shorter email address.");
        }

        if (errors.hasErrors()) {
            return "auth/signup";
        }

        try {
            appUsers.register(form.fullName().strip(), email, form.password());
        } catch (DataIntegrityViolationException e) {
            if (!appUsers.emailExists(email)) {
                throw e;
            }

            errors.rejectValue("email", "email.duplicate", "That email is already registered.");
            return "auth/signup";
        }

        return "redirect:/login";
    }

    @GetMapping("/login")
    public String showLogin() {
        return "auth/login";
    }
}
