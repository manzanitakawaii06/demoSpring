
package com.example.demo.controller;

import com.example.demo.model.Orden;
import com.example.demo.service.OrdenService;
import com.example.demo.service.OrdenService.DatosEntrega;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/ordenes")
@CrossOrigin(origins = "*")
public class OrdenController {

    private final OrdenService ordenService;

    public OrdenController(OrdenService ordenService) {
        this.ordenService = ordenService;
    }

    // Registrar una compra utilizando el carrito del usuario.
    @PostMapping("/usuario/{usuarioId}/checkout")
    public ResponseEntity<Orden> checkout(
            @PathVariable Long usuarioId,
            @RequestBody DatosEntrega datos) {

        Orden orden = ordenService.checkout(usuarioId, datos);

        return ResponseEntity
                .created(URI.create("/api/ordenes/" + orden.getId()))
                .body(orden);
    }

    // Consultar todas las compras de un usuario.
    @GetMapping("/usuario/{usuarioId}")
    public List<Orden> findByUsuario(@PathVariable Long usuarioId) {
        return ordenService.findByUsuario(usuarioId);
    }
    
    // Consultar todas las compras registradas.
    @GetMapping
    public List<Orden> findAll() {
        return ordenService.findAll();
    }


    // Consultar una compra por su ID.
    @GetMapping("/{id}")
    public Orden findById(@PathVariable Long id) {
        return ordenService.findById(id);
    }

    // Consultar una compra por su código.
    @GetMapping("/codigo/{codigo}")
    public Orden findByCodigo(@PathVariable String codigo) {
        return ordenService.findByCodigo(codigo);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<String> handleValidationError(
            IllegalArgumentException error) {

        return ResponseEntity
                .status(HttpStatus.BAD_REQUEST)
                .body(error.getMessage());
    }
}
