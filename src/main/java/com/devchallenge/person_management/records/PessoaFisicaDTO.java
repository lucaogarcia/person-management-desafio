package com.devchallenge.person_management.records;

import com.devchallenge.person_management.domain.PessoaFisica;
import com.devchallenge.person_management.util.CpfCnpjUtils;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import org.hibernate.validator.constraints.br.CPF;

import java.sql.Timestamp;
import java.util.List;
import java.util.UUID;

public record PessoaFisicaDTO(
        UUID id,
        @NotBlank String nome,
        @NotBlank @CPF String cpf,
        @NotBlank @Email String email,
        List<@Valid EnderecoDTO> enderecos,
        Timestamp createdAt,
        Timestamp updatedAt
) {
    public static PessoaFisicaDTO fromEntity(PessoaFisica pessoa) {
        return new PessoaFisicaDTO(
                pessoa.getId(),
                pessoa.getNome(),
                pessoa.getCpf(),
                pessoa.getEmail(),
                pessoa.getEnderecos().stream().map(EnderecoDTO::fromEntity).toList(),
                pessoa.getCreatedAt(),
                pessoa.getUpdatedAt()
        );
    }

    public PessoaFisica toEntity() {
        PessoaFisica pessoa = new PessoaFisica();
        pessoa.setNome(nome);
        pessoa.setCpf(CpfCnpjUtils.normalize(cpf));
        pessoa.setEmail(email);
        return pessoa;
    }
}
