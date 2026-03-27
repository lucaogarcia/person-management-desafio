package com.devchallenge.person_management.domain;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class PessoaFisicaTest {

    @Test
    void getCpfCnpjDeveRetornarCpf() {
        PessoaFisica pessoa = new PessoaFisica();
        pessoa.setCpf("52998224725");

        assertThat(pessoa.getCpfCnpj()).isEqualTo("52998224725");
    }
}
