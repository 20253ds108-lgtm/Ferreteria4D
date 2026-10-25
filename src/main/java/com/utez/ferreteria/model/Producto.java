package com.utez.ferreteria.model;

import com.utez.ferreteria.enums.ModalidadVenta;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.math.BigDecimal;

@Entity
@Table(name = "productos")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class Producto {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id_producto;

    @ManyToOne
    @JoinColumn(name = "id_proveedor")
    private Proveedor proveedor;

    @ManyToOne
    @JoinColumn(name = "id_categoria")
    private Categoria categoria;

    @Column(length = 50)
    private String codigo_interno;

    @Column(length = 100)
    private String nombre;

    @Enumerated(EnumType.STRING)
    private ModalidadVenta modalidad_venta;

    @Column(length = 20)
    private String unidad_medida;

    @Column(precision = 10, scale = 2)
    private BigDecimal precio_proveedor;

    @Column(precision = 10, scale = 2)
    private BigDecimal precio_venta;

    @Column(precision = 10, scale = 2)
    private BigDecimal venta_minima;

    @Column(precision = 10, scale = 2)
    private BigDecimal existencia;

    @Column(length = 50)
    private String ubicacion;

    private Boolean activo;
}