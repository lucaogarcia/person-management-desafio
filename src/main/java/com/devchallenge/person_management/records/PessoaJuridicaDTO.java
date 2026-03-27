package com.devchallenge.person_management.records;

import com.devchallenge.person_management.domain.PessoaJuridica;
import com.devchallenge.person_management.util.CpfCnpjUtils;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import org.hibernate.validator.constraints.br.CNPJ;

import java.sql.Timestamp;
import java.util.List;
import java.util.UUID;

public record PessoaJuridicaDTO(
        UUID id,
        @NotBlank String razaoSocial,
        @NotBlank @CNPJ String cnpj,
        @NotBlank @Email String email,
        List<@Valid EnderecoDTO> enderecos,
        Timestamp createdAt,
        Timestamp updatedAt
) {
    public static PessoaJuridicaDTO fromEntity(PessoaJuridica pessoa) {
        return new PessoaJuridicaDTO(
                pessoa.getId(),
                pessoa.getRazaoSocial(),
                pessoa.getCnpj(),
                pessoa.getEmail(),
                pessoa.getEnderecos().stream().map(EnderecoDTO::fromEntity).toList(),
                pessoa.getCreatedAt(),
                pessoa.getUpdatedAt()
        );
    }

    public PessoaJuridica toEntity() {
        PessoaJuridica pessoa = new PessoaJuridica();
        pessoa.setRazaoSocial(razaoSocial);
        pessoa.setCnpj(CpfCnpjUtils.normalize(cnpj));
        pessoa.setEmail(email);
        return pessoa;
    }
}
