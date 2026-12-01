# Etapa 2 — Modelagem de Análise
**Prazo sugerido: 01/12 · Status: ✅ Concluída (`docs/modelagem_analise.md`)**

> Foco no **domínio**, sem decisões tecnológicas (nada de "controller", "DAO", nomes de framework).

## ✅ Tasks

### 2.1 Diagrama de casos de uso (`astah-diagramas/imagens/UC01 - Casos de Uso - Sistema de Adocao de Animais.png`)
- [x] Definir fronteira do sistema (retângulo) e posicionar os atores (`Adotante` e `Funcionario`).
- [x] Criar um caso de uso por RF principal:
  - **Adotante:** Cadastrar-se, Consultar Animais, Solicitar Adocao, Cancelar Solicitacao, Acompanhar Solicitacao
  - **Funcionário:** Gerenciar Animais (CRUD), Gerenciar Adotantes, Analisar Solicitacao, Registrar Justificativa de Rejeicao, Concluir Adocao, Registrar Acompanhamento
  - **Compartilhado:** Autenticar-se
- [x] Usar relacionamentos `<<include>>` e `<<extend>>` **apenas quando fizerem sentido** (*Solicitar Adocao*, *Cancelar Solicitacao*, *Analisar Solicitacao* e *Concluir Adocao* `<<include>>` *Autenticar-se*; *Registrar Justificativa de Rejeicao* `<<extend>>` *Analisar Solicitacao*).
- [x] Verificar: **todo RF está coberto por ≥ 1 caso de uso**.
- [x] Escrever 2–3 linhas de explicação do diagrama (`docs/modelagem_analise.md` — Seção 1.1).

### 2.2 Descrição textual de casos de uso (mín. 2)
Documentadas em `docs/modelagem_analise.md` (Seção 2): **UC01.3 – Solicitar Adocao** e **UC01.8 – Analisar Solicitacao**.

Para cada um, preenchido o template completo:
- [x] Nome / ID
- [x] Ator principal e atores secundários
- [x] Descrição (objetivo)
- [x] Pré-condições
- [x] Pós-condições (sucesso e falha)
- [x] **Fluxo principal** (passos numerados, ator ↔ sistema)
- [x] **Fluxos alternativos** (animal indisponível — RN01; menor de 18 anos / cadastro incompleto — RN04; limite de 2 solicitações — RN06; rejeição com e sem justificativa — RN05)
- [x] **Fluxos de exceção** (falha de persistência)
- [x] Regras de negócio relacionadas (RN01, RN02, RN03, RN04, RN05, RN06)

### 2.3 Diagrama de classes de análise (`astah-diagramas/imagens/CA01 - Classes de Analise.png`)
- [x] Identificar classes conceituais (substantivos do domínio): `Usuario`, `Animal`, `Adotante`, `Funcionario`, `SolicitacaoAdocao`, `Acompanhamento`.
- [x] Definir **atributos** conceituais do domínio.
- [x] Definir **relacionamentos com multiplicidade**:
  - `Adotante` 1 — 0..* `SolicitacaoAdocao` (solicita)
  - `Animal` 1 — 0..* `SolicitacaoAdocao` (refere-se a)
  - `Funcionario` 0..1 — 0..* `SolicitacaoAdocao` (analisa)
  - `Funcionario` 1 — 0..* `Acompanhamento` (registra)
  - `SolicitacaoAdocao` 1 — 0..* `Acompanhamento` (possui)
- [x] Considerar herança (`Usuario` ← `Adotante`, `Funcionario`) **usada também no projeto e no código**.
- [x] Escrever breve explicação das classes e relações (`docs/modelagem_analise.md` — Seção 3.1).

## 🔗 Checagem de consistência (Matriz completa em `docs/modelagem_analise.md` — Seção 4)

| RF | Caso de uso | Classes envolvidas | RNs |
|---|---|---|---|
| RF01 | Gerenciar Animais | Funcionario, Animal | RN07 |
| RF02 | Cadastrar-se / Gerenciar Adotantes | Usuario, Adotante, Funcionario | RN04 |
| RF03 | Consultar Animais | Adotante, Animal | RN01 |
| RF04 | Solicitar Adocao (+ Autenticar-se) | Adotante, Animal, SolicitacaoAdocao | RN01, RN04, RN06 |
| RF05 | Analisar Solicitacao (+ Registrar Justificativa de Rejeicao, Autenticar-se) | Funcionario, SolicitacaoAdocao, Animal | RN01, RN02, RN03, RN05 |
| RF06 | Concluir Adocao (+ Autenticar-se) | Funcionario, SolicitacaoAdocao, Animal | RN02 |
| RF07 | Cancelar Solicitacao (+ Autenticar-se) | Adotante, SolicitacaoAdocao, Animal | RN02 |
| RF08 | Registrar Acompanhamento | Funcionario, SolicitacaoAdocao, Acompanhamento, Animal | RN08 |
| RF09 | Autenticar-se | Usuario, Adotante, Funcionario | — |
| RF10 | Acompanhar Solicitacao | Adotante, SolicitacaoAdocao, Animal | RN05 |

> Guardem esta matriz: ela vira a **seção de rastreabilidade** do relatório (requisitos ↔ modelos ↔ implementação).

## 📦 Entregáveis
- [x] Diagrama de casos de uso (PNG legível em `astah-diagramas/imagens/UC01 - Casos de Uso - Sistema de Adocao de Animais.png`) + explicação (`docs/modelagem_analise.md`)
- [x] 2 descrições textuais completas (`docs/modelagem_analise.md`)
- [x] Diagrama de classes de análise (`astah-diagramas/imagens/CA01 - Classes de Analise.png`) + explicação (`docs/modelagem_analise.md`)
- [x] Arquivos-fonte dos diagramas versionados em `astah-diagramas/DIagramas.asta`

## ✔️ Critério de pronto
Qualquer integrante consegue explicar cada caso de uso e cada classe sem consultar anotações.
