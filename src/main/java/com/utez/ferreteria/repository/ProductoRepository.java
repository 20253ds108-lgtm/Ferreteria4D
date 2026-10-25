package com.utez.ferreteria.repository;
import com.utez.ferreteria.model.Producto;
import org.springframework.data.jpa.repository.JpaRepository;
public interface ProductoRepository extends JpaRepository<Producto, Integer> {}