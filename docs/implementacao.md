# Implementação do Sistema — Sistema de Adoção de Animais

> **Disciplina:** Análise e Projeto de Sistemas Orientado a Objetos (UFERSA)  
> **Professor:** José Ferdinandy Silva Chagas  
> **Etapa 4:** Implementação do Sistema (Stack, Arquitetura, Código, Persistência, Interface, Deploy AWS EC2 + Docker e Correspondência UML ↔ Código)

---

## 1. Tecnologias e Ferramentas Utilizadas

| Camada / Finalidade | Tecnologia / Ferramenta | Versão / Detalhes |
| :--- | :--- | :--- |
| **Linguagem de Programação** | **Java** | JDK 17 / 21 LTS |
| **Framework Back-end** | **Spring Boot** | 3.3.5 (`spring-boot-starter-web`, `spring-boot-starter-validation`) |
| **Persistência / ORM** | **Spring Data JPA / Hibernate** | Mapeamento Objeto-Relacional com herança `JOINED` e transações ACID |
| **Banco de Dados** | **H2 Database** | Modo arquivo persistido (`./data/adocao_db`) + Console Web (`/h2-console`) |
| **Interface Web (Front-end)** | **Thymeleaf + Bootstrap 5** | Renderização server-side responsiva com feedback visual de regras de negócio |
| **Testes Automatizados** | **JUnit 5 + Spring Boot Test** | Testes de integração e unidade das regras `RN01` a `RN08` (`CT01`–`CT07`) |
| **Containerização e Deploy** | **Docker + Docker Compose + AWS EC2** | Build multi-stage (`Dockerfile`) e orquestração com volume persistente |

---

## 2. Organização do Código-Fonte e Camadas

A árvore de diretórios do projeto espelha diretamente a divisão em camadas dos diagramas `CP01` e `CP02`:

```text
src/main/java/br/edu/ufersa/aps/adocao/
├── AdocaoApplication.java                    # Ponto de entrada Spring Boot
├── config/
│   └── DataSeeder.java                       # Seed inicial e botão de reset para demonstração
├── domain/                                   # Camada de Domínio (Diagrama CP01)
│   ├── entity/
│   │   ├── Usuario.java                      # Superclasse abstrata (@Inheritance JOINED)
│   │   ├── Adotante.java                     # Subclasse com ehMaiorDeIdade() e possuiCadastroCompleto()
│   │   ├── Funcionario.java                  # Subclasse com matricula e cargo
│   │   ├── Animal.java                       # Entidade com máquina de estados SM02
│   │   ├── SolicitacaoAdocao.java            # Entidade com máquina de estados SM01
│   │   └── Acompanhamento.java               # Entidade composta por SolicitacaoAdocao
│   ├── enums/
│   │   ├── PerfilUsuario.java                # ADOTANTE, FUNCIONARIO
│   │   ├── PorteAnimal.java                  # PEQUENO, MEDIO, GRANDE
│   │   ├── StatusAnimal.java                 # DISPONIVEL, RESERVADO, ADOTADO, INATIVO
│   │   └── StatusSolicitacao.java            # PENDENTE, EM_ANALISE, APROVADA, REJEITADA, CANCELADA, CONCLUIDA
│   └── exception/
│       └── RegraNegocioException.java        # Exceção de domínio rastreável por código (RN01..RN08)
├── repository/                               # Camada de Persistência (Diagrama CP02)
│   ├── AnimalRepository.java
│   ├── AdotanteRepository.java
│   ├── FuncionarioRepository.java
│   ├── SolicitacaoRepository.java
│   └── AcompanhamentoRepository.java
├── service/                                  # Camada de Serviços / Aplicação (Diagrama CP02)
│   ├── AnimalService.java
│   ├── AdocaoService.java
│   └── AcompanhamentoService.java
└── controller/                               # Camada de Controle / Apresentação (Diagrama CP02)
    └── AdocaoController.java
```

---

## 3. Mapa Completo de Correspondência UML ↔ Implementação

A tabela abaixo comprova a aderência estrita entre os elementos dos diagramas UML do Astah e o código Java implementado:

