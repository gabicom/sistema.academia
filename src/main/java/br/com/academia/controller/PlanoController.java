package br.com.academia.controller;

import br.com.academia.dto.PlanoDTO;
import br.com.academia.entity.Plano;
import br.com.academia.service.PlanoService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/planos")
public class PlanoController {

    private final PlanoService planoService;

    public PlanoController(PlanoService planoService) {
        this.planoService = planoService;
    }

    private PlanoDTO converterParaDTO(Plano plano) {
        PlanoDTO dto = new PlanoDTO();
        dto.setId(plano.getId());
        dto.setNome(plano.getNome());
        dto.setDescricao(plano.getDescricao());
        dto.setValor(plano.getValor());
        dto.setDuracaoMeses(plano.getDuracaoMeses());
        dto.setAtivo(plano.getAtivo());
        return dto;
    }

    private Plano converterParaEntidade(PlanoDTO dto) {
        Plano plano = new Plano();
        plano.setNome(dto.getNome());
        plano.setDescricao(dto.getDescricao());
        plano.setValor(dto.getValor());
        plano.setDuracaoMeses(dto.getDuracaoMeses());
        plano.setAtivo(dto.getAtivo());
        return plano;
    }

    @GetMapping
    public List<PlanoDTO> listarTodos() {
        return planoService.listarTodos().stream()
                .map(this::converterParaDTO)
                .collect(Collectors.toList());
    }

    @GetMapping("/{id}")
    public PlanoDTO buscarPorId(@PathVariable Long id) {
        return converterParaDTO(planoService.buscarPorId(id));
    }

    @PostMapping
    public ResponseEntity<PlanoDTO> salvar(
            @Valid @RequestBody PlanoDTO dto) {

        Plano plano = converterParaEntidade(dto);
        Plano salvo = planoService.salvar(plano);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(converterParaDTO(salvo));
    }

    @PutMapping("/{id}")
    public PlanoDTO atualizar(
            @PathVariable Long id,
            @Valid @RequestBody PlanoDTO dto) {

        Plano plano = converterParaEntidade(dto);

        return converterParaDTO(planoService.atualizar(id, plano));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        planoService.excluir(id);
        return ResponseEntity.noContent().build();
    }
}
