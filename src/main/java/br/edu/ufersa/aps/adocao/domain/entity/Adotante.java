package br.edu.ufersa.aps.adocao.domain.entity;

import br.edu.ufersa.aps.adocao.domain.enums.PerfilUsuario;
import jakarta.persistence.*;
import java.time.LocalDate;
import java.time.Period;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "adotantes")
public class Adotante extends Usuario {

    @Column(unique = true)
    private String cpf;

    private LocalDate dataNascimento;

    private String telefone;

    private String endereco;

    @OneToMany(mappedBy = "adotante")
    private List<SolicitacaoAdocao> solicitacoes = new ArrayList<>();

    public Adotante() {
        super();
        this.perfil = PerfilUsuario.ADOTANTE;
    }

    public Adotante(String nome, String email, String senhaHash, String cpf,
                    LocalDate dataNascimento, String telefone, String endereco) {
        super(nome, email, senhaHash, PerfilUsuario.ADOTANTE);
        this.cpf = cpf;
        this.dataNascimento = dataNascimento;
        this.telefone = telefone;
        this.endereco = endereco;
    }

    /**
     * RN04 - O adotante deve ser maior de 18 anos.
     */
    public boolean ehMaiorDeIdade() {
        if (this.dataNascimento == null) {
            return false;
        }
        return Period.between(this.dataNascimento, LocalDate.now()).getYears() >= 18;
    }

    /**
     * RN04 - O adotante deve ter cadastro completo (CPF, data de nascimento, telefone e endereço).
     */
    public boolean possuiCadastroCompleto() {
        return naoVazio(this.nome)
                && naoVazio(this.email)
                && naoVazio(this.cpf)
                && this.dataNascimento != null
                && naoVazio(this.telefone)
                && naoVazio(this.endereco);
    }

    private boolean naoVazio(String valor) {
        return valor != null && !valor.trim().isEmpty();
    }

    public String getCpf() {
        return cpf;
    }

    public void setCpf(String cpf) {
        this.cpf = cpf;
    }

    public LocalDate getDataNascimento() {
        return dataNascimento;
    }

    public void setDataNascimento(LocalDate dataNascimento) {
        this.dataNascimento = dataNascimento;
    }

    public String getTelefone() {
        return telefone;
    }

    public void setTelefone(String telefone) {
        this.telefone = telefone;
    }

    public String getEndereco() {
        return endereco;
    }

    public void setEndereco(String endereco) {
        this.endereco = endereco;
    }

    public List<SolicitacaoAdocao> getSolicitacoes() {
        return solicitacoes;
    }
}
