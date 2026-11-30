package br.com.academia.service;

import br.com.academia.entity.Plano;
import br.com.academia.exception.NotFoundException;
import br.com.academia.repository.PlanoRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PlanoService {

    private final PlanoRepository planoRepository;

    public PlanoService(PlanoRepository planoRepository) {
        this.planoRepository = planoRepository;
    }

    public List<Plano> listarTodos() {
        return planoRepository.findAll();
    }

    public Plano buscarPorId(Long id) {
        return planoRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Plano não encontrado."));
    }

    public Plano salvar(Plano plano) {
        return planoRepository.save(plano);
    }

    public Plano atualizar(Long id, Plano dados) {
        Plano plano = buscarPorId(id);

        plano.setNome(dados.getNome());
        plano.setDescricao(dados.getDescricao());
        plano.setValor(dados.getValor());
        plano.setDuracaoMeses(dados.getDuracaoMeses());
        plano.setAtivo(dados.getAtivo());

        return planoRepository.save(plano);
    }

    public void excluir(Long id) {
        Plano plano = buscarPorId(id);
        planoRepository.delete(plano);
    }
}
