package com.equipo.proyecto.controller;

import jakarta.persistence.EntityNotFoundException;
import jakarta.validation.Valid;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;

import com.equipo.proyecto.dto.ProductoAdminForm;
import com.equipo.proyecto.model.Producto;
import com.equipo.proyecto.service.ProductoService;

@Controller
public class AdminMenuController {

    private final ProductoService productoService;

    public AdminMenuController(ProductoService productoService) {
        this.productoService = productoService;
    }

    @GetMapping("/admin/menu")
    public String listar(Model model) {
        model.addAttribute("productos", productoService.listar());
        return "admin-menu";
    }

    @GetMapping("/admin/menu/{id}/editar")
    public String editar(@PathVariable Long id, Model model) {
        try {
            Producto producto = productoService.buscarPorId(id)
                    .orElseThrow(() -> new EntityNotFoundException("No existe el producto."));
            model.addAttribute("productoId", id);
            model.addAttribute("formulario", crearFormulario(producto));
            return "admin-menu-editar";
        } catch (EntityNotFoundException exception) {
            return "redirect:/admin/menu?error";
        }
    }

    @PostMapping("/admin/menu/{id}/editar")
    public String guardar(
            @PathVariable Long id,
            @Valid @ModelAttribute("formulario") ProductoAdminForm formulario,
            BindingResult resultado,
            Model model) {
        if (resultado.hasErrors()) {
            model.addAttribute("productoId", id);
            return "admin-menu-editar";
        }

        try {
            productoService.actualizarDatosMenu(id, formulario.getNombre(), formulario.getPrecio());
            return "redirect:/admin/menu?actualizado";
        } catch (EntityNotFoundException exception) {
            return "redirect:/admin/menu?error";
        }
    }

    @PostMapping("/admin/menu/{id}/eliminar")
    public String eliminar(@PathVariable Long id) {
        try {
            productoService.eliminar(id);
            return "redirect:/admin/menu?eliminado";
        } catch (EntityNotFoundException exception) {
            return "redirect:/admin/menu?error";
        }
    }

    private ProductoAdminForm crearFormulario(Producto producto) {
        ProductoAdminForm formulario = new ProductoAdminForm();
        formulario.setNombre(producto.getNombre());
        formulario.setPrecio(producto.getPrecio());
        return formulario;
    }
}
