package com.equipo.proyecto.controller;

import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

import com.equipo.proyecto.model.Usuario;

@Controller
public class ClienteController {

    @GetMapping("/cliente")
    public String portal(@AuthenticationPrincipal Usuario usuario, Model model) {
        model.addAttribute("nombre", usuario.getNombre());
        return "cliente";
    }
}
