package com.tp.jpa.model;

import jakarta.persistence.*;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;
import lombok.experimental.SuperBuilder;

import jakarta.validation.constraints.NotBlank;

import java.util.HashSet;
import java.util.Set;

@Data
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper=true)

@Table(name = "categorias")
@Entity
public class Categoria extends Base {

    @NotBlank(message = "El nombre de la categoria es obligatorio")
    private String nombre;

    @NotBlank(message = "La descripcion de la categoria es obligatoria")
    private String descripcion;

    // Relacion unidireccional de agregacion debil (rombo blanco): Una categoria agrupa muchos Productos
    // PERSIST y MERGE para guardar/actualizar, pero no para borrar
    @OneToMany(cascade = {CascadeType.PERSIST, CascadeType.MERGE}, fetch = FetchType.EAGER)
    @JoinColumn(name = "categoria_id")
    @Builder.Default
    private Set<Producto> productos = new HashSet<>();

    // ---- MÉTODOS HELPER ----
    public void addProducto(Producto producto) {
        this.productos.add(producto);
    }

    public void removeProducto(Producto producto) {
        this.productos.remove(producto);
    }

}
