# Etapa 1 — Levantamento e Análise de Requisitos
**Prazo sugerido: 30/11 · Status: ✅ Concluída (`docs/requisitos.md`)**

## ✅ Tasks

### 1.1 Contextualização do problema
- [x] Escrever 1–2 parágrafos descrevendo o problema (ex.: abrigos controlam adoções em planilhas/papel, sem histórico, sem padronização na avaliação, perda de contato com adotantes, animais cadastrados em duplicidade).
- [x] Definir **justificativa** da solução (por que um sistema resolve isso).
- [x] (Opcional) Citar 1–2 dados/fontes reais sobre abandono animal e adoção para dar base ao texto → vão para as *Referências*.

### 1.2 Público-alvo e objetivos
- [x] Descrever o público-alvo (abrigos/ONGs de proteção animal, voluntários, famílias interessadas em adotar).
- [x] Definir **objetivo geral** (1 frase) e **3–4 objetivos específicos**.

### 1.3 Atores (mínimo: 2 com responsabilidades distintas)
- [x] **Adotante** — cadastra-se, consulta animais disponíveis, solicita adoção, cancela solicitação e acompanha status.
- [x] **Funcionário** — gerencia animais e adotantes, analisa solicitações (aprova/rejeita com justificativa), conclui adoção e registra acompanhamento pós-adoção.
- [x] **Administrador** (herda de Funcionário) — possui todas as permissões operacionais do Funcionário e gerencia o quadro de funcionários do abrigo (`RF11` / `RN09`).
- [x] Montar tabela Ator × Responsabilidades (`docs/requisitos.md` — Seção 3).

### 1.4 Requisitos funcionais (mínimo 5, com regras de negócio)
Lista final priorizada com MoSCoW e vinculada ao MVP (`docs/requisitos.md` — Seção 4):

| ID | Requisito | Ator | Prioridade | MVP |
|---|---|---|---|:-:|
| RF01 | Cadastrar, consultar, atualizar e remover/inativar animais | Funcionário | Must | ✅ |
| RF02 | Cadastrar e manter dados do adotante (CRUD) | Adotante/Funcionário | Must | ✅ |
| RF03 | Consultar/filtrar animais disponíveis (espécie, porte, idade máxima) | Adotante | Must | ✅ |
| RF04 | Registrar solicitação de adoção | Adotante | Must | ✅ |
| RF05 | Analisar solicitação (iniciar análise, aprovar/rejeitar com justificativa) | Funcionário | Must | ✅ |
| RF06 | Concluir adoção e atualizar o status do animal | Funcionário | Must | ✅ |
| RF07 | Cancelar solicitação | Adotante | Should | ✅ |
| RF08 | Registrar acompanhamento pós-adoção | Funcionário | Should | ✅ |
| RF09 | Autenticação por perfil (login `ADOTANTE` / `FUNCIONARIO`) | Todos | Should | ✅ |
| RF10 | Histórico/acompanhamento de solicitações do adotante | Adotante | Could | ✅ |

- [x] Revisar a lista: **cada RF precisa ser verificável** (dá para testar).
- [x] Marcar quais RFs **serão implementados no MVP** (todos os RFs RF01–RF10 incluídos no MVP; notificações externas por e-mail/SMS e upload S3 documentados como melhorias futuras).

### 1.5 Regras de negócio (RN)
Consolidado e vinculado aos RFs e métodos do projeto (`docs/requisitos.md` — Seção 5):
- [x] **RN01** — Só animais com status `DISPONIVEL` podem receber solicitação de adoção (`RF03, RF04, RF05`).
- [x] **RN02** — Ao aprovar uma solicitação, o animal passa a `RESERVADO`; ao concluir, `ADOTADO`; se cancelada após aprovação, retorna a `DISPONIVEL` (`RF05, RF06, RF07`).
- [x] **RN03** — Um animal só pode ter **uma solicitação aprovada** por vez; as demais pendentes são rejeitadas/encerradas automaticamente (`RF05`).
- [x] **RN04** — O adotante deve ser maior de 18 anos e ter cadastro completo (CPF, data de nascimento, telefone, endereço) (`RF02, RF04`).
- [x] **RN05** — Rejeição exige justificativa obrigatória (`RF05`).
- [x] **RN06** — Um adotante não pode ter mais de **2** solicitações pendentes simultâneas (`qtdPendentes < 2`) (`RF04`).
- [x] **RN07** — Animal adotado não pode ser excluído fisicamente (apenas inativado com status `INATIVO`) para preservar histórico (`RF01`).
- [x] **RN08** — Acompanhamento pós-adoção só existe para adoções com status `CONCLUIDA` (`RF06, RF08`).
- [x] Numerar as RNs e **vincular cada uma ao(s) RF(s) correspondente(s)**.

## 📦 Entregáveis da etapa
- [x] Texto de contextualização/justificativa/objetivos (`docs/requisitos.md`)
- [x] Tabela de atores (`docs/requisitos.md`)
- [x] Tabela de RFs (ID, descrição, ator, prioridade) (`docs/requisitos.md`)
- [x] Lista de RNs vinculadas aos RFs (`docs/requisitos.md`)
- [x] Decisão de escopo do MVP registrada no repositório (`docs/requisitos.md`)

## ✔️ Critério de pronto
Todos os integrantes leram e concordam com a lista de RFs/RNs. **Esta lista é a fonte de verdade** para os demais artefatos.
