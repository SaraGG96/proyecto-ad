package com.equipo.proyecto.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class HomeController {
    @GetMapping("/")
    public String index() {
        return "index";
    }

    @GetMapping("/personal")
    public String portalPersonal() {
        return "personal";
    }

    @GetMapping("/login-personal")
    public String loginPersonal() {
        return "personal-login";
    }
}
