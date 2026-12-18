
package com.cibertec.app.entity;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@Entity
@Table(name = "cuenta_bancaria")
public class Cuenta implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idcuenta;

    @Column(name = "numero_cuenta")
    private String numero_cuenta;

    @ManyToOne
    @JoinColumn(name = "idcliente")
    private Cliente cliente;

    private BigDecimal saldo;

    @Column(name = "fecha_apertura")
    private LocalDateTime fecha;

    private String estado;
}
