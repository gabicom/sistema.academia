package br.com.academia.repository;

import br.com.academia.entity.Matricula;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface MatriculaRepository extends JpaRepository<Matricula, Long> {

    boolean existsByAlunoIdAndAtivaTrue(Long alunoId);

    boolean existsByAlunoIdAndAtivaTrueAndIdNot(Long alunoId, Long id);
}
