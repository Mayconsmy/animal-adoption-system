# Etapa 4 — Implementação do Sistema
**Prazo sugerido: 02/12 → 06/12 · Status: ✅ Concluída (`docs/implementacao.md`)**

> Prioridade: **MVP funcional e demonstrável**. Todos os requisitos funcionais (RF01–RF10) e regras de negócio (RN01–RN08) foram implementados seguindo os nomes exatos dos diagramas do Astah.

## ✅ Tasks

### 4.1 Setup (30/11–02/12)
- [x] Decidir stack: **Java 17 + Spring Boot 3.3.5 (Spring Web, Spring Data JPA, Thymeleaf, Validation) + H2 Database + Docker + AWS EC2**.
- [x] Configurar repositório (`README.md`, `.gitignore`, `LICENSE`).
- [x] Definir estrutura de pastas espelhando as camadas do diagrama de classes de projeto (`domain/entity`, `domain/enums`, `domain/exception`, `repository`, `service`, `controller`, `config`).
- [x] Configurar ambiente reprodutível (`pom.xml`, `Dockerfile`, `docker-compose.yml`).
- [x] Definir convenção de branches e commits.

### 4.2 Camada de domínio (OO)
- [x] Implementar entidades: `Usuario`, `Animal`, `Adotante`, `Funcionario`, `SolicitacaoAdocao`, `Acompanhamento`.
- [x] Implementar enums de status: `StatusAnimal`, `StatusSolicitacao`, `PorteAnimal`, `PerfilUsuario`.
- [x] Encapsular regras de negócio **dentro das classes de domínio/serviço** (`solicitacao.iniciarAnalise()`, `solicitacao.aprovar()`, `solicitacao.rejeitar()`, `solicitacao.cancelar()`, `solicitacao.concluir()`, `animal.estaDisponivel()`, `animal.reservar()`, `animal.marcarAdotado()`, `animal.disponibilizar()`, `animal.inativar()`, `adotante.ehMaiorDeIdade()`, `adotante.possuiCadastroCompleto()`).
- [x] Usar herança/polimorfismo/interfaces onde o projeto previu (`Usuario` ← `Adotante`, `Funcionario` e interfaces `*Repository`).
- [x] Lançar exceções de domínio claras (`RegraNegocioException` com o código da regra `RN01`–`RN08`).

### 4.3 Persistência
- [x] Modelar o banco (tabelas JPA/Hibernate `usuarios`, `adotantes`, `funcionarios`, `animais`, `solicitacoes_adocao`, `acompanhamentos` em H2 persistido em `./data/adocao_db`).
- [x] Implementar repositórios (`AnimalRepository`, `AdotanteRepository`, `FuncionarioRepository`, `SolicitacaoRepository`, `AcompanhamentoRepository`).
- [x] Criar **classe de seed** (`DataSeeder.java`) com dados de demonstração (animais, adotantes válidos e inválidos para teste de RN04, funcionários, solicitações em `PENDENTE`, `APROVADA` e `CONCLUIDA` + botão de reset na interface).
- [x] Garantir integridade (FKs; impedir exclusão de animal adotado — `RN07`).

### 4.4 Serviços / Regras de negócio
- [x] `AnimalService`: CRUD + filtros (`cadastrar`, `listarDisponiveis`, `atualizar`, `removerOuInativar`).
- [x] `AdocaoService`: `solicitar`, `iniciarAnalise`, `aprovar`, `rejeitar`, `cancelar`, `concluir`, `listarPorAdotante`.
- [x] Implementar `RN01`–`RN08` (cada uma rastreável a um método e testada em `AdocaoRegrasNegocioTest.java`).
- [x] `AcompanhamentoService`: `registrar`, `listarPorSolicitacao`.
- [x] (Should) Autenticação por perfil (`Usuario.autenticar()` e seletor de sessão rápida na barra superior).

