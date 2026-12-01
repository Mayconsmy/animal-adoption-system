package br.edu.ufersa.aps.adocao.repository;

import br.edu.ufersa.aps.adocao.domain.entity.SolicitacaoAdocao;
import br.edu.ufersa.aps.adocao.domain.enums.StatusSolicitacao;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface SolicitacaoRepository extends JpaRepository<SolicitacaoAdocao, Long> {

    List<SolicitacaoAdocao> findByAdotanteIdOrderByDataSolicitacaoDesc(Long adotanteId);

    List<SolicitacaoAdocao> findByAnimalIdOrderByDataSolicitacaoDesc(Long animalId);

    List<SolicitacaoAdocao> findByStatusOrderByDataSolicitacaoDesc(StatusSolicitacao status);

    /**
     * SD01 / RN06 - Conta solicitações em aberto (PENDENTE ou EM_ANALISE) do adotante.
     */
    @Query("SELECT COUNT(s) FROM SolicitacaoAdocao s WHERE s.adotante.id = :adotanteId AND s.status IN ('PENDENTE', 'EM_ANALISE')")
    int contarPendentesPorAdotante(@Param("adotanteId") long adotanteId);

    /**
     * SD02 / RN03 - Busca solicitações pendentes (PENDENTE ou EM_ANALISE) para um mesmo animal.
     */
    @Query("SELECT s FROM SolicitacaoAdocao s WHERE s.animal.id = :animalId AND s.status IN ('PENDENTE', 'EM_ANALISE')")
    List<SolicitacaoAdocao> buscarPendentesPorAnimal(@Param("animalId") long animalId);

    default SolicitacaoAdocao salvar(SolicitacaoAdocao solicitacao) {
        return save(solicitacao);
    }
}
