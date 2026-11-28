package com.utez.ferreteria.service;

import com.utez.ferreteria.dto.LoginRequestDTO;
import com.utez.ferreteria.dto.UsuarioResponseDTO;
import com.utez.ferreteria.enums.Rol;
import com.utez.ferreteria.model.Usuario;
import com.utez.ferreteria.repository.UsuarioRepository;
import jakarta.annotation.PostConstruct;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
@RequiredArgsConstructor
public class UsuarioService {

    private final UsuarioRepository usuarioRepository;

    //Esto es solo para pruebas por lo que se crea un usuario administrador por defecto al iniciar la aplicacion
    //Borrenlo despues de probar la aplicacion, o cambienlo por un metodo de creacion de usuarios mas seguro
    @PostConstruct
    public void initAdminPorDefecto() {
        if (usuarioRepository.count() == 0) {
            Usuario admin = new Usuario();
            admin.setNombre_completo("Administrador General");
            admin.setCorreo("admin@ferreteria.com");
            admin.setContrasena("admin123");
            admin.setRol(Rol.ADMINISTRADOR);
            admin.setActivo(true);
            usuarioRepository.save(admin);
        }
    }

    public List<UsuarioResponseDTO> listarTodos() {
        return usuarioRepository.findAll()
                .stream()
                .map(UsuarioResponseDTO::fromEntity)
                .toList();
    }

    public UsuarioResponseDTO guardar(Usuario usuario) {
        if (usuario.getNombre_completo() == null || usuario.getNombre_completo().isBlank()) {
            throw new IllegalArgumentException("El nombre completo es obligatorio.");
        }
        if (usuario.getCorreo() == null || usuario.getCorreo().isBlank()) {
            throw new IllegalArgumentException("El correo electrónico es obligatorio.");
        }
        if (usuarioRepository.findByCorreo(usuario.getCorreo().trim()).isPresent()) {
            throw new IllegalArgumentException("Ya existe un usuario registrado con ese correo.");
        }
        if (usuario.getContrasena() == null || usuario.getContrasena().isBlank()) {
            throw new IllegalArgumentException("La contraseña es obligatoria.");
        }
        if (usuario.getRol() == null) {
            throw new IllegalArgumentException("Debe asignar un rol al usuario.");
        }

        usuario.setCorreo(usuario.getCorreo().trim());
        if (usuario.getActivo() == null) {
            usuario.setActivo(true);
        }

        return UsuarioResponseDTO.fromEntity(usuarioRepository.save(usuario));
    }

    public UsuarioResponseDTO actualizar(Integer id, Usuario datos) {
        Usuario existente = usuarioRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado."));

        if (datos.getNombre_completo() == null || datos.getNombre_completo().isBlank()) {
            throw new IllegalArgumentException("El nombre completo es obligatorio.");
        }
        if (datos.getCorreo() == null || datos.getCorreo().isBlank()) {
            throw new IllegalArgumentException("El correo electrónico es obligatorio.");
        }

        Optional<Usuario> duplicado = usuarioRepository.findByCorreo(datos.getCorreo().trim());
        if (duplicado.isPresent() && !duplicado.get().getId_usuario().equals(id)) {
            throw new IllegalArgumentException("Otro usuario ya utiliza ese correo electrónico.");
        }

        if (datos.getRol() == null) {
            throw new IllegalArgumentException("Debe asignar un rol al usuario.");
        }

        existente.setNombre_completo(datos.getNombre_completo());
        existente.setCorreo(datos.getCorreo().trim());
        existente.setRol(datos.getRol());

        // Solo actualiza la contraseña si se envio una nueva
        if (datos.getContrasena() != null && !datos.getContrasena().isBlank()) {
            existente.setContrasena(datos.getContrasena());
        }
        if (datos.getActivo() != null) {
            existente.setActivo(datos.getActivo());
        }

        return UsuarioResponseDTO.fromEntity(usuarioRepository.save(existente));
    }

    public UsuarioResponseDTO cambiarEstado(Integer id, Boolean activo) {
        Usuario existente = usuarioRepository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException("Usuario no encontrado."));
        existente.setActivo(activo);
        return UsuarioResponseDTO.fromEntity(usuarioRepository.save(existente));
    }

    public UsuarioResponseDTO login(LoginRequestDTO request) {
        if (request.getCorreo() == null || request.getCorreo().isBlank()
                || request.getContrasena() == null || request.getContrasena().isBlank()) {
            throw new IllegalArgumentException("Ingresa correo y contraseña.");
        }

        Usuario usuario = usuarioRepository.findByCorreo(request.getCorreo().trim())
                .orElseThrow(() -> new IllegalArgumentException("Correo o contraseña incorrectos."));

        if (!usuario.getContrasena().equals(request.getContrasena())) {
            throw new IllegalArgumentException("Correo o contraseña incorrectos.");
        }

        // Regla de negocio: un usuario desactivado no debe poder ingresar
        if (!Boolean.TRUE.equals(usuario.getActivo())) {
            throw new IllegalArgumentException("Acceso denegado: este usuario está desactivado.");
        }

        return UsuarioResponseDTO.fromEntity(usuario);
    }
}