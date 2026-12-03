package br.edu.ufersa.aps.adocao.domain.entity;

import br.edu.ufersa.aps.adocao.domain.enums.PerfilUsuario;
import br.edu.ufersa.aps.adocao.domain.security.SenhaHashUtil;
import jakarta.persistence.*;

@Entity
@Table(name = "usuarios")
@Inheritance(strategy = InheritanceType.JOINED)
public abstract class Usuario {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    protected Long id;

    @Column(nullable = false)
    protected String nome;

    @Column(nullable = false, unique = true)
    protected String email;

    @Column(nullable = false, length = 255)
    private String senhaHash;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    protected PerfilUsuario perfil;

    protected Usuario() {
    }

    protected Usuario(String nome, String email, String senha, PerfilUsuario perfil) {
        this.nome = nome;
        this.email = email;
        this.senhaHash = SenhaHashUtil.gerarHash(senha);
        this.perfil = perfil;
    }

    public boolean autenticar(String email, String senha) {
        if (this.email == null || this.senhaHash == null) {
            return false;
        }
        return this.email.equalsIgnoreCase(email) && SenhaHashUtil.verificar(senha, this.senhaHash);
    }

    public PerfilUsuario getPerfil() {
        return perfil;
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

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getSenhaHash() {
        return senhaHash;
    }

    public void setSenhaHash(String senhaHash) {
        this.senhaHash = SenhaHashUtil.gerarHash(senhaHash);
    }

    public void setPerfil(PerfilUsuario perfil) {
        this.perfil = perfil;
    }
}
