package br.edu.ufersa.aps.adocao.repository;

import br.edu.ufersa.aps.adocao.domain.entity.Funcionario;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface FuncionarioRepository extends JpaRepository<Funcionario, Long> {
    Optional<Funcionario> findByEmailIgnoreCase(String email);
    Optional<Funcionario> findByMatriculaIgnoreCase(String matricula);

    // Métodos equivalentes ao diagrama CP02
    default Funcionario salvar(Funcionario funcionario) {
        return save(funcionario);
    }

    default Optional<Funcionario> buscarPorId(long id) {
        return findById(id);
    }

    default Optional<Funcionario> buscarPorEmail(String email) {
        return findByEmailIgnoreCase(email);
    }

    default java.util.List<Funcionario> listarTodos() {
        return findAll();
    }

    default void remover(long id) {
        deleteById(id);
    }
}
