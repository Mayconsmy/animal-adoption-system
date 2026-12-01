# 🐾 Projeto Final APS — Sistema de Adoção de Animais
**Visão geral, divisão de equipe e cronograma**

> Disciplina: Análise e Projeto de Sistemas Orientado a Objetos (UFERSA) — Prof. José Ferdinandy Silva Chagas
> **Apresentação presencial: 09/12/2026 (quarta-feira) — 15 minutos, todos os integrantes falam.**
> **Entrega:** relatório técnico em PDF + link do repositório com o código.

---

## 1. Princípio central
A nota enfatiza a **coerência entre requisitos → modelos UML → código**. Regra de ouro do grupo:

> Todo requisito (RF) deve aparecer em um caso de uso, em pelo menos um diagrama de projeto e em uma funcionalidade implementada. Os diagramas devem refletir o sistema **realmente implementado**, não um sistema idealizado.

## 2. Arquivos de tasks

| Arquivo | Conteúdo |
|---|---|
| `01_etapa1_requisitos.md` | Problema, atores, RFs, regras de negócio |
| `02_etapa2_modelagem_analise.md` | Casos de uso, descrições textuais, classes de análise |
| `03_etapa3_modelagem_projeto.md` | Classes de projeto, sequência, atividades, estados |
| `04_etapa4_implementacao.md` | Setup, arquitetura, código, persistência, interface |
| `05_etapa5_testes_validacao.md` | Cenários de teste, evidências, limitações |
| `06_relatorio_e_apresentacao.md` | Relatório PDF, slides, ensaio, checklist final |

## 3. Escopo proposto (MVP) — ajustem conforme o grupo decidir

**Atores (mín. 2):**
- **Funcionário/Administrador do abrigo** — cadastra animais, analisa solicitações, registra acompanhamento.
- **Adotante (interessado)** — cadastra-se, consulta animais, solicita adoção, acompanha o status.

**Entidades de domínio (mín. 3):** `Animal`, `Adotante`, `SolicitacaoAdocao`, `Funcionario`, `Acompanhamento` (pós-adoção). Opcional: `Abrigo`, `Especie`.

**Fluxo de negócio principal (múltiplos estados):**
`Animal Disponível → Solicitação enviada → Em análise → Aprovada → Adoção concluída → Acompanhamento`

**Ciclos de vida (diagrama de estados):**
- `SolicitacaoAdocao`: Pendente → Em Análise → Aprovada / Rejeitada / Cancelada → Concluída
- (alternativa) `Animal`: Disponível → Reservado → Adotado (ou Indisponível)

## 4. Divisão sugerida de responsabilidades
Ajustem ao número de integrantes. **Todos precisam entender tudo** (a banca pergunta a qualquer um).

| Papel | Responsabilidade principal | Responsável |
|---|---|---|
| Líder / Integrador | Cronograma, repositório, consistência modelos × código, revisão final | **Pedro** |
| Analista de requisitos | Etapa 1 + casos de uso | **Maycon** |
| Modelador de projeto | Diagramas de classes/sequência/atividades/estados | **Pedro** |
| Dev back-end | Domínio, regras de negócio, persistência | **Caio** (Domínio/Persistência) e **Pedro** (Serviços/Controller) |
| Dev front-end/interface | Telas, integração, capturas de tela | **Maycon** |
| QA / Documentação | Testes, relatório PDF, slides | **Caio** |

> Com 3–4 pessoas, acumulem papéis, mas distribuam equilibradamente (o enunciado exige divisão equilibrada).

## 5. Cronograma (hoje = 30/11 → apresentação 09/12)

| Data | Foco | Entregável do dia |
|---|---|---|
| **Seg 30/11** | Kickoff + Etapa 1 | Escopo fechado, atores, RFs, RNs; repositório criado; stack decidida |
| **Ter 01/12** | Etapa 2 | Casos de uso (diagrama + 2 descrições) e classes de análise |
| **Qua 02/12** | Etapa 3 (início) + Implementação (início) | Classes de projeto; esqueleto do projeto + banco |
| **Qui 03/12** | Etapa 3 (fim) + Implementação | Sequência, atividades, estados; CRUDs prontos |
| **Sex 04/12** | Implementação | Fluxo principal de adoção funcionando (regras de negócio) |
| **Sáb 05/12** | Implementação + interface | Interface completa; dados de demonstração (seed) |
| **Dom 06/12** | Etapa 5 + ajuste dos diagramas | Testes executados; diagramas atualizados com o código real |
| **Seg 07/12** | Relatório | Relatório PDF completo (rascunho final) |
| **Ter 08/12** | Slides + ensaio | Slides prontos; ensaio cronometrado (15 min); demo testada |
| **Qua 09/12** | **APRESENTAÇÃO** | Entrega do PDF + link do repo |

> ⚠️ Margem curta: **congelem o escopo hoje** e não adicionem funcionalidades novas após 05/12.

## 6. Ferramentas sugeridas
- **Repositório:** GitHub (branches por feature, PRs revisados por outro membro).
- **UML:** draw.io, StarUML, Lucidchart ou PlantUML/Mermaid (exportar como PNG/SVG em alta resolução).
- **Organização:** Trello/GitHub Projects/Notion com as tasks destes arquivos.
- **Relatório:** Google Docs/Word/LaTeX → exportar PDF.

## 7. Acordos do grupo (preencher hoje)
- [x] Stack definida (linguagem, framework, banco): **Java 17 + Spring Boot 3 (Web, Data JPA, Thymeleaf) + H2 Database (arquivo) + Docker + AWS EC2**
- [x] Padrão de nomes (classes em PT ou EN — **usar o mesmo nos diagramas e no código**): **Português (PT-BR), idêntico aos diagramas do Astah (`Usuario`, `Adotante`, `Funcionario`, `Animal`, `SolicitacaoAdocao`, `Acompanhamento`)**
- [ ] Reunião diária curta (15 min) — horário: ________
- [x] Regras de commit/branch e quem faz o merge: **Branches por etapa/feature e revisão antes do merge na `main`**
