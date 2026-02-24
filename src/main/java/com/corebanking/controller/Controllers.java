package com.corebanking.controller;

import com.corebanking.dto.DTOs.*;
import com.corebanking.model.Cliente;
import com.corebanking.service.AuthService;
import com.corebanking.service.Services.*;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

// ── AuthController ──────────────────────────────────────────
@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final AuthService authService;

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public AuthResponse registrar(@Valid @RequestBody RegisterRequest request) {
        return authService.registrar(request);
    }

    @PostMapping("/login")
    public AuthResponse login(@Valid @RequestBody LoginRequest request) {
        return authService.login(request);
    }

    @GetMapping("/health")
    public Map<String, String> health() {
        return Map.of("status", "UP", "servico", "CoreBanking API", "versao", "1.0.0");
    }
}

// ── ContaController ─────────────────────────────────────────
@RestController
@RequestMapping("/api/contas")
@RequiredArgsConstructor
class ContaController {

    private final ContaService contaService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ContaResponse abrirConta(@AuthenticationPrincipal Cliente cliente,
                                    @Valid @RequestBody AbrirContaRequest request) {
        return contaService.abrirConta(cliente.getId(), request);
    }

    @GetMapping
    public List<ContaResponse> listarContas(@AuthenticationPrincipal Cliente cliente) {
        return contaService.listarContas(cliente.getId());
    }

    @GetMapping("/{id}")
    public ContaResponse buscarConta(@AuthenticationPrincipal Cliente cliente,
                                     @PathVariable Long id) {
        return contaService.buscarConta(cliente.getId(), id);
    }
}

// ── TransacaoController ─────────────────────────────────────
@RestController
@RequestMapping("/api/contas/{contaId}/transacoes")
@RequiredArgsConstructor
class TransacaoController {

    private final TransacaoService transacaoService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TransacaoResponse realizarOperacao(@AuthenticationPrincipal Cliente cliente,
                                              @PathVariable Long contaId,
                                              @Valid @RequestBody TransacaoRequest request) {
        return transacaoService.realizarOperacao(cliente.getId(), contaId, request);
    }

    @GetMapping
    public List<ExtratoItem> extrato(@AuthenticationPrincipal Cliente cliente,
                                     @PathVariable Long contaId) {
        return transacaoService.buscarExtrato(cliente.getId(), contaId);
    }
}
