package com.devchallenge.person_management.domain;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class PessoaJuridicaTest {

    @Test
    void getCpfCnpjDeveRetornarCnpj() {
        PessoaJuridica pessoa = new PessoaJuridica();
        pessoa.setCnpj("11222333000181");

        assertThat(pessoa.getCpfCnpj()).isEqualTo("11222333000181");
    }
}
