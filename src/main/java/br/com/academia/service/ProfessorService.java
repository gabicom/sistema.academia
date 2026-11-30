package br.com.academia.service;

import br.com.academia.entity.Professor;
import br.com.academia.exception.ConflictException;
import br.com.academia.exception.NotFoundException;
import br.com.academia.repository.ProfessorRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ProfessorService {

    private final ProfessorRepository professorRepository;

    public ProfessorService(ProfessorRepository professorRepository) {
        this.professorRepository = professorRepository;
    }

    public List<Professor> listarTodos() {
        return professorRepository.findAll();
    }

    public Professor buscarPorId(Long id) {
        return professorRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Professor não encontrado."));
    }

    public Professor salvar(Professor professor) {
        if (professorRepository.existsByEmail(professor.getEmail())) {
            throw new ConflictException("Este e-mail já está cadastrado.");
        }

        return professorRepository.save(professor);
    }

    public Professor atualizar(Long id, Professor dados) {
        Professor professor = buscarPorId(id);

        if (!professor.getEmail().equals(dados.getEmail())
                && professorRepository.existsByEmail(dados.getEmail())) {
            throw new ConflictException("Este e-mail já está cadastrado.");
        }

        professor.setNome(dados.getNome());
        professor.setEmail(dados.getEmail());
        professor.setTelefone(dados.getTelefone());
        professor.setEspecialidade(dados.getEspecialidade());
        professor.setSalario(dados.getSalario());

        return professorRepository.save(professor);
    }

    public void excluir(Long id) {
        Professor professor = buscarPorId(id);
        professorRepository.delete(professor);
    }
}
