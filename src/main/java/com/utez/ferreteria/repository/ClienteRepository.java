package com.utez.ferreteria.repository;
import com.utez.ferreteria.model.Cliente;
import org.springframework.data.jpa.repository.JpaRepository;
public interface ClienteRepository extends JpaRepository<Cliente, Integer> {}