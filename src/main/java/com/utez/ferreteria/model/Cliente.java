package com.utez.ferreteria.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "clientes")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class Cliente {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id_cliente;

    @Column(length = 100)
    private String nombre_completo;

    @Column(length = 20)
    private String telefono;

    @Column(length = 100)
    private String correo;

    @Column(columnDefinition = "TEXT")
    private String notas;
}