package br.com.academia.controller;

import br.com.academia.dto.ProfessorDTO;
import br.com.academia.entity.Professor;
import br.com.academia.service.ProfessorService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/professores")
public class ProfessorController {

    private final ProfessorService professorService;

    public ProfessorController(ProfessorService professorService) {
        this.professorService = professorService;
    }

    private ProfessorDTO converterParaDTO(Professor professor) {
        ProfessorDTO dto = new ProfessorDTO();
        dto.setId(professor.getId());
        dto.setNome(professor.getNome());
        dto.setEmail(professor.getEmail());
        dto.setTelefone(professor.getTelefone());
        dto.setEspecialidade(professor.getEspecialidade());
        dto.setSalario(professor.getSalario());
        return dto;
    }

    private Professor converterParaEntidade(ProfessorDTO dto) {
        Professor professor = new Professor();
        professor.setNome(dto.getNome());
        professor.setEmail(dto.getEmail());
        professor.setTelefone(dto.getTelefone());
        professor.setEspecialidade(dto.getEspecialidade());
        professor.setSalario(dto.getSalario());
        return professor;
    }

    @GetMapping
    public List<ProfessorDTO> listarTodos() {
        return professorService.listarTodos().stream()
                .map(this::converterParaDTO)
                .collect(Collectors.toList());
    }

    @GetMapping("/{id}")
    public ProfessorDTO buscarPorId(@PathVariable Long id) {
        return converterParaDTO(professorService.buscarPorId(id));
    }

    @PostMapping
    public ResponseEntity<ProfessorDTO> salvar(
            @Valid @RequestBody ProfessorDTO dto) {

        Professor professor = converterParaEntidade(dto);
        Professor salvo = professorService.salvar(professor);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(converterParaDTO(salvo));
    }

    @PutMapping("/{id}")
    public ProfessorDTO atualizar(
            @PathVariable Long id,
            @Valid @RequestBody ProfessorDTO dto) {

        Professor professor = converterParaEntidade(dto);

        return converterParaDTO(
                professorService.atualizar(id, professor));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        professorService.excluir(id);
        return ResponseEntity.noContent().build();
    }
}
