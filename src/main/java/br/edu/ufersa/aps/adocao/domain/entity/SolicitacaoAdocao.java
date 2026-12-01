package br.edu.ufersa.aps.adocao.domain.entity;

import br.edu.ufersa.aps.adocao.domain.enums.StatusSolicitacao;
import br.edu.ufersa.aps.adocao.domain.exception.RegraNegocioException;
import jakarta.persistence.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "solicitacoes_adocao")
public class SolicitacaoAdocao {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private LocalDateTime dataSolicitacao;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatusSolicitacao status;

    @Column(length = 1000)
    private String justificativaRejeicao;

    private LocalDateTime dataAnalise;

    private LocalDateTime dataConclusao;

    @ManyToOne(optional = false)
    @JoinColumn(name = "adotante_id", nullable = false)
    private Adotante adotante;

    @ManyToOne(optional = false)
    @JoinColumn(name = "animal_id", nullable = false)
    private Animal animal;

    @ManyToOne
    @JoinColumn(name = "analista_id")
    private Funcionario analista;

    @OneToMany(mappedBy = "solicitacao", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<Acompanhamento> acompanhamentos = new ArrayList<>();

    public SolicitacaoAdocao() {
        this.dataSolicitacao = LocalDateTime.now();
        this.status = StatusSolicitacao.PENDENTE;
    }

    public SolicitacaoAdocao(Adotante adotante, Animal animal) {
        this.adotante = adotante;
        this.animal = animal;
        this.dataSolicitacao = LocalDateTime.now();
        this.status = StatusSolicitacao.PENDENTE;
    }

    /**
     * SM01 - Inicia a análise da solicitação (PENDENTE -> EM_ANALISE).
     */
    public void iniciarAnalise(Funcionario func) {
        if (func == null) {
            throw new RegraNegocioException("RF05", "Um funcionário responsável deve ser informado para iniciar a análise.");
        }
        if (this.status != StatusSolicitacao.PENDENTE && this.status != StatusSolicitacao.EM_ANALISE) {
            throw new RegraNegocioException("SM01",
                    "Apenas solicitações PENDENTES podem entrar em análise (status atual: " + this.status + ").");
        }
        this.analista = func;
        this.status = StatusSolicitacao.EM_ANALISE;
    }

    /**
     * RN01 / RN02 / SM01 - Aprova a solicitação (EM_ANALISE -> APROVADA) e reserva o animal.
     */
    public void aprovar(Funcionario func) {
        if (func == null) {
            throw new RegraNegocioException("RF05", "Um funcionário responsável deve ser informado para aprovar.");
        }
        if (this.status == StatusSolicitacao.PENDENTE) {
            iniciarAnalise(func);
        }
        if (this.status != StatusSolicitacao.EM_ANALISE) {
            throw new RegraNegocioException("SM01",
                    "A solicitação precisa estar EM_ANALISE para ser aprovada (status atual: " + this.status + ").");
        }
        if (this.animal == null || !this.animal.estaDisponivel()) {
            throw new RegraNegocioException("RN01",
                    "O animal solicitado não está disponível para aprovação.");
        }
        this.analista = func;
        this.dataAnalise = LocalDateTime.now();
        this.status = StatusSolicitacao.APROVADA;
        this.animal.reservar();
    }

    /**
     * RN05 / SM01 - Rejeita a solicitação com justificativa obrigatória (EM_ANALISE -> REJEITADA).
     */
    public void rejeitar(Funcionario func, String justificativa) {
        if (func == null) {
            throw new RegraNegocioException("RF05", "Um funcionário responsável deve ser informado para rejeitar.");
        }
        if (justificativa == null || justificativa.trim().isEmpty()) {
            throw new RegraNegocioException("RN05",
                    "A justificativa de rejeição é obrigatória (RN05).");
        }
        if (this.status == StatusSolicitacao.PENDENTE) {
            iniciarAnalise(func);
        }
        if (this.status != StatusSolicitacao.EM_ANALISE) {
            throw new RegraNegocioException("SM01",
                    "Apenas solicitações PENDENTES ou EM_ANALISE podem ser rejeitadas (status atual: " + this.status + ").");
        }
        this.analista = func;
        this.justificativaRejeicao = justificativa.trim();
        this.dataAnalise = LocalDateTime.now();
        this.status = StatusSolicitacao.REJEITADA;
    }

    /**
     * RN03 / SM01 - Encerramento automático quando outra solicitação para o mesmo animal é aprovada.
     */
    public void encerrarAutomaticamente(Funcionario func) {
        this.analista = func;
        this.justificativaRejeicao = "Encerrada automaticamente pois outra solicitação para este animal foi aprovada (RN03).";
        this.dataAnalise = LocalDateTime.now();
        this.status = StatusSolicitacao.REJEITADA;
    }

    /**
     * RF07 / RN02 / SM01 - Cancela a solicitação; se estava APROVADA, disponibiliza o animal novamente.
     */
    public void cancelar() {
        if (this.status == StatusSolicitacao.CONCLUIDA
                || this.status == StatusSolicitacao.REJEITADA
                || this.status == StatusSolicitacao.CANCELADA) {
            throw new RegraNegocioException("SM01",
                    "Não é possível cancelar uma solicitação no estado " + this.status + ".");
        }
        if (this.status == StatusSolicitacao.APROVADA && this.animal != null) {
            this.animal.disponibilizar();
        }
        this.status = StatusSolicitacao.CANCELADA;
    }

    /**
     * RF06 / RN02 / SM01 - Conclui a adoção (APROVADA -> CONCLUIDA) e marca o animal como ADOTADO.
     */
    public void concluir() {
        if (this.status != StatusSolicitacao.APROVADA) {
            throw new RegraNegocioException("SM01",
                    "Somente solicitações APROVADAS podem ser concluídas (status atual: " + this.status + ").");
        }
        if (this.animal != null) {
            this.animal.marcarAdotado();
        }
        this.dataConclusao = LocalDateTime.now();
        this.status = StatusSolicitacao.CONCLUIDA;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public LocalDateTime getDataSolicitacao() {
        return dataSolicitacao;
    }

    public void setDataSolicitacao(LocalDateTime dataSolicitacao) {
        this.dataSolicitacao = dataSolicitacao;
    }

    public StatusSolicitacao getStatus() {
        return status;
    }

    public void setStatus(StatusSolicitacao status) {
        this.status = status;
    }

    public String getJustificativaRejeicao() {
        return justificativaRejeicao;
    }

    public void setJustificativaRejeicao(String justificativaRejeicao) {
        this.justificativaRejeicao = justificativaRejeicao;
    }

    public LocalDateTime getDataAnalise() {
        return dataAnalise;
    }

    public void setDataAnalise(LocalDateTime dataAnalise) {
        this.dataAnalise = dataAnalise;
    }

    public LocalDateTime getDataConclusao() {
        return dataConclusao;
    }

    public void setDataConclusao(LocalDateTime dataConclusao) {
        this.dataConclusao = dataConclusao;
    }

    public Adotante getAdotante() {
        return adotante;
    }

    public void setAdotante(Adotante adotante) {
        this.adotante = adotante;
    }

    public Animal getAnimal() {
        return animal;
    }

    public void setAnimal(Animal animal) {
        this.animal = animal;
    }

    public Funcionario getAnalista() {
        return analista;
    }

    public void setAnalista(Funcionario analista) {
        this.analista = analista;
    }

    public List<Acompanhamento> getAcompanhamentos() {
        return acompanhamentos;
    }
}
