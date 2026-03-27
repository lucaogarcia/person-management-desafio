package com.devchallenge.person_management.service;

import com.devchallenge.person_management.domain.PessoaFisica;
import com.devchallenge.person_management.exception.DocumentoJaCadastradoException;
import com.devchallenge.person_management.exception.PessoaNaoEncontradaException;
import com.devchallenge.person_management.records.PessoaFisicaDTO;
import com.devchallenge.person_management.records.PessoaFisicaPatchDTO;
import com.devchallenge.person_management.repository.PessoaFisicaRepository;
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
public class PessoaFisicaService {

    private final PessoaFisicaRepository repository;

    @Transactional
    public PessoaFisicaDTO create(PessoaFisicaDTO dto) {
        String cpf = CpfCnpjUtils.normalize(dto.cpf());
        if (repository.existsByCpf(cpf)) {
            throw new DocumentoJaCadastradoException("CPF já cadastrado: " + cpf);
        }
        PessoaFisica pessoa = dto.toEntity();
        if (Objects.nonNull(dto.enderecos())) {
            dto.enderecos().forEach(enderecoDTO -> {
                var endereco = enderecoDTO.toEntity();
                endereco.setPessoa(pessoa);
                pessoa.getEnderecos().add(endereco);
            });
        }
        return PessoaFisicaDTO.fromEntity(repository.save(pessoa));
    }

    @Transactional(readOnly = true)
    public Page<PessoaFisicaDTO> findAll(Pageable pageable) {
        return repository.findAll(pageable).map(PessoaFisicaDTO::fromEntity);
    }

    @Transactional(readOnly = true)
    public PessoaFisicaDTO findById(UUID id) {
        return repository.findById(id)
                .map(PessoaFisicaDTO::fromEntity)
                .orElseThrow(() -> new PessoaNaoEncontradaException("Pessoa física não encontrada com ID: " + id));
    }

    @Transactional(readOnly = true)
    public PessoaFisicaDTO findByCpf(String cpf) {
        String cpfNorm = CpfCnpjUtils.normalize(cpf);
        return repository.findByCpf(cpfNorm)
                .map(PessoaFisicaDTO::fromEntity)
                .orElseThrow(() -> new PessoaNaoEncontradaException("Pessoa física não encontrada com CPF: " + cpfNorm));
    }

    @Transactional
    public PessoaFisicaDTO update(UUID id, PessoaFisicaDTO dto) {
        PessoaFisica pessoa = repository.findById(id)
                .orElseThrow(() -> new PessoaNaoEncontradaException("Pessoa física não encontrada com ID: " + id));

        String cpfNorm = CpfCnpjUtils.normalize(dto.cpf());
        if (!pessoa.getCpf().equals(cpfNorm) && repository.existsByCpf(cpfNorm)) {
            throw new DocumentoJaCadastradoException("CPF já cadastrado: " + cpfNorm);
        }

        pessoa.setNome(dto.nome());
        pessoa.setCpf(cpfNorm);
        pessoa.setEmail(dto.email());
        updateEnderecos(pessoa, dto);

        return PessoaFisicaDTO.fromEntity(repository.save(pessoa));
    }

    @Transactional
    public PessoaFisicaDTO patch(UUID id, PessoaFisicaPatchDTO dto) {
        PessoaFisica pessoa = repository.findById(id)
                .orElseThrow(() -> new PessoaNaoEncontradaException("Pessoa física não encontrada com ID: " + id));

        if (dto.nome() != null) pessoa.setNome(dto.nome());
        if (dto.email() != null) pessoa.setEmail(dto.email());
        if (dto.enderecos() != null) {
            pessoa.getEnderecos().clear();
            dto.enderecos().forEach(enderecoDTO -> {
                var endereco = enderecoDTO.toEntity();
                endereco.setPessoa(pessoa);
                pessoa.getEnderecos().add(endereco);
            });
        }

        return PessoaFisicaDTO.fromEntity(repository.save(pessoa));
    }

    @Transactional
    public void delete(UUID id) {
        if (!repository.existsById(id)) {
            throw new PessoaNaoEncontradaException("Pessoa física não encontrada com ID: " + id);
        }
        repository.deleteById(id);
    }

    private void updateEnderecos(PessoaFisica pessoa, PessoaFisicaDTO dto) {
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