### 4.5 Interface
- [x] Interface web completa em `src/main/resources/templates/index.html`:
  - [x] Login por e-mail/senha + seleção rápida de perfil (`ADOTANTE` / `FUNCIONARIO`) + botão **Resetar Demo (Seed)**
  - [x] Listagem e filtro de animais disponíveis por espécie, porte e idade máxima (Adotante)
  - [x] Cadastro e exclusão/inativação de animais (Funcionário)
  - [x] Cadastro de adotante com verificação de elegibilidade `RN04`
  - [x] Solicitar adoção + acompanhar status + cancelar solicitação
  - [x] Painel de solicitações do funcionário com iniciar análise, aprovar, rejeitar (com justificativa `RN05`) e concluir adoção
  - [x] Registro e listagem de acompanhamentos pós-adoção (`RF08` / `RN08`)
- [x] Exibir alertas visuais claros para violações de regra de negócio (`[RN01]`, `[RN04]`, `[RN05]`, `[RN06]`, `[RN07]`, `[RN08]`).

### 4.6 Qualidade e documentação do código
- [x] Nomes de classes/métodos **iguais aos dos diagramas** (`CP01`, `CP02`, `SD01`, `SD02`, `SM01`, `SM02`).
- [x] Comentários Javadoc nos pontos principais indicando os códigos `RF`, `RN`, `CP`, `SD` e `SM`.
- [x] **README** e `docs/implementacao.md` com: descrição, tecnologias, pré-requisitos, **instruções de instalação e execução** (Docker e Maven), usuários de teste e como popular/resetar o banco.

## 🗺️ Mapa de correspondência UML ↔ código (Detalhado em `docs/implementacao.md` — Seção 3)

| Elemento UML | Arquivo/Classe/Método no código |
|---|---|
| Classe `Usuario` (`CP01`) | `src/main/java/br/edu/ufersa/aps/adocao/domain/entity/Usuario.java` |
| Classe `Adotante` (`CP01`, `SD01`) | `src/main/java/br/edu/ufersa/aps/adocao/domain/entity/Adotante.java` (`ehMaiorDeIdade()`, `possuiCadastroCompleto()`) |
| Classe `Funcionario` (`CP01`) | `src/main/java/br/edu/ufersa/aps/adocao/domain/entity/Funcionario.java` (`getMatricula()`) |
| Classe `Animal` (`CP01`, `SM02`) | `src/main/java/br/edu/ufersa/aps/adocao/domain/entity/Animal.java` (`estaDisponivel()`, `reservar()`, `marcarAdotado()`, `disponibilizar()`, `inativar()`) |
| Classe `SolicitacaoAdocao` (`CP01`, `SM01`) | `src/main/java/br/edu/ufersa/aps/adocao/domain/entity/SolicitacaoAdocao.java` (`iniciarAnalise()`, `aprovar()`, `rejeitar()`, `cancelar()`, `concluir()`) |
| Classe `Acompanhamento` (`CP01`) | `src/main/java/br/edu/ufersa/aps/adocao/domain/entity/Acompanhamento.java` (`registrarObservacao()`) |
| Enums (`CP01`, `SM01`, `SM02`) | `src/main/java/br/edu/ufersa/aps/adocao/domain/enums/` (`PerfilUsuario`, `PorteAnimal`, `StatusAnimal`, `StatusSolicitacao`) |
| `AdocaoController` (`CP02`, `SD01`, `SD02`) | `src/main/java/br/edu/ufersa/aps/adocao/controller/AdocaoController.java` |
| `AdocaoService` (`CP02`, `SD01`, `SD02`) | `src/main/java/br/edu/ufersa/aps/adocao/service/AdocaoService.java` |
| `AnimalService` (`CP02`) | `src/main/java/br/edu/ufersa/aps/adocao/service/AnimalService.java` |
| `AcompanhamentoService` (`CP02`) | `src/main/java/br/edu/ufersa/aps/adocao/service/AcompanhamentoService.java` |
| Repositórios (`CP02`, `SD01`, `SD02`) | `src/main/java/br/edu/ufersa/aps/adocao/repository/*Repository.java` |
| Casos de Uso (`UC01`) e Atividades (`AD01`) | `src/main/resources/templates/index.html` + rotas de `AdocaoController.java` |

## 📦 Entregáveis
- [x] Repositório com código funcional e README completo
- [x] Script/seed de dados de demonstração (`DataSeeder.java` + rota `/demo/reset`)
- [x] Lista de funcionalidades não implementadas + justificativa (`docs/requisitos.md` — Seção 6)
- [x] Documentação técnica da implementação (`docs/implementacao.md`)