| Artefato UML | Elemento no Diagrama | Arquivo / Classe / Método no Código Java |
| :--- | :--- | :--- |
| **`CP01`** | Classe `Usuario` (`+autenticar()`, `+getPerfil()`) | `src/main/java/.../domain/entity/Usuario.java` |
| **`CP01` / `SD01`** | Classe `Adotante` (`+ehMaiorDeIdade()`, `+possuiCadastroCompleto()`) | `src/main/java/.../domain/entity/Adotante.java` |
| **`CP01`** | Classe `Funcionario` (`+getMatricula()`, `+isAdministrador()`) | `src/main/java/.../domain/entity/Funcionario.java` |
| **`CP01` / `SM02`** | Classe `Animal` (`+estaDisponivel()`, `+reservar()`, `+marcarAdotado()`, `+disponibilizar()`, `+inativar()`) | `src/main/java/.../domain/entity/Animal.java` |
| **`CP01` / `SM01`** | Classe `SolicitacaoAdocao` (`+iniciarAnalise()`, `+aprovar()`, `+rejeitar()`, `+cancelar()`, `+concluir()`) | `src/main/java/.../domain/entity/SolicitacaoAdocao.java` |
| **`CP01`** | Classe `Acompanhamento` (`+registrarObservacao()`) | `src/main/java/.../domain/entity/Acompanhamento.java` |
| **`CP01` / `SM01`** | Enum `StatusSolicitacao` (`PENDENTE`, `EM_ANALISE`, `APROVADA`, `REJEITADA`, `CANCELADA`, `CONCLUIDA`) | `src/main/java/.../domain/enums/StatusSolicitacao.java` |
| **`CP01` / `SM02`** | Enum `StatusAnimal` (`DISPONIVEL`, `RESERVADO`, `ADOTADO`, `INATIVO`) | `src/main/java/.../domain/enums/StatusAnimal.java` |
| **`CP01`** | Enums `PorteAnimal` e `PerfilUsuario` | `src/main/java/.../domain/enums/PorteAnimal.java` e `PerfilUsuario.java` |
| **`CP02` / `SD01` / `SD02`** | `AdocaoController` (`+listarAnimaisDisponiveis()`, `+solicitarAdocao()`, `+analisarSolicitacao()`, `+concluirAdocao()`, `+registrarAcompanhamento()`, `+cadastrarFuncionario()`, `+removerFuncionario()`) | `src/main/java/.../controller/AdocaoController.java` |
| **`CP02` / `SD01` / `SD02`** | `AdocaoService` (`+solicitar()`, `+iniciarAnalise()`, `+aprovar()`, `+rejeitar()`, `+cancelar()`, `+concluir()`, `+listarPorAdotante()`) | `src/main/java/.../service/AdocaoService.java` |
| **`CP02`** | `AnimalService` (`+cadastrar()`, `+listarDisponiveis()`, `+atualizar()`, `+removerOuInativar()`) | `src/main/java/.../service/AnimalService.java` |
| **`CP02`** | `AcompanhamentoService` (`+registrar()`, `+listarPorSolicitacao()`) | `src/main/java/.../service/AcompanhamentoService.java` |
| **`CP02` / `SD01` / `SD02`** | `SolicitacaoRepository` (`contarPendentesPorAdotante()`, `buscarPendentesPorAnimal()`, `salvar()`) | `src/main/java/.../repository/SolicitacaoRepository.java` |
| **`CP02` / `SD02`** | `AnimalRepository` (`salvar()`), `AdotanteRepository`, `AcompanhamentoRepository` | `src/main/java/.../repository/*.java` |
| **`UC01` / `AD01`** | Fluxos de interface do Adotante e do Funcionário | `src/main/resources/templates/index.html` |

---

## 4. Rastreabilidade das Regras de Negócio no Código (`RN01` a `RN08`)

