package br.edu.ufersa.aps.adocao.repository;

import br.edu.ufersa.aps.adocao.domain.entity.Acompanhamento;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface AcompanhamentoRepository extends JpaRepository<Acompanhamento, Long> {

    List<Acompanhamento> findBySolicitacaoIdOrderByDataRegistroDesc(Long solicitacaoId);

    List<Acompanhamento> findAllByOrderByIdDesc();
}
