package com.utez.ferreteria.repository;

import com.utez.ferreteria.model.Producto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ProductoRepository extends JpaRepository<Producto, Integer> {

    List<Producto> findByActivoTrue();

    @Query("SELECT p FROM Producto p WHERE p.proveedor.id_proveedor = :idProveedor")
    List<Producto> findByProveedorId(@Param("idProveedor") Integer idProveedor);

    @Query("SELECT p FROM Producto p WHERE p.codigo_interno = :codigo")
    Optional<Producto> findByCodigoInterno(@Param("codigo") String codigo);
}