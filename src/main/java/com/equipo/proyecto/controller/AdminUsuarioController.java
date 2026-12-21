package com.equipo.proyecto.controller;

import jakarta.persistence.EntityNotFoundException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;

import org.springframework.security.core.Authentication;
import org.springframework.security.web.authentication.logout.SecurityContextLogoutHandler;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

import com.equipo.proyecto.dto.UsuarioAdminForm;
import com.equipo.proyecto.dto.UsuarioAdminView;
import com.equipo.proyecto.model.Rol;
import com.equipo.proyecto.model.Usuario;
import com.equipo.proyecto.service.AdministracionUsuarioService;
import com.equipo.proyecto.service.NombreUsuarioDuplicadoException;
import com.equipo.proyecto.service.UltimoAdministradorException;

@Controller
public class AdminUsuarioController {

    private final AdministracionUsuarioService administracionUsuarioService;
    private final SecurityContextLogoutHandler logoutHandler = new SecurityContextLogoutHandler();

    public AdminUsuarioController(AdministracionUsuarioService administracionUsuarioService) {
        this.administracionUsuarioService = administracionUsuarioService;
    }

    @GetMapping("/admin/usuarios")
    public String listar(Model model) {
        model.addAttribute("usuarios", administracionUsuarioService.listar().stream()
                .map(UsuarioAdminView::desde)
                .toList());
        return "admin-usuarios";
    }

    @GetMapping("/admin/usuarios/{id}/editar")
    public String editar(@PathVariable Long id, Model model) {
        try {
            Usuario usuario = administracionUsuarioService.buscarPorId(id);
            model.addAttribute("usuarioId", usuario.getId());
            model.addAttribute("formulario", crearFormulario(usuario));
            cargarRoles(model);
            return "admin-usuario-editar";
        } catch (EntityNotFoundException exception) {
            return "redirect:/admin/usuarios?error";
        }
    }

    @PostMapping("/admin/usuarios/{id}/editar")
    public String guardar(
            @PathVariable Long id,
            @Valid @ModelAttribute("formulario") UsuarioAdminForm formulario,
            BindingResult resultado,
            Authentication authentication,
            HttpServletRequest request,
            HttpServletResponse response,
            Model model) {
        cargarRoles(model);
        String contrasena = formulario.getContrasena();
        if (contrasena != null && !contrasena.isBlank()
                && (contrasena.length() < 8 || contrasena.length() > 72)) {
            resultado.rejectValue("contrasena", "contrasena.invalida",
                    "La contraseña nueva debe tener entre 8 y 72 caracteres.");
        }
        if (resultado.hasErrors()) {
            model.addAttribute("usuarioId", id);
            return "admin-usuario-editar";
        }

        try {
            Usuario usuario = administracionUsuarioService.buscarPorId(id);
            boolean editaSuPropiaCuenta = authentication.getName().equalsIgnoreCase(usuario.getNombre());
            administracionUsuarioService.actualizar(
                    id, formulario.getNombre(), formulario.getRol(), formulario.getContrasena());
            if (editaSuPropiaCuenta) {
                logoutHandler.logout(request, response, authentication);
                return "redirect:/login-personal?sesionCerrada";
            }
            return "redirect:/admin/usuarios?actualizado";
        } catch (NombreUsuarioDuplicadoException exception) {
            resultado.rejectValue("nombre", "nombre.duplicado", exception.getMessage());
            model.addAttribute("usuarioId", id);
            return "admin-usuario-editar";
        } catch (UltimoAdministradorException exception) {
            model.addAttribute("errorAdmin", exception.getMessage());
            model.addAttribute("usuarioId", id);
            return "admin-usuario-editar";
        } catch (EntityNotFoundException exception) {
            return "redirect:/admin/usuarios?error";
        }
    }

    @PostMapping("/admin/usuarios/{id}/eliminar")
    public String eliminar(
            @PathVariable Long id,
            Authentication authentication,
            HttpServletRequest request,
            HttpServletResponse response) {
        try {
            Usuario usuario = administracionUsuarioService.buscarPorId(id);
            boolean eliminaSuPropiaCuenta = authentication.getName().equalsIgnoreCase(usuario.getNombre());
            administracionUsuarioService.eliminar(id);
            if (eliminaSuPropiaCuenta) {
                logoutHandler.logout(request, response, authentication);
                return "redirect:/login-personal?sesionCerrada";
            }
            return "redirect:/admin/usuarios?eliminado";
        } catch (UltimoAdministradorException exception) {
            return "redirect:/admin/usuarios?ultimoAdmin";
        } catch (EntityNotFoundException exception) {
            return "redirect:/admin/usuarios?error";
        }
    }

    private UsuarioAdminForm crearFormulario(Usuario usuario) {
        UsuarioAdminForm formulario = new UsuarioAdminForm();
        formulario.setNombre(usuario.getNombre());
        formulario.setRol(usuario.getRol());
        return formulario;
    }

    private void cargarRoles(Model model) {
        model.addAttribute("roles", Rol.values());
    }
}
