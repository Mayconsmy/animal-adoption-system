package br.edu.ufersa.aps.adocao.domain.entity;

import br.edu.ufersa.aps.adocao.domain.enums.PorteAnimal;
import br.edu.ufersa.aps.adocao.domain.enums.StatusAnimal;
import br.edu.ufersa.aps.adocao.domain.exception.RegraNegocioException;
import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "animais")
public class Animal {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String nome;

    @Column(nullable = false)
    private String especie;

    @Column(nullable = false)
    private String raca;

    @Column(nullable = false)
    private int idade;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PorteAnimal porte;

    @Column(nullable = false)
    private String sexo;

    @Column(length = 1000)
    private String descricao;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StatusAnimal status = StatusAnimal.DISPONIVEL;

    @OneToMany(mappedBy = "animal")
    private List<SolicitacaoAdocao> solicitacoes = new ArrayList<>();

    public Animal() {
        this.status = StatusAnimal.DISPONIVEL;
    }

    public Animal(String nome, String especie, String raca, int idade,
                  PorteAnimal porte, String sexo, String descricao) {
        this.nome = nome;
        this.especie = especie;
        this.raca = raca;
        this.idade = idade;
        this.porte = porte;
        this.sexo = sexo;
        this.descricao = descricao;
        this.status = StatusAnimal.DISPONIVEL;
    }

    /**
     * RN01 - Verifica se o animal está com status DISPONIVEL.
     */
    public boolean estaDisponivel() {
        return this.status == StatusAnimal.DISPONIVEL;
    }

    /**
     * RN02 / SM02 - Reserva o animal quando uma solicitação é aprovada.
     */
    public void reservar() {
        if (this.status != StatusAnimal.DISPONIVEL) {
            throw new RegraNegocioException("RN01",
                    "O animal '" + this.nome + "' não está disponível para reserva (status atual: " + this.status + ").");
        }
        this.status = StatusAnimal.RESERVADO;
    }

    /**
     * RN02 / RF06 / SM02 - Marca o animal como adotado ao concluir a adoção.
     */
    public void marcarAdotado() {
        if (this.status != StatusAnimal.RESERVADO) {
            throw new RegraNegocioException("RN02",
                    "Apenas animais reservados podem ser marcados como adotados (status atual: " + this.status + ").");
        }
        this.status = StatusAnimal.ADOTADO;
    }

    /**
     * RN02 / RF07 / SM02 - Retorna o animal para DISPONIVEL caso uma aprovação seja cancelada.
     */
    public void disponibilizar() {
        if (this.status != StatusAnimal.RESERVADO && this.status != StatusAnimal.DISPONIVEL) {
            throw new RegraNegocioException("RN02",
                    "O animal não pode voltar para disponível a partir do status " + this.status + ".");
        }
        this.status = StatusAnimal.DISPONIVEL;
    }

    /**
     * RN07 / SM02 - Inativa o animal (preservando histórico de animais adotados).
     */
    public void inativar() {
        if (this.status == StatusAnimal.RESERVADO) {
            throw new RegraNegocioException("RN07",
                    "Não é possível inativar um animal com solicitação aprovada/reservada em andamento.");
        }
        this.status = StatusAnimal.INATIVO;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) {
        this.nome = nome;
    }

    public String getEspecie() {
        return especie;
    }

    public void setEspecie(String especie) {
        this.especie = especie;
    }

    public String getRaca() {
        return raca;
    }

    public void setRaca(String raca) {
        this.raca = raca;
    }

    public int getIdade() {
        return idade;
    }

    public void setIdade(int idade) {
        this.idade = idade;
    }

    public PorteAnimal getPorte() {
        return porte;
    }

    public void setPorte(PorteAnimal porte) {
        this.porte = porte;
    }

    public String getSexo() {
        return sexo;
    }

    public void setSexo(String sexo) {
        this.sexo = sexo;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public StatusAnimal getStatus() {
        return status;
    }

    public void setStatus(StatusAnimal status) {
        this.status = status;
    }

    public List<SolicitacaoAdocao> getSolicitacoes() {
        return solicitacoes;
    }
}
