package com.devchallenge.person_management.service;

import com.devchallenge.person_management.domain.PessoaJuridica;
import com.devchallenge.person_management.exception.DocumentoJaCadastradoException;
import com.devchallenge.person_management.exception.PessoaNaoEncontradaException;
import com.devchallenge.person_management.records.EnderecoDTO;
import com.devchallenge.person_management.records.PessoaJuridicaDTO;
import com.devchallenge.person_management.repository.PessoaJuridicaRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class PessoaJuridicaServiceTest {

    @Mock
    private PessoaJuridicaRepository repository;

    @InjectMocks
    private PessoaJuridicaService service;

    @Test
    void deveCriarComSucesso() {
        var dto = new PessoaJuridicaDTO(null, "Tech Solutions Ltda", "11222333000181", "ts@email.com", List.of(), null, null);
        when(repository.existsByCnpj("11222333000181")).thenReturn(false);
        when(repository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        var result = service.create(dto);

        verify(repository).save(any(PessoaJuridica.class));
        assertThat(result.razaoSocial()).isEqualTo("Tech Solutions Ltda");
        assertThat(result.cnpj()).isEqualTo("11222333000181");
        assertThat(result.email()).isEqualTo("ts@email.com");
    }

    @Test
    void deveLancarExcecaoQuandoCnpjDuplicado() {
        var dto = new PessoaJuridicaDTO(null, "Tech Solutions Ltda", "11222333000181", "ts@email.com", List.of(), null, null);
        when(repository.existsByCnpj("11222333000181")).thenReturn(true);

        assertThatThrownBy(() -> service.create(dto))
                .isInstanceOf(DocumentoJaCadastradoException.class)
                .hasMessageContaining("11222333000181");
    }

    @Test
    void deveCriarComEnderecos() {
        var endereco = new EnderecoDTO(null, "Av. Paulista", "1000", "Sala 5", "Bela Vista", "São Paulo", "SP", "01310-200");
        var dto = new PessoaJuridicaDTO(null, "Tech Solutions Ltda", "11222333000181", "ts@email.com", List.of(endereco), null, null);
        when(repository.existsByCnpj("11222333000181")).thenReturn(false);
        when(repository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        service.create(dto);

        ArgumentCaptor<PessoaJuridica> captor = ArgumentCaptor.forClass(PessoaJuridica.class);
        verify(repository).save(captor.capture());
        assertThat(captor.getValue().getEnderecos()).hasSize(1);
        assertThat(captor.getValue().getEnderecos().get(0).getPessoa()).isNotNull();
    }

    @Test
    void deveLancarExcecaoAoBuscarIdInexistente() {
        UUID id = UUID.randomUUID();
        when(repository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.findById(id))
                .isInstanceOf(PessoaNaoEncontradaException.class)
                .hasMessageContaining(id.toString());
    }

    @Test
    void deveLancarExcecaoAoDeletarIdInexistente() {
        UUID id = UUID.randomUUID();
        when(repository.existsById(id)).thenReturn(false);

        assertThatThrownBy(() -> service.delete(id))
                .isInstanceOf(PessoaNaoEncontradaException.class)
                .hasMessageContaining(id.toString());
    }
}
