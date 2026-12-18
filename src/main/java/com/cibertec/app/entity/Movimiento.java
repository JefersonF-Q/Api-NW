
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
@Table(name = "movimiento")
public class Movimiento implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idmovimiento;

    @ManyToOne
    @JoinColumn(name = "idcuenta")
    private Cuenta cuenta;

    @ManyToOne
    @JoinColumn(name = "idtransferencia")
    private Transferencia transferencia;

    @Column(name = "tipo_movimiento")
    private String tipoMovimiento;

    private BigDecimal monto;

    @Column(name = "saldo_anterior")
    private BigDecimal saldoAnterior;

    @Column(name = "saldo_posterior")
    private BigDecimal saldoPosterior;

    @Column(name = "fecha")
    private LocalDateTime fecha;
}
