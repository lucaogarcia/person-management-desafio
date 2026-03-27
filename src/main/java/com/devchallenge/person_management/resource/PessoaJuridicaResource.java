package com.devchallenge.person_management.resource;

import com.devchallenge.person_management.records.PessoaJuridicaDTO;
import com.devchallenge.person_management.records.PessoaJuridicaPatchDTO;
import com.devchallenge.person_management.service.PessoaJuridicaService;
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
@RequestMapping("/api/pessoas/juridicas")
@RequiredArgsConstructor
@Tag(name = "Pessoas Jurídicas", description = "CRUD de pessoas jurídicas")
public class PessoaJuridicaResource {

    private final PessoaJuridicaService service;

    @PostMapping
    @Operation(summary = "Cadastrar pessoa jurídica")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Pessoa jurídica criada com sucesso"),
            @ApiResponse(responseCode = "400", description = "Dados inválidos ou CNPJ já cadastrado")
    })
    public ResponseEntity<PessoaJuridicaDTO> create(@Valid @RequestBody PessoaJuridicaDTO dto) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.create(dto));
    }

    @GetMapping
    @Operation(summary = "Listar pessoas jurídicas com paginação")
    @ApiResponse(responseCode = "200", description = "Página de pessoas jurídicas retornada com sucesso")
    public ResponseEntity<Page<PessoaJuridicaDTO>> findAll(
            @PageableDefault(size = 20, sort = "razaoSocial") Pageable pageable) {
        return ResponseEntity.ok(service.findAll(pageable));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Buscar pessoa jurídica por ID")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Pessoa jurídica encontrada"),
            @ApiResponse(responseCode = "404", description = "Pessoa jurídica não encontrada")
    })
    public ResponseEntity<PessoaJuridicaDTO> findById(
            @Parameter(description = "UUID da pessoa jurídica") @PathVariable UUID id) {
        return ResponseEntity.ok(service.findById(id));
    }

    @GetMapping("/cnpj/{cnpj}")
    @Operation(summary = "Buscar pessoa jurídica por CNPJ")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Pessoa jurídica encontrada"),
            @ApiResponse(responseCode = "404", description = "Pessoa jurídica não encontrada")
    })
    public ResponseEntity<PessoaJuridicaDTO> findByCnpj(
            @Parameter(description = "CNPJ da pessoa jurídica (somente dígitos)") @PathVariable String cnpj) {
        return ResponseEntity.ok(service.findByCnpj(cnpj));
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualizar pessoa jurídica por completo")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Pessoa jurídica atualizada com sucesso"),
            @ApiResponse(responseCode = "400", description = "Dados inválidos ou CNPJ já cadastrado"),
            @ApiResponse(responseCode = "404", description = "Pessoa jurídica não encontrada")
    })
    public ResponseEntity<PessoaJuridicaDTO> update(
            @Parameter(description = "UUID da pessoa jurídica") @PathVariable UUID id,
            @Valid @RequestBody PessoaJuridicaDTO dto) {
        return ResponseEntity.ok(service.update(id, dto));
    }

    @PatchMapping("/{id}")
    @Operation(summary = "Atualizar campos específicos da pessoa jurídica")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Pessoa jurídica atualizada com sucesso"),
            @ApiResponse(responseCode = "400", description = "Dados inválidos"),
            @ApiResponse(responseCode = "404", description = "Pessoa jurídica não encontrada")
    })
    public ResponseEntity<PessoaJuridicaDTO> patch(
            @Parameter(description = "UUID da pessoa jurídica") @PathVariable UUID id,
            @Valid @RequestBody PessoaJuridicaPatchDTO dto) {
        return ResponseEntity.ok(service.patch(id, dto));
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Remover pessoa jurídica por ID")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Pessoa jurídica removida com sucesso"),
            @ApiResponse(responseCode = "404", description = "Pessoa jurídica não encontrada")
    })
    public ResponseEntity<Void> delete(
            @Parameter(description = "UUID da pessoa jurídica") @PathVariable UUID id) {
        service.delete(id);
        return ResponseEntity.noContent().build();
    }
}
