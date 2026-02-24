package com.corebanking.model;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "transacoes",
        indexes = {
            @Index(name = "idx_conta_origem", columnList = "conta_origem_id"),
            @Index(name = "idx_data",         columnList = "realizadaEm"),
        })
@Getter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Transacao {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TipoTransacao tipo;

    @Column(nullable = false, precision = 15, scale = 2)
    private BigDecimal valor;

    @Column(length = 200)
    private String descricao;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "conta_origem_id")
    private Conta contaOrigem;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "conta_destino_id")
    private Conta contaDestino;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatusTransacao status;

    @Column(nullable = false, updatable = false)
    private LocalDateTime realizadaEm;

    @PrePersist
    public void prePersist() {
        this.realizadaEm = LocalDateTime.now();
        if (this.status == null) this.status = StatusTransacao.CONCLUIDA;
    }

    public enum TipoTransacao    { DEPOSITO, SAQUE, TRANSFERENCIA, PIX }
    public enum StatusTransacao  { CONCLUIDA, FALHA, PENDENTE }
}
