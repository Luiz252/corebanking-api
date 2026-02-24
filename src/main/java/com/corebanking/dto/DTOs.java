package com.corebanking.dto;

import com.corebanking.model.Conta;
import com.corebanking.model.Transacao;
import jakarta.validation.constraints.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class DTOs {

    @Getter @Setter
    public static class RegisterRequest {
        @NotBlank(message = "Nome obrigatório") private String nome;
        @NotBlank @Size(min = 11, max = 11, message = "CPF deve ter 11 dígitos") private String cpf;
        @NotBlank @Email(message = "Email inválido") private String email;
        @NotBlank @Size(min = 6, message = "Senha deve ter no mínimo 6 caracteres") private String senha;
    }

    @Getter @Setter
    public static class LoginRequest {
        @NotBlank @Email private String email;
        @NotBlank private String senha;
    }

    @Getter @Builder
    public static class AuthResponse {
        private String token;
        private String tipo;
        private String nome;
        private String email;
    }

    @Getter @Setter
    public static class AbrirContaRequest {
        @NotNull(message = "Tipo de conta obrigatório") private Conta.TipoConta tipo;
        private BigDecimal depositoInicial;
    }

    @Getter @Builder
    public static class ContaResponse {
        private Long id;
        private String numeroConta;
        private String agencia;
        private String tipo;
        private BigDecimal saldo;
        private boolean ativa;
        private String nomeCliente;
        private LocalDateTime criadaEm;
    }

    @Getter @Setter
    public static class TransacaoRequest {
        @NotNull(message = "Tipo de transação obrigatório") private Transacao.TipoTransacao tipo;
        @NotNull @DecimalMin(value = "0.01", message = "Valor mínimo é R$0,01") private BigDecimal valor;
        private String descricao;
        private String numeroContaDestino;
    }

    @Getter @Builder
    public static class TransacaoResponse {
        private Long id;
        private String tipo;
        private BigDecimal valor;
        private String descricao;
        private String status;
        private String contaOrigem;
        private String contaDestino;
        private BigDecimal saldoAposOperacao;
        private LocalDateTime realizadaEm;
    }

    @Getter @Builder
    public static class ExtratoItem {
        private Long id;
        private String tipo;
        private BigDecimal valor;
        private String descricao;
        private String status;
        private String contaDestino;
        private LocalDateTime realizadaEm;
    }
}
