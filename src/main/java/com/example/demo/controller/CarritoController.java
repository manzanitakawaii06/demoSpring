
package com.example.demo.controller;

import com.example.demo.model.DetalleCarrito;
import com.example.demo.service.CarritoService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RestController
@RequestMapping("/api/carritos")
@CrossOrigin(origins = "*")
public class CarritoController {

    private final CarritoService carritoService;

    public CarritoController(CarritoService carritoService) {
        this.carritoService = carritoService;
    }

    // Consultar el carrito de un usuario
    @GetMapping("/usuario/{usuarioId}")
    public List<DetalleCarrito> findByUsuario(
            @PathVariable Long usuarioId) {

        return carritoService.findByUsuario(usuarioId);
    }

    // Agregar un producto
    @PostMapping("/usuario/{usuarioId}/productos")
    public ResponseEntity<DetalleCarrito> addProduct(
            @PathVariable Long usuarioId,
            @RequestBody ProductoRequest request) {

        DetalleCarrito detalle = carritoService.addProduct(
                usuarioId,
                request.getProductoId(),
                request.getCantidad()
        );

        return ResponseEntity.status(HttpStatus.CREATED).body(detalle);
    }

    // Modificar cantidad de un producto
    @PutMapping("/usuario/{usuarioId}/productos/{productoId}")
    public ResponseEntity<DetalleCarrito> updateQuantity(
            @PathVariable Long usuarioId,
            @PathVariable Long productoId,
            @RequestBody CantidadRequest request) {

        return ResponseEntity.ok(
                carritoService.updateQuantity(
                        usuarioId,
                        productoId,
                        request.getCantidad()
                )
        );
    }

    // Eliminar un producto
    @DeleteMapping("/usuario/{usuarioId}/productos/{productoId}")
    public ResponseEntity<Void> removeProduct(
            @PathVariable Long usuarioId,
            @PathVariable Long productoId) {

        if (!carritoService.removeProduct(usuarioId, productoId)) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.noContent().build();
    }

    // Vaciar el carrito
    @DeleteMapping("/usuario/{usuarioId}")
    public ResponseEntity<Void> clearCart(
            @PathVariable Long usuarioId) {

        if (!carritoService.clearCart(usuarioId)) {
            return ResponseEntity.notFound().build();
        }

        return ResponseEntity.noContent().build();
    }

    // Datos recibidos para agregar un producto
    public static class ProductoRequest {
        private Long productoId;
        private Integer cantidad;

        public Long getProductoId() {
            return productoId;
        }

        public void setProductoId(Long productoId) {
            this.productoId = productoId;
        }

        public Integer getCantidad() {
            return cantidad;
        }

        public void setCantidad(Integer cantidad) {
            this.cantidad = cantidad;
        }
    }

    // Datos recibidos para modificar una cantidad
    public static class CantidadRequest {
        private Integer cantidad;

        public Integer getCantidad() {
            return cantidad;
        }

        public void setCantidad(Integer cantidad) {
            this.cantidad = cantidad;
        }
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<String> handleValidationError(
            IllegalArgumentException error) {

        return ResponseEntity.badRequest().body(error.getMessage());
    }
}
