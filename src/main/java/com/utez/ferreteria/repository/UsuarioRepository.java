package com.utez.ferreteria.repository;
import com.utez.ferreteria.model.Usuario;
import org.springframework.data.jpa.repository.JpaRepository;
public interface UsuarioRepository extends JpaRepository<Usuario, Integer> {}