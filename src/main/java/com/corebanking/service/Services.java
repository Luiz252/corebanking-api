package com.corebanking.service;

import com.corebanking.dto.DTOs.*;
import com.corebanking.model.Cliente;
import com.corebanking.model.Conta;
import com.corebanking.model.Transacao;
import com.corebanking.repository.ClienteRepository;
import com.corebanking.repository.Repositories.*;
import com.corebanking.security.JwtUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.Random;
import java.util.stream.Collectors;

// ── Exceções de negócio ──────────────────────────────────────
class RecursoNaoEncontradoException extends RuntimeException {
    public RecursoNaoEncontradoException(String msg) { super(msg); }
}

class RegraDeNegocioException extends RuntimeException {
    public RegraDeNegocioException(String msg) { super(msg); }
}

// ── AuthService ─────────────────────────────────────────────
@Service
@RequiredArgsConstructor
@Slf4j
public class AuthService {

    private final ClienteRepository clienteRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final AuthenticationManager authManager;

    @Transactional
    public AuthResponse registrar(RegisterRequest request) {
        log.info("Registrando novo cliente: {}", request.getEmail());

        if (clienteRepository.existsByEmail(request.getEmail()))
            throw new RegraDeNegocioException("Email já cadastrado: " + request.getEmail());
        if (clienteRepository.existsByCpf(request.getCpf()))
            throw new RegraDeNegocioException("CPF já cadastrado");

        Cliente cliente = Cliente.builder()
                .nome(request.getNome())
                .cpf(request.getCpf())
                .email(request.getEmail())
                .senha(passwordEncoder.encode(request.getSenha()))
                .build();

        clienteRepository.save(cliente);

        return AuthResponse.builder()
                .token(jwtUtil.gerarToken(cliente))
                .tipo("Bearer")
                .nome(cliente.getNome())
                .email(cliente.getEmail())
                .build();
    }

    public AuthResponse login(LoginRequest request) {
        log.info("Login: {}", request.getEmail());
        try {
            authManager.authenticate(
                    new UsernamePasswordAuthenticationToken(request.getEmail(), request.getSenha())
            );
        } catch (AuthenticationException e) {
            throw new RegraDeNegocioException("Email ou senha inválidos");
        }

        Cliente cliente = clienteRepository.findByEmail(request.getEmail())
                .orElseThrow(() -> new RecursoNaoEncontradoException("Cliente não encontrado"));

        return AuthResponse.builder()
                .token(jwtUtil.gerarToken(cliente))
                .tipo("Bearer")
                .nome(cliente.getNome())
                .email(cliente.getEmail())
                .build();
    }
}

// ── ContaService ────────────────────────────────────────────
@Service
@RequiredArgsConstructor
@Slf4j
class ContaService {

    private final ContaRepository contaRepository;
    private final ClienteRepository clienteRepository;
    private final Random random = new Random();

