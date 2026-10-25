package com.utez.ferreteria.repository;
import com.utez.ferreteria.model.Categoria;
import org.springframework.data.jpa.repository.JpaRepository;
public interface CategoriaRepository extends JpaRepository<Categoria, Integer> {}