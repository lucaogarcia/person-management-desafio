package com.devchallenge.person_management.service;

import com.devchallenge.person_management.domain.PessoaFisica;
import com.devchallenge.person_management.exception.DocumentoJaCadastradoException;
import com.devchallenge.person_management.exception.PessoaNaoEncontradaException;
import com.devchallenge.person_management.records.EnderecoDTO;
import com.devchallenge.person_management.records.PessoaFisicaDTO;
import com.devchallenge.person_management.repository.PessoaFisicaRepository;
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
class PessoaFisicaServiceTest {

    @Mock
    private PessoaFisicaRepository repository;

    @InjectMocks
    private PessoaFisicaService service;

    @Test
    void deveCriarComSucesso() {
        var dto = new PessoaFisicaDTO(null, "João Silva", "52998224725", "joao@email.com", List.of(), null, null);
        when(repository.existsByCpf("52998224725")).thenReturn(false);
        when(repository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        var result = service.create(dto);

        verify(repository).save(any(PessoaFisica.class));
        assertThat(result.nome()).isEqualTo("João Silva");
        assertThat(result.cpf()).isEqualTo("52998224725");
        assertThat(result.email()).isEqualTo("joao@email.com");
    }

    @Test
    void deveLancarExcecaoQuandoCpfDuplicado() {
        var dto = new PessoaFisicaDTO(null, "João Silva", "52998224725", "joao@email.com", List.of(), null, null);
        when(repository.existsByCpf("52998224725")).thenReturn(true);

        assertThatThrownBy(() -> service.create(dto))
                .isInstanceOf(DocumentoJaCadastradoException.class)
                .hasMessageContaining("52998224725");
    }

    @Test
    void deveCriarComEnderecos() {
        var endereco = new EnderecoDTO(null, "Rua das Flores", "10", null, "Centro", "São Paulo", "SP", "01310-100");
        var dto = new PessoaFisicaDTO(null, "João Silva", "52998224725", "joao@email.com", List.of(endereco), null, null);
        when(repository.existsByCpf("52998224725")).thenReturn(false);
        when(repository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        service.create(dto);

        ArgumentCaptor<PessoaFisica> captor = ArgumentCaptor.forClass(PessoaFisica.class);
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
