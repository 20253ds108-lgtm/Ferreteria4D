package com.utez.ferreteria.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "proveedores")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class Proveedor {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id_proveedor;

    @Column(length = 100)
    private String nombre_empresa;

    @Column(length = 100)
    private String contacto_nombre;

    @Column(length = 20)
    private String telefono;

    @Column(length = 100)
    private String correo;

    @Column(columnDefinition = "TEXT")
    private String notas_operativas;
}