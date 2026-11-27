package com.utez.ferreteria.repository;


import com.utez.ferreteria.model.DetalleCompra;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;


import java.util.List;


public interface DetalleCompraRepository extends JpaRepository<DetalleCompra, Integer> {


    @Query("SELECT d FROM DetalleCompra d WHERE d.compra.id_compra = :idCompra")
    List<DetalleCompra> findByCompraId(@Param("idCompra") Integer idCompra);
}