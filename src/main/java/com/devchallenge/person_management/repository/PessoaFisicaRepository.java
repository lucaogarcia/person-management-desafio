package com.devchallenge.person_management.repository;

import com.devchallenge.person_management.domain.PessoaFisica;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface PessoaFisicaRepository extends JpaRepository<PessoaFisica, UUID> {
    boolean existsByCpf(String cpf);
    Optional<PessoaFisica> findByCpf(String cpf);
}
