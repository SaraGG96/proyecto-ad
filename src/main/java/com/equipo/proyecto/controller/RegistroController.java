package com.equipo.proyecto.controller;

import jakarta.validation.Valid;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PostMapping;

import com.equipo.proyecto.dto.RegistroClienteForm;
import com.equipo.proyecto.service.NombreUsuarioDuplicadoException;
import com.equipo.proyecto.service.UsuarioService;

@Controller
public class RegistroController {

    private final UsuarioService usuarioService;

    public RegistroController(UsuarioService usuarioService) {
        this.usuarioService = usuarioService;
    }

    @GetMapping("/registro")
    public String mostrarFormulario(Model model) {
        model.addAttribute("formulario", new RegistroClienteForm());
        return "registro";
    }

    @PostMapping("/registro")
    public String registrarCliente(
            @Valid @ModelAttribute("formulario") RegistroClienteForm formulario,
            BindingResult resultado) {
        if (resultado.hasErrors()) {
            return "registro";
        }

        try {
            usuarioService.registrarCliente(formulario.getNombre(), formulario.getContrasena());
        } catch (NombreUsuarioDuplicadoException exception) {
            resultado.rejectValue("nombre", "nombre.duplicado", exception.getMessage());
            return "registro";
        }

        return "redirect:/?registrado";
    }
}
