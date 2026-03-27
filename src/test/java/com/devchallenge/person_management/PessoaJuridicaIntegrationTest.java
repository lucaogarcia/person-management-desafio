package com.devchallenge.person_management;

import com.devchallenge.person_management.records.EnderecoDTO;
import com.devchallenge.person_management.records.PessoaJuridicaDTO;
import com.devchallenge.person_management.records.PessoaJuridicaPatchDTO;
import com.devchallenge.person_management.service.PessoaJuridicaService;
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
class PessoaJuridicaIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private PessoaJuridicaService service;

    @Test
    void deveCriarPessoaJuridicaComSucesso() throws Exception {
        var dto = new PessoaJuridicaDTO(null, "Tech Solutions Ltda", "11222333000181", "contato@techsolutions.com.br", List.of(), null, null);

        mockMvc.perform(post("/api/pessoas/juridicas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.razaoSocial").value("Tech Solutions Ltda"))
                .andExpect(jsonPath("$.cnpj").value("11222333000181"))
                .andExpect(jsonPath("$.email").value("contato@techsolutions.com.br"))
                .andExpect(jsonPath("$.id").isNotEmpty());
    }

    @Test
    void deveRetornar400AoCriarComCnpjDuplicado() throws Exception {
        service.create(new PessoaJuridicaDTO(null, "Tech Solutions Ltda", "11222333000181", "ts@email.com", List.of(), null, null));

        mockMvc.perform(post("/api/pessoas/juridicas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new PessoaJuridicaDTO(null, "Tech Solutions Ltda", "11222333000181", "ts@email.com", List.of(), null, null))))
                .andExpect(status().isBadRequest());
    }

    @Test
    void deveRetornar400AoCriarComDadosInvalidos() throws Exception {
        mockMvc.perform(post("/api/pessoas/juridicas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(
                                new PessoaJuridicaDTO(null, "", "cnpj-invalido", "nao-e-email", List.of(), null, null))))
                .andExpect(status().isBadRequest());
    }

    @Test
    void deveListarTodasAsPessoasJuridicas() throws Exception {
        service.create(new PessoaJuridicaDTO(null, "Tech Solutions Ltda", "11222333000181", "ts@email.com", List.of(), null, null));
        service.create(new PessoaJuridicaDTO(null, "Comércio Global S.A.", "22333444000181", "cg@email.com", List.of(), null, null));

        mockMvc.perform(get("/api/pessoas/juridicas"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content.length()").value(2))
                .andExpect(jsonPath("$.totalElements").value(2));
    }

    @Test
    void deveBuscarPessoaJuridicaPorId() throws Exception {
        var criada = service.create(new PessoaJuridicaDTO(null, "Tech Solutions Ltda", "11222333000181", "ts@email.com", List.of(), null, null));

        mockMvc.perform(get("/api/pessoas/juridicas/{id}", criada.id()))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(criada.id().toString()))
                .andExpect(jsonPath("$.razaoSocial").value("Tech Solutions Ltda"));
    }

    @Test
    void deveRetornar404AoBuscarIdInexistente() throws Exception {
        mockMvc.perform(get("/api/pessoas/juridicas/{id}", UUID.randomUUID()))
                .andExpect(status().isNotFound());
    }

    @Test
    void deveBuscarPessoaJuridicaPorCnpj() throws Exception {
        service.create(new PessoaJuridicaDTO(null, "Tech Solutions Ltda", "11222333000181", "ts@email.com", List.of(), null, null));

        mockMvc.perform(get("/api/pessoas/juridicas/cnpj/{cnpj}", "11222333000181"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.cnpj").value("11222333000181"))
                .andExpect(jsonPath("$.razaoSocial").value("Tech Solutions Ltda"));
    }

    @Test
    void deveCriarPessoaJuridicaComEndereco() throws Exception {
        var endereco = new EnderecoDTO(null, "Av. Paulista", "1000", "Sala 5", "Bela Vista", "São Paulo", "SP", "01310-200");
        var dto = new PessoaJuridicaDTO(null, "Tech Solutions Ltda", "11222333000181", "ts@email.com", List.of(endereco), null, null);

        mockMvc.perform(post("/api/pessoas/juridicas")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(dto)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.enderecos.length()").value(1))
                .andExpect(jsonPath("$.enderecos[0].logradouro").value("Av. Paulista"))
                .andExpect(jsonPath("$.enderecos[0].cidade").value("São Paulo"));
    }

    @Test
    void deveAtualizarPessoaJuridica() throws Exception {
        var criada = service.create(new PessoaJuridicaDTO(null, "Tech Solutions Ltda", "11222333000181", "ts@email.com", List.of(), null, null));
        var atualizado = new PessoaJuridicaDTO(null, "Tech Solutions S.A.", "11222333000181", "novo@techsolutions.com.br", List.of(), null, null);

        mockMvc.perform(put("/api/pessoas/juridicas/{id}", criada.id())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(atualizado)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.razaoSocial").value("Tech Solutions S.A."))
                .andExpect(jsonPath("$.email").value("novo@techsolutions.com.br"))
                .andExpect(jsonPath("$.cnpj").value("11222333000181"));
    }

    @Test
    void deveAtualizarParcialmentePessoaJuridica() throws Exception {
        var criada = service.create(new PessoaJuridicaDTO(null, "Tech Solutions Ltda", "11222333000181", "ts@email.com", List.of(), null, null));
        var patch = new PessoaJuridicaPatchDTO("Tech Solutions Atualizada", null, null);

        mockMvc.perform(patch("/api/pessoas/juridicas/{id}", criada.id())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(patch)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.razaoSocial").value("Tech Solutions Atualizada"))
                .andExpect(jsonPath("$.email").value("ts@email.com"));
    }

    @Test
    void deveDeletarPessoaJuridica() throws Exception {
        var criada = service.create(new PessoaJuridicaDTO(null, "Tech Solutions Ltda", "11222333000181", "ts@email.com", List.of(), null, null));

        mockMvc.perform(delete("/api/pessoas/juridicas/{id}", criada.id()))
                .andExpect(status().isNoContent());
    }

    @Test
    void deveRetornar404AoDeletarIdInexistente() throws Exception {
        mockMvc.perform(delete("/api/pessoas/juridicas/{id}", UUID.randomUUID()))
                .andExpect(status().isNotFound());
    }
}
