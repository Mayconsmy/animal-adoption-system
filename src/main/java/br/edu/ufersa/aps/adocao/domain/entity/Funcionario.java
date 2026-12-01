package br.edu.ufersa.aps.adocao.domain.entity;

import br.edu.ufersa.aps.adocao.domain.enums.PerfilUsuario;
import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "funcionarios")
public class Funcionario extends Usuario {

    @Column(nullable = false, unique = true)
    private String matricula;

    @Column(nullable = false)
    private String cargo;

    @OneToMany(mappedBy = "analista")
    private List<SolicitacaoAdocao> solicitacoesAnalisadas = new ArrayList<>();

    @OneToMany(mappedBy = "responsavel")
    private List<Acompanhamento> acompanhamentos = new ArrayList<>();

    public Funcionario() {
        super();
        this.perfil = PerfilUsuario.FUNCIONARIO;
    }

    public Funcionario(String nome, String email, String senhaHash, String matricula, String cargo) {
        this(nome, email, senhaHash, matricula, cargo, PerfilUsuario.FUNCIONARIO);
    }

    public Funcionario(String nome, String email, String senhaHash, String matricula, String cargo, PerfilUsuario perfil) {
        super(nome, email, senhaHash, perfil != null ? perfil : PerfilUsuario.FUNCIONARIO);
        this.matricula = matricula;
        this.cargo = cargo;
    }

    /**
     * CP01: + isAdministrador() : boolean
     */
    public boolean isAdministrador() {
        return this.perfil == PerfilUsuario.ADMINISTRADOR;
    }

    public String getMatricula() {
        return matricula;
    }

    public void setMatricula(String matricula) {
        this.matricula = matricula;
    }

    public String getCargo() {
        return cargo;
    }

    public void setCargo(String cargo) {
        this.cargo = cargo;
    }

    public List<SolicitacaoAdocao> getSolicitacoesAnalisadas() {
        return solicitacoesAnalisadas;
    }

    public List<Acompanhamento> getAcompanhamentos() {
        return acompanhamentos;
    }
}
