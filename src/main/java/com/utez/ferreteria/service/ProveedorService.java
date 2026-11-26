package com.utez.ferreteria.service;

import com.utez.ferreteria.model.Proveedor;
import com.utez.ferreteria.repository.ProveedorRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ProveedorService {

    private final ProveedorRepository proveedorRepository;

    public List<Proveedor> listarTodos() {
        return proveedorRepository.findAll();
    }

    public Proveedor guardar(Proveedor proveedor) {
        if (proveedor.getNombre_empresa() == null || proveedor.getNombre_empresa().isBlank()) {
            throw new IllegalArgumentException("El nombre de la empresa proveedora es obligatorio.");
        }
        return proveedorRepository.save(proveedor);
    }

    public Proveedor actualizar(Integer id, Proveedor datos) {
        Proveedor existente = proveedorRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Proveedor no encontrado."));
        if (datos.getNombre_empresa() == null || datos.getNombre_empresa().isBlank()) {
            throw new IllegalArgumentException("El nombre de la empresa proveedora es obligatorio.");
        }
        existente.setNombre_empresa(datos.getNombre_empresa());
        existente.setContacto_nombre(datos.getContacto_nombre());
        existente.setTelefono(datos.getTelefono());
        existente.setCorreo(datos.getCorreo());
        existente.setNotas_operativas(datos.getNotas_operativas());
        return proveedorRepository.save(existente);
    }
}