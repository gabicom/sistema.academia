package br.com.academia.controller;

import br.com.academia.dto.AlunoDTO;
import br.com.academia.entity.Aluno;
import br.com.academia.service.AlunoService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/alunos")
public class AlunoController {

    private final AlunoService alunoService;

    public AlunoController(AlunoService alunoService) {
        this.alunoService = alunoService;
    }

    private AlunoDTO converterParaDTO(Aluno aluno) {
        AlunoDTO dto = new AlunoDTO();
        dto.setId(aluno.getId());
        dto.setNome(aluno.getNome());
        dto.setEmail(aluno.getEmail());
        dto.setTelefone(aluno.getTelefone());
        dto.setDataNascimento(aluno.getDataNascimento());
        return dto;
    }

    private Aluno converterParaEntidade(AlunoDTO dto) {
        Aluno aluno = new Aluno();
        aluno.setNome(dto.getNome());
        aluno.setEmail(dto.getEmail());
        aluno.setTelefone(dto.getTelefone());
        aluno.setDataNascimento(dto.getDataNascimento());
        return aluno;
    }

    @GetMapping
    public List<AlunoDTO> listarTodos() {
        return alunoService.listarTodos().stream()
                .map(this::converterParaDTO)
                .collect(Collectors.toList());
    }

    @GetMapping("/{id}")
    public AlunoDTO buscarPorId(@PathVariable Long id) {
        return converterParaDTO(alunoService.buscarPorId(id));
    }

    @PostMapping
    public ResponseEntity<AlunoDTO> salvar(
            @Valid @RequestBody AlunoDTO dto) {

        Aluno aluno = converterParaEntidade(dto);
        Aluno salvo = alunoService.salvar(aluno);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(converterParaDTO(salvo));
    }

    @PutMapping("/{id}")
    public AlunoDTO atualizar(
            @PathVariable Long id,
            @Valid @RequestBody AlunoDTO dto) {

        Aluno aluno = converterParaEntidade(dto);

        return converterParaDTO(alunoService.atualizar(id, aluno));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        alunoService.excluir(id);
        return ResponseEntity.noContent().build();
    }
}
