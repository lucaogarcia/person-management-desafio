package com.devchallenge.person_management;

import com.devchallenge.person_management.records.EnderecoDTO;
import com.devchallenge.person_management.records.PessoaFisicaDTO;
import com.devchallenge.person_management.records.PessoaFisicaPatchDTO;
import com.devchallenge.person_management.service.PessoaFisicaService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;
import java.util.UUID;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ApplicationIT
class PessoaFisicaIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private PessoaFisicaService service;

    @Test
    void deveCriarPessoaFisicaComSucesso() throws Exception {
        var dto = new PessoaFisicaDTO(null, "João Silva", "52998224725", "joao@email.com", List.of(), null, null);

        mockMvc.perform(post("/api/pessoas/fisicas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.nome").value("João Silva"))
                .andExpect(jsonPath("$.cpf").value("52998224725"))
                .andExpect(jsonPath("$.email").value("joao@email.com"))
                .andExpect(jsonPath("$.id").isNotEmpty());
    }

    @Test
    void deveRetornar400AoCriarComCpfDuplicado() throws Exception {
        service.create(new PessoaFisicaDTO(null, "João Silva", "52998224725", "joao@email.com", List.of(), null, null));

        mockMvc.perform(post("/api/pessoas/fisicas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new PessoaFisicaDTO(null, "João Silva", "52998224725", "joao@email.com", List.of(), null, null))))
                .andExpect(status().isBadRequest());
    }

    @Test
    void deveRetornar400AoCriarComDadosInvalidos() throws Exception {
        mockMvc.perform(post("/api/pessoas/fisicas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new PessoaFisicaDTO(null, "", "cpf-invalido", "nao-e-email", List.of(), null, null))))
                .andExpect(status().isBadRequest());
    }

    @Test
    void deveListarTodasAsPessoasFisicas() throws Exception {
        service.create(new PessoaFisicaDTO(null, "João", "52998224725", "joao@email.com", List.of(), null, null));
        service.create(new PessoaFisicaDTO(null, "Maria", "12345678909", "maria@email.com", List.of(), null, null));

        mockMvc.perform(get("/api/pessoas/fisicas"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content.length()").value(2))
                .andExpect(jsonPath("$.totalElements").value(2));
    }

    @Test
    void deveBuscarPessoaFisicaPorId() throws Exception {
        var criada = service.create(new PessoaFisicaDTO(null, "João", "52998224725", "joao@email.com", List.of(), null, null));

        mockMvc.perform(get("/api/pessoas/fisicas/{id}", criada.id()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(criada.id().toString()))
                .andExpect(jsonPath("$.nome").value("João"));
    }

    @Test
    void deveRetornar404AoBuscarIdInexistente() throws Exception {
        mockMvc.perform(get("/api/pessoas/fisicas/{id}", UUID.randomUUID()))
                .andExpect(status().isNotFound());
    }

    @Test
    void deveBuscarPessoaFisicaPorCpf() throws Exception {
        service.create(new PessoaFisicaDTO(null, "João", "52998224725", "joao@email.com", List.of(), null, null));

        mockMvc.perform(get("/api/pessoas/fisicas/cpf/{cpf}", "52998224725"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.cpf").value("52998224725"))
                .andExpect(jsonPath("$.nome").value("João"));
    }

    @Test
    void deveCriarPessoaFisicaComEndereco() throws Exception {
        var endereco = new EnderecoDTO(null, "Rua das Flores", "100", null, "Centro", "São Paulo", "SP", "01310-100");
        var dto = new PessoaFisicaDTO(null, "João", "52998224725", "joao@email.com", List.of(endereco), null, null);

        mockMvc.perform(post("/api/pessoas/fisicas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.enderecos.length()").value(1))
                .andExpect(jsonPath("$.enderecos[0].logradouro").value("Rua das Flores"))
                .andExpect(jsonPath("$.enderecos[0].cidade").value("São Paulo"));
    }

    @Test
    void deveAtualizarPessoaFisica() throws Exception {
        var criada = service.create(new PessoaFisicaDTO(null, "João", "52998224725", "joao@email.com", List.of(), null, null));
        var atualizado = new PessoaFisicaDTO(null, "João Atualizado", "52998224725", "joao.novo@email.com", List.of(), null, null);

        mockMvc.perform(put("/api/pessoas/fisicas/{id}", criada.id())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(atualizado)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("João Atualizado"))
                .andExpect(jsonPath("$.email").value("joao.novo@email.com"))
                .andExpect(jsonPath("$.cpf").value("52998224725"));
    }

    @Test
    void deveAtualizarParcialmentePessoaFisica() throws Exception {
        var criada = service.create(new PessoaFisicaDTO(null, "João", "52998224725", "joao@email.com", List.of(), null, null));
        var patch = new PessoaFisicaPatchDTO("João Parcial", null, null);

        mockMvc.perform(patch("/api/pessoas/fisicas/{id}", criada.id())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(patch)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("João Parcial"))
                .andExpect(jsonPath("$.email").value("joao@email.com"));
    }

    @Test
    void deveDeletarPessoaFisica() throws Exception {
        var criada = service.create(new PessoaFisicaDTO(null, "João", "52998224725", "joao@email.com", List.of(), null, null));

        mockMvc.perform(delete("/api/pessoas/fisicas/{id}", criada.id()))
                .andExpect(status().isNoContent());
    }

    @Test
    void deveRetornar404AoDeletarIdInexistente() throws Exception {
        mockMvc.perform(delete("/api/pessoas/fisicas/{id}", UUID.randomUUID()))
                .andExpect(status().isNotFound());
    }
}
