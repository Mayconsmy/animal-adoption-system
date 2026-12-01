# Etapa 3 — Modelagem de Projeto
**Prazo sugerido: 02/12 e 03/12 → 06/12 (versão final alinhada ao código) · Status: ✅ Concluída (`docs/modelagem_projeto.md`)**

> ⚠️ Os diagramas representam **o sistema implementado**. Qualquer ajuste fino no código durante a Etapa 4 deve manter os mesmos nomes das classes, métodos e enums definidos aqui.

## ✅ Tasks

### 3.1 Diagrama de classes de projeto (`CP01` e `CP02`)
- [x] Decidir a **arquitetura em camadas** (Apresentação/Thymeleaf → Controle/`AdocaoController` → Serviço/`*Service` → Domínio/`Usuario, Adotante, Funcionario, Animal, SolicitacaoAdocao, Acompanhamento` → Repositório/`*Repository` → H2 Database).
- [x] Transformar classes de análise em classes de software com:
  - [x] Atributos com **tipos** (`long`, `int`, `boolean`, `String`, `LocalDate`, `LocalDateTime`) e **visibilidade** (`-`, `+`, `#`)
  - [x] **Operações** com parâmetros e retorno (`+iniciarAnalise(func: Funcionario): void`, `+aprovar(func: Funcionario): void`, `+rejeitar(func: Funcionario, justificativa: String): void`, `+ehMaiorDeIdade(): boolean`, `+possuiCadastroCompleto(): boolean`, `+estaDisponivel(): boolean`, `+reservar(): void`, etc.)
  - [x] Enums (`StatusAnimal`, `StatusSolicitacao`, `PorteAnimal`, `PerfilUsuario`)
- [x] Adicionar classes de serviço/controle (`AdocaoController`, `AdocaoService`, `AnimalService`, `AcompanhamentoService`) e interfaces de repositório (`AnimalRepository`, `AdotanteRepository`, `SolicitacaoRepository`, `AcompanhamentoRepository`).
- [x] Aplicar princípios de OO e **registrar quais** (Encapsulamento, Herança, Composição, SRP/SOLID, DIP/SOLID, Padrão Repository — documentados na Seção 6 de `docs/modelagem_projeto.md`).
- [x] Representar associações, composições (`SolicitacaoAdocao` ♦— `Acompanhamento`), dependências e generalizações (`Usuario` ← `Adotante`, `Funcionario`).
- [x] Dividir em **2 subdiagramas** para manter legibilidade (`CP01 - Classes de Projeto - Dominio.png` e `CP02 - Classes de Projeto - Servicos e Repositorios.png`).

### 3.2 Diagramas de sequência (`SD01` e `SD02`)
Documentados2 casos de uso centrais em `docs/modelagem_projeto.md` (Seção 3): **SD01 – Solicitar Adocao** e **SD02 – Analisar Solicitacao de Adocao**.
- [x] Definir lifelines: Ator → `AdocaoController` → `AdocaoService` → Entidades (`Adotante`, `Animal`, `SolicitacaoAdocao`) → Repositórios (`SolicitacaoRepository`, `AnimalRepository`).
- [x] Mostrar mensagens com **nomes exatos de métodos que existirão no código**.
- [x] Incluir fragmentos `alt` para validações (`RN01`, `RN02`, `RN03`, `RN04`, `RN05`, `RN06`).
- [x] Mostrar retornos e a persistência (`salvar()`).
- [x] Garantir correspondência com o fluxo principal e alternativos da descrição textual da Etapa 2.

### 3.3 Diagrama de atividades (`AD01 - Processo de Adocao de Animais.png`)
- [x] Usar *swimlanes* (**Adotante** / **Sistema** / **Funcionario**).
- [x] Incluir nó inicial/final, **decisões** (`[regra violada]` vs. `[valido]`; `[aprovar]` vs. `[rejeitar]`) e fluxos de rejeição com justificativa obrigatória (`RN05`).
- [x] Incluir **fluxo paralelo** (fork/join) na aprovação: *Rejeitar Demais Solicitacoes Pendentes (RN03)* ‖ *Atualizar Animal para Reservado (RN02)* ‖ *Notificar Adotante da Aprovacao*.

### 3.4 Diagramas de estados (`SM01` e `SM02`)
Foram modelados os dois diagramas: **`SM01 - Estados de SolicitacaoAdocao.png`** e **`SM02 - Estados de Animal.png`**.
- [x] Listar estados de `SolicitacaoAdocao`: `PENDENTE`, `EM_ANALISE`, `APROVADA`, `REJEITADA`, `CANCELADA`, `CONCLUIDA`.
- [x] Listar estados de `Animal`: `DISPONIVEL`, `RESERVADO`, `ADOTADO`, `INATIVO`.
- [x] Definir transições com **evento [guarda] / ação** (ex.: `aprovar(func) [animal disponivel] / animal.reservar()`).
- [x] Marcar estados finais.
- [x] Garantir que **os mesmos estados existam como enum no código** e que transições inválidas sejam bloqueadas.

## 🔗 Checagem de consistência
- [x] Todas as classes do diagrama de projeto estão mapeadas com os mesmos nomes para o código Java.
- [x] Mensagens dos diagramas de sequência (`SD01` e `SD02`) = métodos reais das classes em `CP01` e `CP02`.
- [x] Estados dos diagramas de estados (`SM01` e `SM02`) = valores exatos dos enums `StatusSolicitacao` e `StatusAnimal`.
- [x] Atividades do diagrama de atividades (`AD01`) = funcionalidades da interface.
- [x] Cada diagrama tem título, numeração ("Figura 3" a "Figura 9") e explicação técnica em `docs/modelagem_projeto.md`.

## 📦 Entregáveis
- [x] 7 diagramas de projeto (`CP01`, `CP02`, `SD01`, `SD02`, `AD01`, `SM01`, `SM02`) exportados em alta resolução em `astah-diagramas/imagens/` (+ arquivo-fonte `astah-diagramas/DIagramas.asta`)
- [x] Texto explicativo de cada diagrama (`docs/modelagem_projeto.md`)
- [x] Lista dos princípios/padrões de OO aplicados e onde aparecem (`docs/modelagem_projeto.md` — Seção 6)

## ✔️ Critério de pronto
Revisão cruzada: quem **não** desenhou o diagrama o explica para o grupo.
