package com.tp.jpa.model;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

//validaciones
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

@Data
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper=true)

@Table(name = "productos")
@Entity
public class Producto extends Base {

    @NotBlank(message = "el nombre del producto no puede estar vacio")
    @Column(unique = true, nullable = false, length = 100)
    private String nombre;

    @NotNull(message = "El precio es obligatorio")
    @Min(value = 0, message = "El precio no puede ser negativo")
    @Column(nullable = false)
    private Double precio;

    @NotBlank(message = "La descripcion es obligatoria")
    private String descripcion;

    @Min(value = 0, message = "El Stock no puede ser negativo")
    private int stock;

    @NotBlank(message = "La ruta de la imagen es obligatoria")
    private String imagen;

    @NotNull(message = "Debe especificar explicitamente si esta disponible")
    private Boolean disponible;

}
