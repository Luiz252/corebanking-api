package com.corebanking.repository;

import com.corebanking.model.Cliente;
import com.corebanking.model.Conta;
import com.corebanking.model.Transacao;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ClienteRepository extends JpaRepository<Cliente, Long> {
    Optional<Cliente> findByEmail(String email);
    Optional<Cliente> findByCpf(String cpf);
    boolean existsByEmail(String email);
    boolean existsByCpf(String cpf);
}

@Repository
interface ContaRepository extends JpaRepository<Conta, Long> {
    Optional<Conta> findByNumeroConta(String numeroConta);
    List<Conta> findByClienteId(Long clienteId);
    boolean existsByNumeroConta(String numeroConta);

    @Query("SELECT c FROM Conta c WHERE c.cliente.id = :clienteId AND c.ativa = true")
    List<Conta> findContasAtivasByClienteId(@Param("clienteId") Long clienteId);
}

@Repository
interface TransacaoRepository extends JpaRepository<Transacao, Long> {
    @Query("""
            SELECT t FROM Transacao t
            WHERE t.contaOrigem.id = :contaId OR t.contaDestino.id = :contaId
            ORDER BY t.realizadaEm DESC
            """)
    List<Transacao> findExtratoByContaId(@Param("contaId") Long contaId);
}
