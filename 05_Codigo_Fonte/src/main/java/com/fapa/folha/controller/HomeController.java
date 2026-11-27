package com.fapa.folha.controller;

import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {
    @GetMapping("/login")
    public String login() { return "login"; }

    @GetMapping("/")
    public String home(Authentication auth) {
        boolean rh = auth.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_RH"));
        return rh ? "redirect:/rh/funcionarios" : "redirect:/meu";
    }
}
