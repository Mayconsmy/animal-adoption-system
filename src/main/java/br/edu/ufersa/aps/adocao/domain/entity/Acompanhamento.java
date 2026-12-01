package br.edu.ufersa.aps.adocao.domain.entity;

import jakarta.persistence.*;
import java.time.LocalDate;

@Entity
@Table(name = "acompanhamentos")
public class Acompanhamento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private LocalDate dataRegistro;

    @Column(nullable = false)
    private String condicaoAnimal;

    @Column(length = 1000)
    private String observacoes;

    @ManyToOne(optional = false)
    @JoinColumn(name = "solicitacao_id", nullable = false)
    private SolicitacaoAdocao solicitacao;

    @ManyToOne(optional = false)
    @JoinColumn(name = "responsavel_id", nullable = false)
    private Funcionario responsavel;

    public Acompanhamento() {
        this.dataRegistro = LocalDate.now();
    }

    public Acompanhamento(SolicitacaoAdocao solicitacao, Funcionario responsavel,
                          String condicaoAnimal, String observacoes) {
        this.solicitacao = solicitacao;
        this.responsavel = responsavel;
        this.dataRegistro = LocalDate.now();
        this.condicaoAnimal = condicaoAnimal;
        this.observacoes = observacoes;
    }

    public void registrarObservacao(String texto) {
        if (texto == null || texto.trim().isEmpty()) {
            return;
        }
        if (this.observacoes == null || this.observacoes.isBlank()) {
            this.observacoes = texto.trim();
        } else {
            this.observacoes = this.observacoes + " | " + texto.trim();
        }
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public LocalDate getDataRegistro() {
        return dataRegistro;
    }

    public void setDataRegistro(LocalDate dataRegistro) {
        this.dataRegistro = dataRegistro;
    }

    public String getCondicaoAnimal() {
        return condicaoAnimal;
    }

    public void setCondicaoAnimal(String condicaoAnimal) {
        this.condicaoAnimal = condicaoAnimal;
    }

    public String getObservacoes() {
        return observacoes;
    }

    public void setObservacoes(String observacoes) {
        this.observacoes = observacoes;
    }

    public SolicitacaoAdocao getSolicitacao() {
        return solicitacao;
    }

    public void setSolicitacao(SolicitacaoAdocao solicitacao) {
        this.solicitacao = solicitacao;
    }

    public Funcionario getResponsavel() {
        return responsavel;
    }

    public void setResponsavel(Funcionario responsavel) {
        this.responsavel = responsavel;
    }
}
