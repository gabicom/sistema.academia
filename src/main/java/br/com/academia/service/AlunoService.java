package br.com.academia.service;

import br.com.academia.entity.Aluno;
import br.com.academia.exception.ConflictException;
import br.com.academia.exception.NotFoundException;
import br.com.academia.repository.AlunoRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class AlunoService {

    private final AlunoRepository alunoRepository;

    public AlunoService(AlunoRepository alunoRepository) {
        this.alunoRepository = alunoRepository;
    }

    public List<Aluno> listarTodos() {
        return alunoRepository.findAll();
    }

    public Aluno buscarPorId(Long id) {
        return alunoRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Aluno não encontrado."));
    }

    public Aluno salvar(Aluno aluno) {
        if (alunoRepository.existsByEmail(aluno.getEmail())) {
            throw new ConflictException("Este e-mail já está cadastrado.");
        }

        return alunoRepository.save(aluno);
    }

    public Aluno atualizar(Long id, Aluno dados) {
        Aluno aluno = buscarPorId(id);

        if (!aluno.getEmail().equals(dados.getEmail())
                && alunoRepository.existsByEmail(dados.getEmail())) {
            throw new ConflictException("Este e-mail já está cadastrado.");
        }

        aluno.setNome(dados.getNome());
        aluno.setEmail(dados.getEmail());
        aluno.setTelefone(dados.getTelefone());
        aluno.setDataNascimento(dados.getDataNascimento());

        return alunoRepository.save(aluno);
    }

    public void excluir(Long id) {
        Aluno aluno = buscarPorId(id);
        alunoRepository.delete(aluno);
    }
}
