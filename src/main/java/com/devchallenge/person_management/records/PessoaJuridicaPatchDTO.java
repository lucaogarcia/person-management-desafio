package com.devchallenge.person_management.records;

import jakarta.validation.Valid;

import java.util.List;

public record PessoaJuridicaPatchDTO(
        String razaoSocial,
        String email,
        List<@Valid EnderecoDTO> enderecos
) {}
