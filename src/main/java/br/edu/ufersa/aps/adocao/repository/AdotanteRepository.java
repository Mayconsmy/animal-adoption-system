package br.edu.ufersa.aps.adocao.repository;

import br.edu.ufersa.aps.adocao.domain.entity.Adotante;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface AdotanteRepository extends JpaRepository<Adotante, Long> {
    Optional<Adotante> findByEmailIgnoreCase(String email);
    Optional<Adotante> findByCpf(String cpf);
}