    @Transactional
    public ContaResponse abrirConta(Long clienteId, AbrirContaRequest request) {
        Cliente cliente = clienteRepository.findById(clienteId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Cliente não encontrado"));

        Conta conta = Conta.builder()
                .numeroConta(gerarNumeroConta())
                .agencia("0001")
                .tipo(request.getTipo())
                .saldo(request.getDepositoInicial() != null ? request.getDepositoInicial() : BigDecimal.ZERO)
                .cliente(cliente)
                .build();

        contaRepository.save(conta);
        log.info("Conta aberta: {}", conta.getNumeroConta());
        return toResponse(conta);
    }

    public List<ContaResponse> listarContas(Long clienteId) {
        return contaRepository.findContasAtivasByClienteId(clienteId)
                .stream().map(this::toResponse).collect(Collectors.toList());
    }

    public ContaResponse buscarConta(Long clienteId, Long contaId) {
        Conta conta = contaRepository.findById(contaId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Conta não encontrada"));
        if (!conta.getCliente().getId().equals(clienteId))
            throw new RegraDeNegocioException("Conta não pertence ao cliente");
        return toResponse(conta);
    }

    private String gerarNumeroConta() {
        String numero;
        do { numero = String.format("%04d-%05d", random.nextInt(9999), random.nextInt(99999)); }
        while (contaRepository.existsByNumeroConta(numero));
        return numero;
    }

    ContaResponse toResponse(Conta c) {
        return ContaResponse.builder()
                .id(c.getId()).numeroConta(c.getNumeroConta()).agencia(c.getAgencia())
                .tipo(c.getTipo().name()).saldo(c.getSaldo()).ativa(c.isAtiva())
                .nomeCliente(c.getCliente().getNome()).criadaEm(c.getCriadaEm()).build();
    }
}

// ── TransacaoService ────────────────────────────────────────
@Service
@RequiredArgsConstructor
@Slf4j
class TransacaoService {

    private final TransacaoRepository transacaoRepository;
    private final ContaRepository contaRepository;

    @Transactional
    public TransacaoResponse realizarOperacao(Long clienteId, Long contaId, TransacaoRequest request) {
        Conta contaOrigem = contaRepository.findById(contaId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Conta não encontrada"));

        if (!contaOrigem.getCliente().getId().equals(clienteId))
            throw new RegraDeNegocioException("Conta não pertence ao cliente");
        if (!contaOrigem.isAtiva())
            throw new RegraDeNegocioException("Conta inativa");

        Conta contaDestino = null;

        switch (request.getTipo()) {
            case DEPOSITO -> contaOrigem.creditar(request.getValor());

            case SAQUE -> {
                if (!contaOrigem.temSaldoSuficiente(request.getValor()))
                    throw new RegraDeNegocioException(
                            String.format("Saldo insuficiente. Disponível: R$ %.2f", contaOrigem.getSaldo()));
                contaOrigem.debitar(request.getValor());
            }

            case TRANSFERENCIA, PIX -> {
                if (request.getNumeroContaDestino() == null)
                    throw new RegraDeNegocioException("Conta destino obrigatória");
                contaDestino = contaRepository.findByNumeroConta(request.getNumeroContaDestino())
                        .orElseThrow(() -> new RecursoNaoEncontradoException("Conta destino não encontrada"));
                if (contaOrigem.getId().equals(contaDestino.getId()))
                    throw new RegraDeNegocioException("Não é possível transferir para a própria conta");
                if (!contaOrigem.temSaldoSuficiente(request.getValor()))
                    throw new RegraDeNegocioException("Saldo insuficiente");
                contaOrigem.debitar(request.getValor());
                contaDestino.creditar(request.getValor());
                contaRepository.save(contaDestino);
            }
        }

        contaRepository.save(contaOrigem);

        Transacao t = Transacao.builder()
                .tipo(request.getTipo()).valor(request.getValor()).descricao(request.getDescricao())
                .contaOrigem(contaOrigem).contaDestino(contaDestino)
                .status(Transacao.StatusTransacao.CONCLUIDA).build();
        transacaoRepository.save(t);

        return TransacaoResponse.builder()
                .id(t.getId()).tipo(t.getTipo().name()).valor(t.getValor())
                .descricao(t.getDescricao()).status(t.getStatus().name())
                .contaOrigem(contaOrigem.getNumeroConta())
                .contaDestino(contaDestino != null ? contaDestino.getNumeroConta() : null)
                .saldoAposOperacao(contaOrigem.getSaldo()).realizadaEm(t.getRealizadaEm()).build();
    }

    public List<ExtratoItem> buscarExtrato(Long clienteId, Long contaId) {
        Conta conta = contaRepository.findById(contaId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Conta não encontrada"));
        if (!conta.getCliente().getId().equals(clienteId))
            throw new RegraDeNegocioException("Acesso negado");

        return transacaoRepository.findExtratoByContaId(contaId).stream()
                .map(t -> ExtratoItem.builder()
                        .id(t.getId()).tipo(t.getTipo().name()).valor(t.getValor())
                        .descricao(t.getDescricao()).status(t.getStatus().name())
                        .contaDestino(t.getContaDestino() != null ? t.getContaDestino().getNumeroConta() : null)
                        .realizadaEm(t.getRealizadaEm()).build())
                .collect(Collectors.toList());
    }
}
