package com.utez.ferreteria.service;

import com.utez.ferreteria.model.Cliente;
import com.utez.ferreteria.repository.ClienteRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ClienteService {

    private final ClienteRepository clienteRepository;

    public List<Cliente> listarTodos() {
        return clienteRepository.findAll();
    }

    public Cliente guardar(Cliente cliente) {
        if (cliente.getNombre_completo() == null || cliente.getNombre_completo().isBlank()) {
            throw new IllegalArgumentException("El nombre del cliente es obligatorio.");
        }
        if (cliente.getTelefono() == null || cliente.getTelefono().isBlank()) {
            throw new IllegalArgumentException("El teléfono del cliente es obligatorio.");
        }
        return clienteRepository.save(cliente);
    }

    public Cliente actualizar(Integer id, Cliente datos) {
        Cliente existente = clienteRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Cliente no encontrado."));
        if (datos.getNombre_completo() == null || datos.getNombre_completo().isBlank()) {
            throw new IllegalArgumentException("El nombre del cliente es obligatorio.");
        }
        if (datos.getTelefono() == null || datos.getTelefono().isBlank()) {
            throw new IllegalArgumentException("El teléfono del cliente es obligatorio.");
        }
        existente.setNombre_completo(datos.getNombre_completo());
        existente.setTelefono(datos.getTelefono());
        existente.setCorreo(datos.getCorreo());
        existente.setNotas(datos.getNotas());
        return clienteRepository.save(existente);
    }
}