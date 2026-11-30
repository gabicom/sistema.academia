package br.com.academia.controller;

import br.com.academia.dto.MatriculaDTO;
import br.com.academia.entity.*;
import br.com.academia.service.MatriculaService;
import br.com.academia.service.AlunoService;
import br.com.academia.service.PlanoService;
import br.com.academia.service.ProfessorService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/matriculas")
public class MatriculaController {

    private final MatriculaService matriculaService;
    private final AlunoService alunoService;
    private final PlanoService planoService;
    private final ProfessorService professorService;

    public MatriculaController(
            MatriculaService matriculaService,
            AlunoService alunoService,
            PlanoService planoService,
            ProfessorService professorService) {

        this.matriculaService = matriculaService;
        this.alunoService = alunoService;
        this.planoService = planoService;
        this.professorService = professorService;
    }

    private MatriculaDTO converterParaDTO(Matricula matricula) {
        MatriculaDTO dto = new MatriculaDTO();
        dto.setId(matricula.getId());
        dto.setAlunoId(matricula.getAluno().getId());
        dto.setPlanoId(matricula.getPlano().getId());
        dto.setProfessorId(matricula.getProfessor().getId());
        dto.setDataInicio(matricula.getDataInicio());
        dto.setDataFim(matricula.getDataFim());
        dto.setAtiva(matricula.getAtiva());
        return dto;
    }

    private Matricula converterParaEntidade(MatriculaDTO dto) {
        Matricula matricula = new Matricula();

        matricula.setAluno(alunoService.buscarPorId(dto.getAlunoId()));
        matricula.setPlano(planoService.buscarPorId(dto.getPlanoId()));
        matricula.setProfessor(professorService.buscarPorId(dto.getProfessorId()));
        matricula.setDataInicio(dto.getDataInicio());
        matricula.setDataFim(dto.getDataFim());
        matricula.setAtiva(dto.getAtiva());

        return matricula;
    }

    @GetMapping
    public List<MatriculaDTO> listarTodas() {
        return matriculaService.listarTodas().stream()
                .map(this::converterParaDTO)
                .collect(Collectors.toList());
    }

    @GetMapping("/{id}")
    public MatriculaDTO buscarPorId(@PathVariable Long id) {
        return converterParaDTO(matriculaService.buscarPorId(id));
    }

    @PostMapping
    public ResponseEntity<MatriculaDTO> salvar(
            @Valid @RequestBody MatriculaDTO dto) {

        Matricula matricula = converterParaEntidade(dto);
        Matricula salva = matriculaService.salvar(matricula);

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(converterParaDTO(salva));
    }

    @PutMapping("/{id}")
    public MatriculaDTO atualizar(
            @PathVariable Long id,
            @Valid @RequestBody MatriculaDTO dto) {

        Matricula matricula = converterParaEntidade(dto);

        return converterParaDTO(
                matriculaService.atualizar(id, matricula));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> excluir(@PathVariable Long id) {
        matriculaService.excluir(id);
        return ResponseEntity.noContent().build();
    }
}
