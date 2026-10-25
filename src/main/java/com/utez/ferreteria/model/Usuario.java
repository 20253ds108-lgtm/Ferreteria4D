package com.utez.ferreteria.model;

import com.utez.ferreteria.enums.Rol;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "usuarios")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor
public class Usuario {
    @Id @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id_usuario;

    @Enumerated(EnumType.STRING)
    @Column(length = 50)
    private Rol rol;

    @Column(length = 100)
    private String nombre_completo;

    @Column(length = 100)
    private String correo;

    @Column(length = 255)
    private String contrasena;

    private Boolean activo;
}