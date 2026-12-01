# 🐾 Sistema de Adoção de Animais

Projeto final da disciplina **Análise e Projeto de Sistemas Orientado a Objetos (UFERSA)** — Prof. José Ferdinandy Silva Chagas.

O sistema gerencia de ponta a ponta o processo de adoção responsável de animais em abrigos e ONGs, desde o cadastro e catálogo filtrável de animais disponíveis até a triagem de solicitações de adoção, controle de estados e registro de acompanhamentos pós-adoção.

---

## 🛠️ Stack Tecnológica e Ferramentas

* **Linguagem:** Java 17 / 21 LTS
* **Framework Back-end & Web:** Spring Boot 3.3.5 (Spring Web, Spring Data JPA, Validation, Thymeleaf + Bootstrap 5)
* **Banco de Dados:** H2 Database (persistido em arquivo local `./data/adocao_db` / volume Docker)
* **Testes Automatizados:** JUnit 5 (`src/test/java/br/edu/ufersa/aps/adocao/AdocaoRegrasNegocioTest.java`)
* **Modelagem UML:** Astah UML (`astah-diagramas/DIagramas.asta`)
* **Containerização & Deploy:** Docker + Docker Compose em instância **Amazon EC2 (AWS)**

---

## 🚀 Como Executar o Projeto (Local ou AWS EC2)

### Opção 1: Via Docker Compose (Recomendado — Local ou AWS EC2)
```bash
# Compila o projeto em container multi-stage e sobe na porta 8080
docker compose up -d --build
```
* **Interface Web:** `http://localhost:8080` (ou `http://<IP_PUBLICO_EC2>:8080`)
* **Console do Banco H2:** `http://localhost:8080/h2-console` (`JDBC URL`: `jdbc:h2:file:./data/adocao_db`, `User`: `sa`, sem senha)

### Opção 2: Via Maven (Desenvolvimento Local)
```bash
# Executar a aplicação
mvn spring-boot:run

# Executar os testes automatizados dos cenários CT01 a CT07
mvn test
```

### 👥 Usuários e Dados de Demonstração (Seed Automático)
Ao iniciar o sistema (ou ao clicar no botão **"🔄 Resetar Demo (Seed)"** na barra superior), o `DataSeeder` popula automaticamente:
* **Administrador e Funcionário (`senha: 123456`):**
  * `ana.abrigo@ufersa.edu.br` — Ana Clara Souza (`FUNC-2026-01` · Perfil: **`ADMINISTRADOR`**)
  * `carlos.abrigo@ufersa.edu.br` — Carlos Eduardo Lima (`FUNC-2026-02` · Perfil: **`FUNCIONARIO`**)
* **Adotantes (`senha: 123456`):**
  * `maria@email.com` — Maria Fernanda Oliveira (Elegível — Maior de 18 e cadastro completo)
  * `joao@email.com` — João Pedro Santos (Elegível — Maior de 18 e cadastro completo)
  * `lucas.menor@email.com` — Lucas Menor (16 anos — demonstra o bloqueio da **RN04 / CT07**)
  * `beatriz.incompleta@email.com` — Beatriz Cadastro Incompleto (sem CPF/endereço — demonstra o bloqueio da **RN04**)
* **Animais:** `Thor` (`DISPONIVEL`), `Luna` (`DISPONIVEL`), `Max` (`DISPONIVEL`), `Mel` (`RESERVADO`) e `Simba` (`ADOTADO`).

---

## 📂 Estrutura de Documentação e Artefatos

* 📄 **[Especificação de Requisitos (Etapa 1)](docs/requisitos.md)** — Contextualização, objetivos, atores, requisitos funcionais (`RF01`–`RF10`) e regras de negócio (`RN01`–`RN08`).
* 📄 **[Modelagem de Análise (Etapa 2)](docs/modelagem_analise.md)** — Diagrama de Casos de Uso (`UC01`), descrições textuais detalhadas (*Solicitar Adoção* e *Analisar Solicitação*), Diagrama de Classes de Análise (`CA01`) e Matriz de Rastreabilidade.
* 📄 **[Modelagem de Projeto (Etapa 3)](docs/modelagem_projeto.md)** — Arquitetura em camadas, Classes de Projeto (`CP01` e `CP02`), Diagramas de Sequência (`SD01` e `SD02`), Diagrama de Atividades (`AD01`), Máquinas de Estados (`SM01` e `SM02`) e Princípios OO/SOLID aplicados.
* 📄 **[Implementação e Mapa UML ↔ Código (Etapa 4)](docs/implementacao.md)** — Tecnologias, árvore de pacotes, mapa completo de correspondência UML ↔ Java e guia de deploy Docker/EC2.
* 📄 **[Verificação, Validação e Matriz Final (Etapa 5)](docs/testes_validacao.md)** — 10 cenários de teste funcional (`CT01`–`CT10`), auditoria modelos × código, limitações e matriz final de rastreabilidade.
* 🖼️ **[Diagramas UML (Astah)](astah-diagramas/imagens/)**
  * `UC01` — Diagrama de Casos de Uso
  * `CA01` — Diagrama de Classes de Análise
  * `CP01` — Diagrama de Classes de Projeto (Domínio)
  * `CP02` — Diagrama de Classes de Projeto (Serviços, Controller e Repositórios)
  * `SD01` — Diagrama de Sequência: Solicitar Adoção
  * `SD02` — Diagrama de Sequência: Analisar Solicitação de Adoção
  * `AD01` — Diagrama de Atividades: Processo de Adoção de Animais
  * `SM01` — Diagrama de Máquina de Estados: `SolicitacaoAdocao`
  * `SM02` — Diagrama de Máquina de Estados: `Animal`
* 📋 **[Planejamento e Tasks por Etapa](tasks/00_visao_geral_e_cronograma.md)**

---

## 📌 Status das Etapas

- [x] **Etapa 1 — Levantamento e Análise de Requisitos** ([docs/requisitos.md](docs/requisitos.md))
- [x] **Etapa 2 — Modelagem de Análise** ([docs/modelagem_analise.md](docs/modelagem_analise.md))
- [x] **Etapa 3 — Modelagem de Projeto** ([docs/modelagem_projeto.md](docs/modelagem_projeto.md))
- [x] **Etapa 4 — Implementação do Sistema** ([docs/implementacao.md](docs/implementacao.md))
- [x] **Etapa 5 — Verificação e Validação** ([docs/testes_validacao.md](docs/testes_validacao.md))
- [ ] **Etapa 6 — Relatório Técnico e Apresentação**
