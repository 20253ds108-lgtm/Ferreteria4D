package com.utez.ferreteria.controller;

import com.utez.ferreteria.dto.VentaRequestDTO;
import com.utez.ferreteria.model.DetalleVenta;
import com.utez.ferreteria.model.Venta;
import com.utez.ferreteria.service.VentaService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/ventas")
@CrossOrigin(origins = "*")
@RequiredArgsConstructor
public class VentaController {

    private final VentaService ventaService;

    @GetMapping
    public List<Venta> listar() {
        return ventaService.listarTodas();
    }

    @GetMapping("/{id}/detalles")
    public List<DetalleVenta> listarDetalles(@PathVariable Integer id) {
        return ventaService.listarDetallesPorVenta(id);
    }

    @PostMapping
    public ResponseEntity<?> registrar(@RequestBody VentaRequestDTO dto) {
        try {
            return ResponseEntity.ok(ventaService.registrarVenta(dto));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
}