package com.biostore.backend.Controller;

import com.biostore.backend.DTO.ProductoDTO;
import com.biostore.backend.DTO.StockRequest;
import com.biostore.backend.Service.ProductoService;

import jakarta.validation.Valid;

import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/productos")
@RequiredArgsConstructor
public class ProductoController {

    private final ProductoService productoService;

    @GetMapping
    public ResponseEntity<List<ProductoDTO>> listarProductos() {
        return ResponseEntity.ok(productoService.listarProductos());
    }

    @GetMapping("/franquicia/{franquiciaId}")
    public ResponseEntity<List<ProductoDTO>> listarPorFranquicia(@PathVariable Integer franquiciaId) {
        return ResponseEntity.ok(productoService.listarPorFranquicia(franquiciaId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProductoDTO> obtenerPorId(@PathVariable Integer id) {
        return ResponseEntity.ok(productoService.obtenerPorId(id));
    }

    @PostMapping
    public ResponseEntity<ProductoDTO> crearProducto(@RequestBody ProductoDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(productoService.crearProducto(dto));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ProductoDTO> actualizarProducto(
            @PathVariable Integer id,
            @RequestBody ProductoDTO dto) {
        return ResponseEntity.ok(productoService.actualizarProducto(id, dto));
    }

    @PatchMapping("/{id}/descontar-stock")
    public ResponseEntity<ProductoDTO> descontarStock(
            @PathVariable Integer id,
            @Valid @RequestBody StockRequest request) {
    if (request.getCantidad() <= 0) {
        throw new IllegalArgumentException("La cantidad a descontar debe ser mayor a 0");
    }
    return ResponseEntity.ok(productoService.descontarStock(id, request.getCantidad()));
}

    @PatchMapping("/{id}/stock")
    public ResponseEntity<ProductoDTO> setStock(
            @PathVariable Integer id,
            @Valid @RequestBody StockRequest request) {
    return ResponseEntity.ok(productoService.setStock(id, request.getCantidad()));
}

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> eliminarProducto(@PathVariable Integer id) {
        productoService.eliminarProducto(id);
        return ResponseEntity.noContent().build();
    }
}