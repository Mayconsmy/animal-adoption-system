package br.edu.ufersa.aps.adocao.service;

import br.edu.ufersa.aps.adocao.domain.entity.Acompanhamento;
import br.edu.ufersa.aps.adocao.domain.entity.Funcionario;
import br.edu.ufersa.aps.adocao.domain.entity.SolicitacaoAdocao;
import br.edu.ufersa.aps.adocao.domain.enums.StatusSolicitacao;
import br.edu.ufersa.aps.adocao.domain.exception.RegraNegocioException;
import br.edu.ufersa.aps.adocao.repository.AcompanhamentoRepository;
import br.edu.ufersa.aps.adocao.repository.FuncionarioRepository;
import br.edu.ufersa.aps.adocao.repository.SolicitacaoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AcompanhamentoService {

    private final AcompanhamentoRepository acompRepo;
    private final SolicitacaoRepository solicitacaoRepo;
    private final FuncionarioRepository funcionarioRepo;

    public AcompanhamentoService(AcompanhamentoRepository acompRepo,
                                 SolicitacaoRepository solicitacaoRepo,
                                 FuncionarioRepository funcionarioRepo) {
        this.acompRepo = acompRepo;
        this.solicitacaoRepo = solicitacaoRepo;
        this.funcionarioRepo = funcionarioRepo;
    }

    /**
     * CP02 / RF08 / RN08 - Registra acompanhamento pós-adoção apenas para adoções CONCLUIDAS.
     */
    @Transactional
    public Acompanhamento registrar(long solicitacaoId, long funcId, String condicao, String observacoes) {
        SolicitacaoAdocao solicitacao = solicitacaoRepo.findById(solicitacaoId)
                .orElseThrow(() -> new RegraNegocioException("RF08", "Solicitação de adoção não encontrada."));
        Funcionario func = funcionarioRepo.findById(funcId)
                .orElseThrow(() -> new RegraNegocioException("RF08", "Funcionário não encontrado."));

        if (solicitacao.getStatus() != StatusSolicitacao.CONCLUIDA) {
            throw new RegraNegocioException("RN08",
                    "Acompanhamento pós-adoção só pode ser registrado para adoções concluídas (status atual: " + solicitacao.getStatus() + " - RN08).");
        }
        if (condicao == null || condicao.trim().isEmpty()) {
            throw new RegraNegocioException("RF08", "A condição do animal deve ser informada no acompanhamento.");
        }

        Acompanhamento acompanhamento = new Acompanhamento(solicitacao, func, condicao.trim(), observacoes);
        return acompRepo.save(acompanhamento);
    }

    /**
     * CP02 / RF08 - Lista acompanhamentos vinculados a uma solicitação concluída.
     */
    public List<Acompanhamento> listarPorSolicitacao(long solicitacaoId) {
        return acompRepo.findBySolicitacaoIdOrderByDataRegistroDesc(solicitacaoId);
    }

    public List<Acompanhamento> listarTodos() {
        return acompRepo.findAll();
    }
}
