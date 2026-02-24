# 🏦 CoreBanking API

> API REST de operações bancárias construída com **Java 17 + Spring Boot 3 + JWT**
> Projeto de portfólio para vagas de Backend Java no setor financeiro.

---

## 🚀 O que esta API faz

- ✅ Cadastro e autenticação de clientes com JWT
- ✅ Abertura de contas corrente e poupança
- ✅ Depósito, saque, transferência e PIX entre contas
- ✅ Extrato completo de transações
- ✅ Validação de dados e tratamento de erros profissional
- ✅ Testes unitários com JUnit 5

---

## 🛠️ Tecnologias

| Tecnologia | Versão | Para que serve |
|---|---|---|
| Java | 17 | Linguagem principal |
| Spring Boot | 3.2 | Framework web |
| Spring Security | 6 | Autenticação e autorização |
| Spring Data JPA | 3.2 | Acesso ao banco de dados |
| JWT (jjwt) | 0.11.5 | Tokens de autenticação |
| H2 Database | — | Banco em memória (dev/testes) |
| Lombok | — | Reduz código repetitivo |
| JUnit 5 | — | Testes unitários |
| Maven | 3.9+ | Gerenciador de dependências |

---

## ⚙️ Instalação

### 1. Instalar o Java 17
- **Windows/Mac/Linux:** https://adoptium.net → baixe Temurin 17 (LTS)
- Confirme: `java -version`

### 2. Instalar o Maven
- **Windows/Mac/Linux:** https://maven.apache.org/download.cgi
- Confirme: `mvn -version`

### 3. IDE recomendada: IntelliJ IDEA Community (gratuita)
- https://www.jetbrains.com/idea/download

---

## ▶️ Como Rodar

```bash
# Clone o projeto
git clone https://github.com/seu-usuario/corebanking-api.git
cd corebanking-api

# Compile e rode
mvn spring-boot:run
```

API disponível em: `http://localhost:8080`

---

## 📡 Endpoints

### Públicos (sem token)
```
POST /api/auth/register   → Cadastrar cliente
POST /api/auth/login      → Login e obter token JWT
GET  /api/auth/health     → Status da API
```

### Autenticados (enviar: Authorization: Bearer <token>)
```
POST /api/contas                        → Abrir conta
GET  /api/contas                        → Listar contas
GET  /api/contas/{id}                   → Detalhes da conta
POST /api/contas/{id}/transacoes        → Depósito/Saque/PIX/Transferência
GET  /api/contas/{id}/transacoes        → Extrato
```

---

## 🧪 Testando com Postman

### 1 — Cadastrar
```
POST http://localhost:8080/api/auth/register
{
    "nome": "João Silva",
    "cpf": "12345678901",
    "email": "joao@email.com",
    "senha": "minhasenha123"
}
```

### 2 — Login (copie o token da resposta)
```
POST http://localhost:8080/api/auth/login
{
    "email": "joao@email.com",
    "senha": "minhasenha123"
}
```

### 3 — Abrir conta (Authorization: Bearer <token>)
```
POST http://localhost:8080/api/contas
{
    "tipo": "CORRENTE",
    "depositoInicial": 1000.00
}
```

### 4 — Depositar
```
POST http://localhost:8080/api/contas/1/transacoes
{
    "tipo": "DEPOSITO",
    "valor": 500.00,
    "descricao": "Salário"
}
```

### 5 — Transferir
```
POST http://localhost:8080/api/contas/1/transacoes
{
    "tipo": "TRANSFERENCIA",
    "valor": 200.00,
    "numeroContaDestino": "0001-XXXXX"
}
```

### 6 — Extrato
```
GET http://localhost:8080/api/contas/1/transacoes
```

---

## 🗄️ Console H2 (ver banco de dados)
Acesse: http://localhost:8080/h2-console
- JDBC URL: `jdbc:h2:mem:corebanking`
- User: `sa` | Password: (vazio)

---

## 🧪 Rodar Testes
```bash
mvn test
```

---

## 🏗️ Arquitetura
```
Controller → Service → Repository → Banco H2
   (HTTP)    (Regras)   (Dados)
```

*⭐ Deixe uma estrela se este projeto te ajudou!*
