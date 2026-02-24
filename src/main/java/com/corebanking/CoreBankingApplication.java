package com.corebanking;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * CoreBankingApplication — Ponto de entrada da aplicação.
 *
 * @SpringBootApplication é um atalho para 3 anotações:
 *   @Configuration       → esta classe define configurações do Spring
 *   @EnableAutoConfiguration → Spring configura automaticamente os beans
 *   @ComponentScan       → Spring varre o pacote procurando classes anotadas
 *
 * Quando você roda "mvn spring-boot:run", o Spring chama este método main(),
 * que sobe o servidor Tomcat embutido na porta 8080.
 */
@SpringBootApplication
public class CoreBankingApplication {

    public static void main(String[] args) {
        SpringApplication.run(CoreBankingApplication.class, args);
        System.out.println("""
                
                ╔══════════════════════════════════════════════╗
                ║         COREBANKING API - ONLINE            ║
                ║                                              ║
                ║  Swagger:   http://localhost:8080/h2-console ║
                ║  H2 Console: http://localhost:8080/h2-console║
                ║                                              ║
                ║  POST /api/auth/register  → Criar conta      ║
                ║  POST /api/auth/login     → Fazer login      ║
                ║  POST /api/contas         → Abrir conta      ║
                ║  POST /api/transacoes     → Transação        ║
                ║  GET  /api/transacoes     → Extrato          ║
                ╚══════════════════════════════════════════════╝
                """);
    }
}
