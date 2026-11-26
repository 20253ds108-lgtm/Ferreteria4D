package com.utez.ferreteria.service;

import com.utez.ferreteria.model.Categoria;
import com.utez.ferreteria.repository.CategoriaRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class CategoriaService {

    private final CategoriaRepository categoriaRepository;

    public List<Categoria> listarTodas() {
        return categoriaRepository.findAll();
    }

    public Categoria guardar(Categoria categoria) {
        if (categoria.getNombre_categoria() == null || categoria.getNombre_categoria().isBlank()) {
            throw new IllegalArgumentException("El nombre de la categoría es obligatorio.");
        }
        return categoriaRepository.save(categoria);
    }

    public Categoria actualizar(Integer id, Categoria datos) {
        Categoria existente = categoriaRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Categoría no encontrada."));
        if (datos.getNombre_categoria() == null || datos.getNombre_categoria().isBlank()) {
            throw new IllegalArgumentException("El nombre de la categoría es obligatorio.");
        }
        existente.setNombre_categoria(datos.getNombre_categoria());
        existente.setDescripcion(datos.getDescripcion());
        return categoriaRepository.save(existente);
    }
}