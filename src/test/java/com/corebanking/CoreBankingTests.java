package com.corebanking;

import com.corebanking.model.Conta;
import com.corebanking.service.AuthService;
import com.corebanking.dto.DTOs.*;
import org.junit.jupiter.api.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Testes Unitários — JUnit 5
 *
 * Testes são fundamentais em banco porque um bug pode causar
 * perda financeira real. Todo método crítico deve ser testado.
 *
 * @SpringBootTest → sobe o contexto completo do Spring para teste
 * @TestMethodOrder → define a ordem de execução dos testes
 *
 * Padrão AAA (Arrange, Act, Assert):
 *   Arrange → prepara os dados
 *   Act     → executa a operação
 *   Assert  → verifica o resultado
 */
@SpringBootTest
@ActiveProfiles("test")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
public class CoreBankingTests {

    @Autowired
    private AuthService authService;

    // ── Testes de Modelo ────────────────────────────────────────

    @Test
    @Order(1)
    @DisplayName("Conta deve iniciar com saldo zero quando não informado")
    void deveCriarContaComSaldoZero() {
        // Arrange
        Conta conta = new Conta();
        conta.prePersist();

        // Assert
        assertEquals(BigDecimal.ZERO, conta.getSaldo(),
                "Saldo inicial deve ser ZERO");
        assertTrue(conta.isAtiva(),
                "Conta deve estar ativa ao ser criada");
    }

    @Test
    @Order(2)
    @DisplayName("Deve creditar valor corretamente")
    void deveCreditarValorCorretamente() {
        // Arrange
        Conta conta = new Conta();
        conta.prePersist();

        // Act
        conta.creditar(new BigDecimal("500.00"));
        conta.creditar(new BigDecimal("250.50"));

        // Assert
        assertEquals(new BigDecimal("750.50"), conta.getSaldo(),
                "Saldo deve ser 750.50 após créditos");
    }

    @Test
    @Order(3)
    @DisplayName("Deve debitar valor corretamente quando há saldo")
    void deveDebitarQuandoHaSaldo() {
        // Arrange
        Conta conta = new Conta();
        conta.prePersist();
        conta.creditar(new BigDecimal("1000.00"));

        // Act
        conta.debitar(new BigDecimal("300.00"));

        // Assert
        assertEquals(new BigDecimal("700.00"), conta.getSaldo(),
                "Saldo deve ser 700.00 após débito");
    }

    @Test
    @Order(4)
    @DisplayName("Deve lançar exceção ao tentar debitar mais do que o saldo")
    void deveLancarExcecaoComSaldoInsuficiente() {
        // Arrange
        Conta conta = new Conta();
        conta.prePersist();
        conta.creditar(new BigDecimal("100.00"));

        // Act & Assert
        IllegalStateException ex = assertThrows(
                IllegalStateException.class,
                () -> conta.debitar(new BigDecimal("500.00")),
                "Deveria lançar IllegalStateException para saldo insuficiente"
        );
        assertEquals("Saldo insuficiente", ex.getMessage());
    }

    @Test
    @Order(5)
    @DisplayName("Deve verificar saldo suficiente corretamente")
    void deveVerificarSaldoSuficiente() {
        // Arrange
        Conta conta = new Conta();
        conta.prePersist();
        conta.creditar(new BigDecimal("200.00"));

        // Assert
        assertTrue(conta.temSaldoSuficiente(new BigDecimal("200.00")),
                "Deve ter saldo para valor igual ao saldo");
        assertTrue(conta.temSaldoSuficiente(new BigDecimal("199.99")),
                "Deve ter saldo para valor menor que o saldo");
        assertFalse(conta.temSaldoSuficiente(new BigDecimal("200.01")),
                "Não deve ter saldo para valor maior que o saldo");
    }

    @Test
    @Order(6)
    @DisplayName("Registro deve falhar com email duplicado")
    void deveRejeitarEmailDuplicado() {
        // Arrange
        RegisterRequest request1 = new RegisterRequest();
        request1.setNome("João Silva");
        request1.setCpf("11111111111");
        request1.setEmail("joao@corebanking.com");
        request1.setSenha("senha123");

        RegisterRequest request2 = new RegisterRequest();
        request2.setNome("João Clone");
        request2.setCpf("22222222222");
        request2.setEmail("joao@corebanking.com"); // mesmo email
        request2.setSenha("outrasenha");

        // Act
        authService.registrar(request1);

        // Assert
        assertThrows(
                AuthService.RegraDeNegocioException.class,
                () -> authService.registrar(request2),
                "Deve rejeitar email duplicado"
        );
    }

    @Test
    @Order(7)
    @DisplayName("Login deve retornar token JWT válido")
    void deveRetornarTokenNoLogin() {
        // Arrange
        RegisterRequest register = new RegisterRequest();
        register.setNome("Maria Santos");
        register.setCpf("33333333333");
        register.setEmail("maria@corebanking.com");
        register.setSenha("minhasenha");
        authService.registrar(register);

        LoginRequest login = new LoginRequest();
        login.setEmail("maria@corebanking.com");
        login.setSenha("minhasenha");

        // Act
        AuthResponse response = authService.login(login);

        // Assert
        assertNotNull(response.getToken(),
                "Token não deve ser nulo");
        assertFalse(response.getToken().isEmpty(),
                "Token não deve ser vazio");
        assertEquals("Bearer", response.getTipo());
        assertEquals("Maria Santos", response.getNome());
    }
}
