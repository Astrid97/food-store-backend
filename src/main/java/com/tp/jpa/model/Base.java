package com.tp.jpa.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder

@MappedSuperclass // no es una tabla en si, sus hijos heredaran estas columnas

public abstract class Base {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY) // autoincremental
    private Long id;
    private boolean eliminado;
    @Column(name = "fecha_creacion")
    private LocalDateTime createdAt;

}

