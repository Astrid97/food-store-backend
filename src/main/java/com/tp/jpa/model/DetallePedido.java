package com.tp.jpa.model;

import jakarta.persistence.*;
import lombok.*;
import lombok.experimental.SuperBuilder;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

@Data
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper=true)

@Table(name = "detalles_pedido")
@Entity
public class DetallePedido extends Base {

    @Min(value = 1, message = "La cantidad minima a pedir es 1")
    private int cantidad;

    @Builder.Default
    private Double subtotal = 0.0;

    @NotNull(message = "El producto es obligatorio en el detalle")

    // relacion unidireccional: muchos detalles pueden apuntar a 1 producto
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "producto_id")
    private Producto producto;

}
