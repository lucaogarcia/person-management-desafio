package com.devchallenge.person_management.resource;

import com.devchallenge.person_management.records.PessoaFisicaDTO;
import com.devchallenge.person_management.records.PessoaFisicaPatchDTO;
import com.devchallenge.person_management.service.PessoaFisicaService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/pessoas/fisicas")
@RequiredArgsConstructor
@Tag(name = "Pessoas Físicas", description = "CRUD de pessoas físicas")
public class PessoaFisicaResource {

    private final PessoaFisicaService service;

    @PostMapping
    @Operation(summary = "Cadastrar pessoa física")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Pessoa física criada com sucesso"),
            @ApiResponse(responseCode = "400", description = "Dados inválidos ou CPF já cadastrado")
    })
    public ResponseEntity<PessoaFisicaDTO> create(@Valid @RequestBody PessoaFisicaDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(dto));
    }

    @GetMapping
    @Operation(summary = "Listar pessoas físicas com paginação")
    @ApiResponse(responseCode = "200", description = "Página de pessoas físicas retornada com sucesso")
    public ResponseEntity<Page<PessoaFisicaDTO>> findAll(
            @PageableDefault(size = 20, sort = "nome") Pageable pageable) {
        return ResponseEntity.ok(service.findAll(pageable));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar pessoa física por ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Pessoa física encontrada"),
            @ApiResponse(responseCode = "404", description = "Pessoa física não encontrada")
    })
    public ResponseEntity<PessoaFisicaDTO> findById(
            @Parameter(description = "UUID da pessoa física") @PathVariable UUID id) {
        return ResponseEntity.ok(service.findById(id));
    }

    @GetMapping("/cpf/{cpf}")
    @Operation(summary = "Buscar pessoa física por CPF")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Pessoa física encontrada"),
            @ApiResponse(responseCode = "404", description = "Pessoa física não encontrada")
    })
    public ResponseEntity<PessoaFisicaDTO> findByCpf(
            @Parameter(description = "CPF da pessoa física (somente dígitos)") @PathVariable String cpf) {
        return ResponseEntity.ok(service.findByCpf(cpf));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualizar pessoa física por completo")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Pessoa física atualizada com sucesso"),
            @ApiResponse(responseCode = "400", description = "Dados inválidos ou CPF já cadastrado"),
            @ApiResponse(responseCode = "404", description = "Pessoa física não encontrada")
    })
    public ResponseEntity<PessoaFisicaDTO> update(
            @Parameter(description = "UUID da pessoa física") @PathVariable UUID id,
            @Valid @RequestBody PessoaFisicaDTO dto) {
        return ResponseEntity.ok(service.update(id, dto));
    }

    @PatchMapping("/{id}")
    @Operation(summary = "Atualizar campos específicos da pessoa física")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Pessoa física atualizada com sucesso"),
            @ApiResponse(responseCode = "400", description = "Dados inválidos"),
            @ApiResponse(responseCode = "404", description = "Pessoa física não encontrada")
    })
    public ResponseEntity<PessoaFisicaDTO> patch(
            @Parameter(description = "UUID da pessoa física") @PathVariable UUID id,
            @Valid @RequestBody PessoaFisicaPatchDTO dto) {
        return ResponseEntity.ok(service.patch(id, dto));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Remover pessoa física por ID")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Pessoa física removida com sucesso"),
            @ApiResponse(responseCode = "404", description = "Pessoa física não encontrada")
    })
    public ResponseEntity<Void> delete(
            @Parameter(description = "UUID da pessoa física") @PathVariable UUID id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
