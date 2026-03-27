package com.devchallenge.person_management.service;

import com.devchallenge.person_management.domain.PessoaJuridica;
import com.devchallenge.person_management.exception.DocumentoJaCadastradoException;
import com.devchallenge.person_management.exception.PessoaNaoEncontradaException;
import com.devchallenge.person_management.records.PessoaJuridicaDTO;
import com.devchallenge.person_management.records.PessoaJuridicaPatchDTO;
import com.devchallenge.person_management.repository.PessoaJuridicaRepository;
import com.devchallenge.person_management.util.CpfCnpjUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Objects;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PessoaJuridicaService {

    private final PessoaJuridicaRepository repository;

    @Transactional
    public PessoaJuridicaDTO create(PessoaJuridicaDTO dto) {
        String cnpj = CpfCnpjUtils.normalize(dto.cnpj());
        if (repository.existsByCnpj(cnpj)) {
            throw new DocumentoJaCadastradoException("CNPJ já cadastrado: " + cnpj);
        }
        PessoaJuridica pessoa = dto.toEntity();
        if (Objects.nonNull(dto.enderecos())) {
            dto.enderecos().forEach(enderecoDTO -> {
                var endereco = enderecoDTO.toEntity();
                endereco.setPessoa(pessoa);
                pessoa.getEnderecos().add(endereco);
            });
        }
        return PessoaJuridicaDTO.fromEntity(repository.save(pessoa));
    }

    @Transactional(readOnly = true)
    public Page<PessoaJuridicaDTO> findAll(Pageable pageable) {
        return repository.findAll(pageable).map(PessoaJuridicaDTO::fromEntity);
    }

    @Transactional(readOnly = true)
    public PessoaJuridicaDTO findById(UUID id) {
        return repository.findById(id)
                .map(PessoaJuridicaDTO::fromEntity)
                .orElseThrow(() -> new PessoaNaoEncontradaException("Pessoa jurídica não encontrada com ID: " + id));
    }

    @Transactional(readOnly = true)
    public PessoaJuridicaDTO findByCnpj(String cnpj) {
        String cnpjNorm = CpfCnpjUtils.normalize(cnpj);
        return repository.findByCnpj(cnpjNorm)
                .map(PessoaJuridicaDTO::fromEntity)
                .orElseThrow(() -> new PessoaNaoEncontradaException("Pessoa jurídica não encontrada com CNPJ: " + cnpjNorm));
    }

    @Transactional
    public PessoaJuridicaDTO update(UUID id, PessoaJuridicaDTO dto) {
        PessoaJuridica pessoa = repository.findById(id)
                .orElseThrow(() -> new PessoaNaoEncontradaException("Pessoa jurídica não encontrada com ID: " + id));

        String cnpjNorm = CpfCnpjUtils.normalize(dto.cnpj());
        if (!pessoa.getCnpj().equals(cnpjNorm) && repository.existsByCnpj(cnpjNorm)) {
            throw new DocumentoJaCadastradoException("CNPJ já cadastrado: " + cnpjNorm);
        }

        pessoa.setRazaoSocial(dto.razaoSocial());
        pessoa.setCnpj(cnpjNorm);
        pessoa.setEmail(dto.email());
        updateEnderecos(pessoa, dto);

        return PessoaJuridicaDTO.fromEntity(repository.save(pessoa));
    }

    @Transactional
    public PessoaJuridicaDTO patch(UUID id, PessoaJuridicaPatchDTO dto) {
        PessoaJuridica pessoa = repository.findById(id)
                .orElseThrow(() -> new PessoaNaoEncontradaException("Pessoa jurídica não encontrada com ID: " + id));

        if (dto.razaoSocial() != null) pessoa.setRazaoSocial(dto.razaoSocial());
        if (dto.email() != null) pessoa.setEmail(dto.email());
        if (dto.enderecos() != null) {
            pessoa.getEnderecos().clear();
            dto.enderecos().forEach(enderecoDTO -> {
                var endereco = enderecoDTO.toEntity();
                endereco.setPessoa(pessoa);
                pessoa.getEnderecos().add(endereco);
            });
        }

        return PessoaJuridicaDTO.fromEntity(repository.save(pessoa));
    }

    @Transactional
    public void delete(UUID id) {
        if (!repository.existsById(id)) {
            throw new PessoaNaoEncontradaException("Pessoa jurídica não encontrada com ID: " + id);
        }
        repository.deleteById(id);
    }

    private void updateEnderecos(PessoaJuridica pessoa, PessoaJuridicaDTO dto) {
        pessoa.getEnderecos().clear();
        if (Objects.nonNull(dto.enderecos())) {
            dto.enderecos().forEach(enderecoDTO -> {
                var endereco = enderecoDTO.toEntity();
                endereco.setPessoa(pessoa);
                pessoa.getEnderecos().add(endereco);
            });
        }
    }
}
