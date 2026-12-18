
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
@Table(name = "transferencia")
public class Transferencia implements Serializable {

    private static final long serialVersionUID = 1L;

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long idtransferencia;

    @Column(name = "codigo_transferencia")
    private String codigo_transferencia;

    @ManyToOne
    @JoinColumn(name = "idcuenta_origen")
    private Cuenta cuentaOrigen;

    @ManyToOne
    @JoinColumn(name = "idcuenta_destino")
    private Cuenta cuentaDestino;

    private BigDecimal monto;

    @Column(name = "fecha")
    private LocalDateTime fecha;

    private String estado;

    @Transient
    private String motivo;
}
