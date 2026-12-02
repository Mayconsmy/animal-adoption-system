package br.edu.ufersa.aps.adocao.service;

import br.edu.ufersa.aps.adocao.domain.entity.Adotante;
import br.edu.ufersa.aps.adocao.domain.entity.Animal;
import br.edu.ufersa.aps.adocao.domain.entity.Funcionario;
import br.edu.ufersa.aps.adocao.domain.entity.SolicitacaoAdocao;
import br.edu.ufersa.aps.adocao.domain.enums.StatusSolicitacao;
import br.edu.ufersa.aps.adocao.domain.exception.RegraNegocioException;
import br.edu.ufersa.aps.adocao.repository.AdotanteRepository;
import br.edu.ufersa.aps.adocao.repository.AnimalRepository;
import br.edu.ufersa.aps.adocao.repository.FuncionarioRepository;
import br.edu.ufersa.aps.adocao.repository.SolicitacaoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class AdocaoService {

    private final SolicitacaoRepository solicitacaoRepo;
    private final AdotanteRepository adotanteRepo;
    private final AnimalRepository animalRepo;
    private final FuncionarioRepository funcionarioRepo;

    public AdocaoService(SolicitacaoRepository solicitacaoRepo,
                         AdotanteRepository adotanteRepo,
                         AnimalRepository animalRepo,
                         FuncionarioRepository funcionarioRepo) {
        this.solicitacaoRepo = solicitacaoRepo;
        this.adotanteRepo = adotanteRepo;
        this.animalRepo = animalRepo;
        this.funcionarioRepo = funcionarioRepo;
    }

    /**
     * CP02 / SD01 / RF04 - Solicitar adoção validando RN01, RN04 e RN06.
     */
    @Transactional
    public SolicitacaoAdocao solicitar(long adotanteId, long animalId) {
        Adotante adotanteObj = adotanteRepo.findById(adotanteId)
                .orElseThrow(() -> new RegraNegocioException("RF04", "Adotante não encontrado."));
        Animal animalObj = animalRepo.findById(animalId)
                .orElseThrow(() -> new RegraNegocioException("RF04", "Animal não encontrado."));

        // Mensagens 3 e 4 do SD01: ehMaiorDeIdade() -> RN04
        boolean maiorIdade = adotanteObj.ehMaiorDeIdade();
        if (!maiorIdade) {
            throw new RegraNegocioException("RN04",
                    "O adotante deve ser maior de 18 anos para solicitar adoção .");
        }

        // Mensagens 5 e 6 do SD01: possuiCadastroCompleto() -> RN04
        boolean cadastroCompleto = adotanteObj.possuiCadastroCompleto();
        if (!cadastroCompleto) {
            throw new RegraNegocioException("RN04",
                    "O adotante deve possuir cadastro completo (CPF, data de nascimento, telefone e endereço) antes de solicitar adoção .");
        }

        // Mensagens 7 e 8 do SD01: estaDisponivel() -> RN01
        boolean disponivel = animalObj.estaDisponivel();
        if (!disponivel) {
            throw new RegraNegocioException("RN01",
                    "O animal '" + animalObj.getNome() + "' não está disponível para adoção (status atual: " + animalObj.getStatus() + " - RN01).");
        }

        // Mensagens 9 e 10 do SD01: contarPendentesPorAdotante(adotanteId) -> RN06
        int qtdPendentes = solicitacaoRepo.contarPendentesPorAdotante(adotanteId);
        if (qtdPendentes >= 2) {
            throw new RegraNegocioException("RN06",
                    "O adotante já possui " + qtdPendentes + " solicitações pendentes. O limite máximo simultâneo é de 2 solicitações (RN06).");
        }

        // Mensagem 11 do SD01: salvar(novaSolicitacao)
        SolicitacaoAdocao novaSolicitacao = new SolicitacaoAdocao(adotanteObj, animalObj);
        return solicitacaoRepo.salvar(novaSolicitacao);
    }

    /**
     * CP02 / SD02 / RF05 - Coloca uma solicitação pendente no estado EM_ANALISE.
     */
    @Transactional
    public SolicitacaoAdocao iniciarAnalise(long solicitacaoId, long funcId) {
        SolicitacaoAdocao solicitacao = buscarSolicitacao(solicitacaoId);
        Funcionario func = buscarFuncionario(funcId);
        solicitacao.iniciarAnalise(func);
        return solicitacaoRepo.salvar(solicitacao);
    }

    /**
     * CP02 / SD02 / RF05 / RN02 / RN03 - Aprova a solicitação, reserva o animal e encerra as demais pendentes.
     */
    @Transactional
    public SolicitacaoAdocao aprovar(long solicitacaoId, long funcId) {
        SolicitacaoAdocao solicitacao = buscarSolicitacao(solicitacaoId);
        Funcionario func = buscarFuncionario(funcId);

        // SD02 mensagens 2 e 3: garante que entrou em análise
        solicitacao.iniciarAnalise(func);

        // SD02 mensagens 4, 5 e 6: aprovar(func) -> animal.reservar() -> animalRepo.salvar(animal) (RN02)
        solicitacao.aprovar(func);
        animalRepo.salvar(solicitacao.getAnimal());

        // SD02 mensagens 7, 8 e 9: buscarPendentesPorAnimal(animalId) e encerrarDemaisPendentes (RN03)
        List<SolicitacaoAdocao> outrasPendentes = solicitacaoRepo.buscarPendentesPorAnimal(solicitacao.getAnimal().getId());
        encerrarDemaisPendentes(outrasPendentes, solicitacao.getId(), func);

        // SD02 mensagem 10: salvar(solicitacao)
        return solicitacaoRepo.salvar(solicitacao);
    }

    private void encerrarDemaisPendentes(List<SolicitacaoAdocao> outrasPendentes, Long solicitacaoAprovadaId, Funcionario func) {
        for (SolicitacaoAdocao outra : outrasPendentes) {
            if (!outra.getId().equals(solicitacaoAprovadaId)) {
                outra.encerrarAutomaticamente(func);
                solicitacaoRepo.salvar(outra);
            }
        }
    }

    /**
     * CP02 / SD02 / RF05 / RN05 - Rejeita a solicitação exigindo justificativa obrigatória.
     */
    @Transactional
    public SolicitacaoAdocao rejeitar(long solicitacaoId, long funcId, String justificativa) {
        SolicitacaoAdocao solicitacao = buscarSolicitacao(solicitacaoId);
        Funcionario func = buscarFuncionario(funcId);

        solicitacao.iniciarAnalise(func);
        solicitacao.rejeitar(func, justificativa);
        return solicitacaoRepo.salvar(solicitacao);
    }

    /**
     * CP02 / RF07 / RN02 - Cancela uma solicitação pelo adotante; se estava aprovada, libera o animal.
     */
    @Transactional
    public void cancelar(long solicitacaoId, long adotanteId) {
        SolicitacaoAdocao solicitacao = buscarSolicitacao(solicitacaoId);
        if (!solicitacao.getAdotante().getId().equals(adotanteId)) {
            throw new RegraNegocioException("RF07", "Apenas o próprio adotante titular pode cancelar esta solicitação.");
        }
        solicitacao.cancelar();
        animalRepo.salvar(solicitacao.getAnimal());
        solicitacaoRepo.salvar(solicitacao);
    }

    /**
     * CP02 / RF06 / RN02 - Conclui uma adoção aprovada, marcando o animal como ADOTADO.
     */
    @Transactional
    public SolicitacaoAdocao concluir(long solicitacaoId, long funcId) {
        SolicitacaoAdocao solicitacao = buscarSolicitacao(solicitacaoId);
        Funcionario func = buscarFuncionario(funcId);
        if (solicitacao.getAnalista() == null) {
            solicitacao.setAnalista(func);
        }
        solicitacao.concluir();
        animalRepo.salvar(solicitacao.getAnimal());
        return solicitacaoRepo.salvar(solicitacao);
    }

    /**
     * CP02 / RF10 - Lista solicitações de um adotante específico.
     */
    public List<SolicitacaoAdocao> listarPorAdotante(long adotanteId) {
        return solicitacaoRepo.findByAdotanteIdOrderByDataSolicitacaoDesc(adotanteId);
    }

    public List<SolicitacaoAdocao> listarTodas() {
        return solicitacaoRepo.findAll();
    }

    /**
     * RF02 / RN09 - Remove um adotante do sistema (exclusivo de ADMINISTRADOR).
     * Bloqueia remoção se o adotante possuir adoção APROVADA ou CONCLUIDA para preservar o histórico.
     */
    @Transactional
    public void removerAdotante(long adminId, long adotanteId) {
        Funcionario admin = funcionarioRepo.findById(adminId)
                .orElseThrow(() -> new RegraNegocioException("RN09", "Usuário executor não encontrado."));
        if (!admin.isAdministrador()) {
            throw new RegraNegocioException("RN09", "Apenas usuários com perfil ADMINISTRADOR podem remover adotantes.");
        }
        Adotante adotante = adotanteRepo.findById(adotanteId)
                .orElseThrow(() -> new RegraNegocioException("RF02", "Adotante não encontrado (ID: " + adotanteId + ")."));

        List<SolicitacaoAdocao> solicitacoes = solicitacaoRepo.findByAdotanteIdOrderByDataSolicitacaoDesc(adotanteId);
        boolean possuiAdocaoEfetiva = solicitacoes.stream()
                .anyMatch(s -> s.getStatus() == StatusSolicitacao.APROVADA || s.getStatus() == StatusSolicitacao.CONCLUIDA);
        if (possuiAdocaoEfetiva) {
            throw new RegraNegocioException("RN09",
                    "Não é possível remover o adotante '" + adotante.getNome()
                            + "' pois ele possui adoção aprovada ou concluída vinculada ao histórico.");
        }
        if (!solicitacoes.isEmpty()) {
            solicitacaoRepo.deleteAll(solicitacoes);
            solicitacaoRepo.flush();
        }
        adotanteRepo.delete(adotante);
    }

    public SolicitacaoAdocao buscarSolicitacao(long solicitacaoId) {
        return solicitacaoRepo.findById(solicitacaoId)
                .orElseThrow(() -> new RegraNegocioException("RF05", "Solicitação de adoção não encontrada (ID: " + solicitacaoId + ")."));
    }

    private Funcionario buscarFuncionario(long funcId) {
        return funcionarioRepo.findById(funcId)
                .orElseThrow(() -> new RegraNegocioException("RF05", "Funcionário não encontrado (ID: " + funcId + ")."));
    }
}
