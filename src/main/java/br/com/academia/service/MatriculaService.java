package br.com.academia.service;

import br.com.academia.entity.Matricula;
import br.com.academia.entity.Plano;
import br.com.academia.exception.ConflictException;
import br.com.academia.exception.NotFoundException;
import br.com.academia.repository.MatriculaRepository;
import br.com.academia.repository.AlunoRepository;
import br.com.academia.repository.PlanoRepository;
import br.com.academia.repository.ProfessorRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MatriculaService {

    private final MatriculaRepository matriculaRepository;
    private final AlunoRepository alunoRepository;
    private final PlanoRepository planoRepository;
    private final ProfessorRepository professorRepository;

    public MatriculaService(
            MatriculaRepository matriculaRepository,
            AlunoRepository alunoRepository,
            PlanoRepository planoRepository,
            ProfessorRepository professorRepository) {

        this.matriculaRepository = matriculaRepository;
        this.alunoRepository = alunoRepository;
        this.planoRepository = planoRepository;
        this.professorRepository = professorRepository;
    }

    public List<Matricula> listarTodas() {
        return matriculaRepository.findAll();
    }

    public Matricula buscarPorId(Long id) {
        return matriculaRepository.findById(id)
                .orElseThrow(() -> new NotFoundException(
                        "Matrícula não encontrada."));
    }

    public Matricula salvar(Matricula matricula) {
        validarRelacionamentos(matricula);

        if (Boolean.TRUE.equals(matricula.getAtiva())
                && matriculaRepository.existsByAlunoIdAndAtivaTrue(
                        matricula.getAluno().getId())) {
            throw new ConflictException(
                    "Este aluno já possui uma matrícula ativa.");
        }

        return matriculaRepository.save(matricula);
    }

    public Matricula atualizar(Long id, Matricula dados) {
        Matricula matricula = buscarPorId(id);

        validarRelacionamentos(dados);

        if (Boolean.TRUE.equals(dados.getAtiva())
                && matriculaRepository.existsByAlunoIdAndAtivaTrueAndIdNot(
                        dados.getAluno().getId(), id)) {
            throw new ConflictException(
                    "Este aluno já possui outra matrícula ativa.");
        }

        matricula.setAluno(dados.getAluno());
        matricula.setPlano(dados.getPlano());
        matricula.setProfessor(dados.getProfessor());
        matricula.setDataInicio(dados.getDataInicio());
        matricula.setDataFim(dados.getDataFim());
        matricula.setAtiva(dados.getAtiva());

        return matriculaRepository.save(matricula);
    }

    private void validarRelacionamentos(Matricula matricula) {

        if (!alunoRepository.existsById(matricula.getAluno().getId())) {
            throw new NotFoundException("Aluno não encontrado.");
        }

        Plano plano = planoRepository.findById(
                matricula.getPlano().getId())
                .orElseThrow(() -> new NotFoundException(
                        "Plano não encontrado."));

        if (!Boolean.TRUE.equals(plano.getAtivo())) {
            throw new ConflictException(
                    "Não é permitido realizar matrícula em um plano inativo.");
        }

        if (!professorRepository.existsById(
                matricula.getProfessor().getId())) {
            throw new NotFoundException("Professor não encontrado.");
        }
    }

    public void excluir(Long id) {
        Matricula matricula = buscarPorId(id);
        matriculaRepository.delete(matricula);
    }
}
