package com.tp.jpa.model;

import com.tp.jpa.model.enums.Estado;
import com.tp.jpa.model.enums.FormaPago;

import jakarta.persistence.*;

import jakarta.validation.constraints.NotNull;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.ToString;
import lombok.experimental.SuperBuilder;

import java.time.LocalDate;
import java.util.HashSet;
import java.util.Optional;
import java.util.Set;

@Data
@NoArgsConstructor
@AllArgsConstructor
@SuperBuilder
@EqualsAndHashCode(callSuper = true)
@ToString(callSuper=true)

@Table(name = "pedidos")
@Entity

public class Pedido extends Base implements Calculable {

    @NotNull(message = "La fecha del pedido es obligatoria")
    @Column(name = "fecha_pedido", nullable = false)
    private LocalDate fecha;

    @NotNull(message = "El estado del pedido es obligatorio")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Estado estado;

    @Builder.Default
    @Column(nullable = false)
    private Double total = 0.0;

    @NotNull(message = "La forma de pago es obligatoria")
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private FormaPago formaPago;


    // relacion unidireccional de composicion fuerte (rombo negro): Un pedido tiene muchos detalles
    // orphanRemoval = true: si un DetallePedido se desvincula del Pedido, se elimina de la BD
    @OneToMany(cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @JoinColumn(name = "pedido_id")
    @Builder.Default
    private Set<DetallePedido> detalles = new HashSet<>();

    // ---- LOGICA DE NEGOCIO FUNCIONAL ----
    //1. Metodo obligatorio por la interfaz calculable usando Streams

     @Override
    public void calcularTotal() {
        this.total = this.detalles.stream()
                .mapToDouble(DetallePedido::getSubtotal)
                .sum();
    }

    //2. Metodo para agregar un detalle, con helper
    public void addDetallePedido(int cantidad, Producto producto) {
        DetallePedido nuevoDetalle = DetallePedido.builder()
                .cantidad(cantidad)
                .producto(producto)
                .subtotal(cantidad * producto.getPrecio())
                .build();

        this.detalles.add(nuevoDetalle);
        this.calcularTotal(); //se recalcula el total del pedido al agregar algo
    }

    //3. Metodo para buscar un detalle segun el producto, usando filter() y findFirst (devuelve un Optional)
    public Optional<DetallePedido> findDetallePedidoByProducto(Producto producto) {
        return this.detalles.stream()
                .filter(detalle -> detalle.getProducto().equals(producto))
                .findFirst();
    }

    //4. Metodo para borrar un detalle usando IfPresent(), actualizado con helper
    public void deleteDetallePedidoByProducto(Producto producto) {
        // solo si hay algo dentro, lo borra y recalcula
        findDetallePedidoByProducto(producto).ifPresent(detalle -> {
            this.detalles.remove(detalle);
            this.calcularTotal();
        });

    }

}
