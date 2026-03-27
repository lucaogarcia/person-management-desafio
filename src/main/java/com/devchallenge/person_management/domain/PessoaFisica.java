package com.devchallenge.person_management.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.validator.constraints.br.CPF;

@Entity
@Table(name = "pessoa_fisica")
@Getter @Setter
public class PessoaFisica extends Pessoa {

    @CPF
    @Column(unique = true, nullable = false)
    private String cpf;

    @Column(nullable = false)
    private String nome;

    @Override
    public String getCpfCnpj() {
        return cpf;
    }
}
