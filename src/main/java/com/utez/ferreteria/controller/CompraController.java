package com.utez.ferreteria.controller;


import com.utez.ferreteria.dto.CompraRequestDTO;
import com.utez.ferreteria.model.Compra;
import com.utez.ferreteria.model.DetalleCompra;
import com.utez.ferreteria.service.CompraService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;


import java.util.List;
import java.util.Map;


@RestController
@RequestMapping("/api/compras")
@CrossOrigin(origins = "*")
@RequiredArgsConstructor
public class CompraController {


    private final CompraService compraService;


    @GetMapping
    public List<Compra> listar() {
        return compraService.listarTodas();
    }


    @GetMapping("/{id}/detalles")
    public List<DetalleCompra> listarDetalles(@PathVariable Integer id) {
        return compraService.listarDetallesPorCompra(id);
    }


    @PostMapping
    public ResponseEntity<?> registrar(@RequestBody CompraRequestDTO dto) {
        try {
            return ResponseEntity.ok(compraService.registrarCompra(dto));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
}