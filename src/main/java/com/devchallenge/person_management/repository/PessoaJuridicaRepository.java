package com.devchallenge.person_management.repository;

import com.devchallenge.person_management.domain.PessoaJuridica;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface PessoaJuridicaRepository extends JpaRepository<PessoaJuridica, UUID> {
    boolean existsByCnpj(String cnpj);
    Optional<PessoaJuridica> findByCnpj(String cnpj);
}
