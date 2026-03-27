package com.devchallenge.person_management.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.Setter;
import org.hibernate.validator.constraints.br.CNPJ;

@Entity
@Table(name = "pessoa_juridica")
@Getter @Setter
public class PessoaJuridica extends Pessoa {

    @CNPJ
    @Column(unique = true, nullable = false)
    private String cnpj;

    @Column(nullable = false)
    private String razaoSocial;

    @Override
    public String getCpfCnpj() {
        return cnpj;
    }
}