* **`RN01` (Só animais `DISPONIVEL` recebem solicitação/aprovação):** Validada em `Animal.estaDisponivel()`, `Animal.reservar()`, `SolicitacaoAdocao.aprovar()` e `AdocaoService.solicitar()`.
* **`RN02` (Transições sincronizadas `Animal` ↔ `SolicitacaoAdocao`):** Implementada em `SolicitacaoAdocao.aprovar()` (chama `animal.reservar()`), `SolicitacaoAdocao.concluir()` (chama `animal.marcarAdotado()`) e `SolicitacaoAdocao.cancelar()` (chama `animal.disponibilizar()`).
* **`RN03` (Apenas 1 solicitação aprovada por animal; demais encerradas automaticamente):** Implementada em `AdocaoService.aprovar()` via `solicitacaoRepo.buscarPendentesPorAnimal()` e `SolicitacaoAdocao.encerrarAutomaticamente()`.
* **`RN04` (Adotante maior de 18 anos e com cadastro completo):** Implementada em `Adotante.ehMaiorDeIdade()` (usando `Period.between(dataNascimento, LocalDate.now()).getYears() >= 18`), `Adotante.possuiCadastroCompleto()` e chamada em `AdocaoService.solicitar()`.
* **`RN05` (Justificativa obrigatória na rejeição):** Implementada em `SolicitacaoAdocao.rejeitar(func, justificativa)`.
* **`RN06` (Máximo de 2 solicitações pendentes simultâneas por adotante):** Implementada em `SolicitacaoRepository.contarPendentesPorAdotante()` e validada (`qtdPendentes >= 2`) em `AdocaoService.solicitar()`.
* **`RN07` (Animal adotado não pode ser excluído fisicamente):** Implementada em `AnimalService.removerOuInativar()` e `Animal.inativar()`.
* **`RN08` (Acompanhamento pós-adoção restrito a solicitações `CONCLUIDA`):** Implementada em `AcompanhamentoService.registrar()`.
* **`RN09` (Gestão de funcionários exclusiva do perfil `ADMINISTRADOR`):** Implementada em `Funcionario.isAdministrador()`, `AdocaoController.cadastrarFuncionario()` e `AdocaoController.removerFuncionario()`.

---

## 5. Instruções de Instalação, Execução Local e Deploy na AWS EC2

### 5.1 Execução com Docker e Docker Compose (Local ou AWS EC2)
```bash
# 1. Clonar o repositório
git clone <URL_DO_REPOSITORIO>
cd animal-adoption-system

# 2. Subir o container (compila com Maven em multi-stage e inicia na porta 8080)
docker compose up -d --build

# 3. Acessar no navegador
# Aplicação Web: http://localhost:8080 (ou http://<IP_PUBLICO_EC2>:8080)
# Console H2:    http://localhost:8080/h2-console (JDBC URL: jdbc:h2:file:./data/adocao_db | User: sa)
```

### 5.2 Execução Local Direta com Maven (Desenvolvimento)
```bash
mvn spring-boot:run
# Para rodar a suíte de testes automatizados (CT01 a CT07):
mvn test
```

### 5.3 Dados de Demonstração Pré-carregados (`DataSeeder.java`)
Ao iniciar pela primeira vez (ou ao clicar no botão **"🔄 Resetar Demo (Seed)"** no topo da interface), o sistema cria automaticamente:
* **Funcionários (`senha: 123456`):**
  * `ana.abrigo@ufersa.edu.br` — Ana Clara Souza (`FUNC-2026-01`)
  * `carlos.abrigo@ufersa.edu.br` — Carlos Eduardo Lima (`FUNC-2026-02`)
* **Adotantes (`senha: 123456`):**
  * `maria@email.com` — Maria Fernanda Oliveira (Elegível — Maior de 18 e cadastro completo)
  * `joao@email.com` — João Pedro Santos (Elegível — Maior de 18 e cadastro completo)
  * `lucas.menor@email.com` — Lucas Menor (16 anos — pré-configurado para demonstrar o bloqueio da **RN04 / CT07**)
  * `beatriz.incompleta@email.com` — Beatriz Cadastro Incompleto (sem CPF/endereço — pré-configurada para demonstrar o bloqueio da **RN04**)
* **Animais e Solicitações em todos os estados:**
  * `Thor` (`DISPONIVEL`, com 1 solicitação `PENDENTE` de João — pronto para Maria solicitar e testar a aprovação com encerramento concorrente da **RN03 / CT03**).
  * `Luna` e `Max` (`DISPONIVEL`).
  * `Mel` (`RESERVADO`, com solicitação `APROVADA` de Maria — pronta para testar a conclusão de adoção da **RF06 / CT05**).
  * `Simba` (`ADOTADO`, com solicitação `CONCLUIDA` de João e 1 `Acompanhamento` registrado — pronto para testar o bloqueio de solicitação em animal indisponível **RN01 / CT02**, o bloqueio de exclusão de animal adotado **RN07 / CT06** e novos acompanhamentos **RF08 / RN08**).
