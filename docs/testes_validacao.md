# Verificação e Validação — Sistema de Adoção de Animais

> **Disciplina:** Análise e Projeto de Sistemas Orientado a Objetos (UFERSA)  
> **Professor:** José Ferdinandy Silva Chagas  
> **Etapa 5:** Verificação e Validação (Cenários de Teste Funcional `CT01`–`CT11`, Auditoria Modelos × Código, Limitações e Matriz Final de Rastreabilidade)

---

## 1. Planejamento e Execução dos Cenários de Teste Funcional

Foram planejados e executados **11 cenários de teste funcional (`CT01` a `CT11`)** — superando o mínimo exigido de 3 cenários — tanto via interface web quanto automatizados na classe JUnit 5 [`AdocaoRegrasNegocioTest.java`](../src/test/java/br/edu/ufersa/aps/adocao/AdocaoRegrasNegocioTest.java), cobrindo o fluxo principal e todas as regras de negócio (`RN01` a `RN09`).

| ID | Funcionalidade / Regra Avaliada | Dados de Entrada | Resultado Esperado | Resultado Obtido | Status |
| :--- | :--- | :--- | :--- | :--- | :---: |
| **CT01** | **Solicitar adoção de animal disponível** (`RF04`, `RN01`, `RN04`) | Adotante `Maria Fernanda` (28 anos, cadastro completo) + Animal `Thor` (`DISPONIVEL`) | Solicitação criada com status `PENDENTE` e `dataSolicitacao` preenchida. | Solicitação `#4` registrada com status `PENDENTE`; alerta verde exibido na tela. | ✅ **Aprovado** |
| **CT02** | **Bloquear solicitação de animal indisponível** (`RF04`, `RN01`) | Adotante válido `Maria Fernanda` + Animal `Simba` (status `ADOTADO`) | Sistema bloqueia a operação com `RegraNegocioException("RN01")` e informa indisponibilidade. | Operação recusada com mensagem `[RN01] O animal 'Simba' não está disponível para adoção (status atual: ADOTADO - RN01).` | ✅ **Aprovado** |
| **CT03** | **Aprovar solicitação, reservar animal e encerrar pendentes concorrentes** (`RF05`, `RN02`, `RN03`) | Duas solicitações `PENDENTE` (`Maria` e `João`) para `Thor`; Funcionária `Ana Clara` aprova a de `Maria`. | Solicitação de `Maria` passa a `APROVADA`; `Thor` passa a `RESERVADO` (`RN02`); solicitação de `João` passa automaticamente a `REJEITADA` (`RN03`). | Solicitação de `Maria` marcada como `APROVADA`, `Thor` atualizado para `RESERVADO` e pedido concorrente de `João` encerrado com motivo automático da `RN03`. | ✅ **Aprovado** |
| **CT04** | **Bloquear rejeição de solicitação sem justificativa** (`RF05`, `RN05`) | Solicitação `PENDENTE`/`EM_ANALISE` + Funcionária aciona "Rejeitar" com campo justificativa em branco (`""`). | Sistema bloqueia a rejeição e exige justificativa obrigatória (`RN05`). | Lançada `RegraNegocioException("RN05")`; tela exibe alerta `[RN05] A justificativa de rejeição é obrigatória (RN05).` e mantém a solicitação em análise. | ✅ **Aprovado** |
| **CT05** | **Concluir adoção aprovada** (`RF06`, `RN02`) | Solicitação `APROVADA` (Animal `Mel` em status `RESERVADO`) + Funcionária `Ana Clara` aciona "Concluir Adoção". | Solicitação muda para `CONCLUIDA` com `dataConclusao` registrada; animal `Mel` muda para `ADOTADO`. | Solicitação atualizada para `CONCLUIDA` e animal `Mel` atualizado para `ADOTADO`. | ✅ **Aprovado** |
| **CT06** | **Bloquear exclusão física de animal já adotado** (`RF01`, `RN07`) | Animal `Simba` com status `ADOTADO` + Funcionária aciona botão "Excluir". | Exclusão física bloqueada pela `RN07` para preservar histórico de adoção e acompanhamentos. | Lançada `RegraNegocioException("RN07")`; alerta vermelho orienta o uso da inativação (`INATIVO`) para preservar o histórico. | ✅ **Aprovado** |
| **CT07** | **Bloquear solicitação de adotante menor de 18 anos ou com cadastro incompleto** (`RF02`, `RF04`, `RN04`) | Adotante `Lucas Menor` (16 anos) ou `Beatriz Cadastro Incompleto` (sem CPF/endereço) tenta solicitar `Luna` (`DISPONIVEL`). | Sistema bloqueia a solicitação na verificação `ehMaiorDeIdade()` / `possuiCadastroCompleto()` (`RN04`). | Solicitação recusada com mensagem `[RN04] O adotante deve ser maior de 18 anos para solicitar adoção (RN04).` / `[RN04] O adotante deve possuir cadastro completo...` | ✅ **Aprovado** |
| **CT08** | **Bloquear 3ª solicitação pendente simultânea do mesmo adotante** (`RF04`, `RN06`) | Adotante `Maria` já com 2 solicitações `PENDENTE` (`Thor` e `Luna`) tenta solicitar `Max` (`DISPONIVEL`). | Sistema verifica `contarPendentesPorAdotante() >= 2` e bloqueia a 3ª solicitação (`RN06`). | Solicitação bloqueada com alerta `[RN06] O adotante já possui 2 solicitações pendentes. O limite máximo simultâneo é de 2 solicitações (RN06).` | ✅ **Aprovado** |
| **CT09** | **Cancelar solicitação aprovada e retornar animal para disponível** (`RF07`, `RN02`) | Solicitação `APROVADA` de `Maria` para `Mel` (`RESERVADO`) + Adotante aciona "Cancelar". | Solicitação passa a `CANCELADA` e animal `Mel` retorna para `DISPONIVEL` (`animal.disponibilizar()`). | Solicitação marcada como `CANCELADA` e `Mel` voltou imediatamente a aparecer no catálogo de animais `DISPONIVEL`. | ✅ **Aprovado** |
| **CT10** | **Registrar acompanhamento pós-adoção apenas em adoção concluída** (`RF08`, `RN08`) | 1) Tentativa em solicitação `PENDENTE`; 2) Registro na solicitação `CONCLUIDA` de `Simba` por `Carlos Eduardo`. | 1) Bloqueado pela `RN08`; 2) `Acompanhamento` criado com data, condição e observações. | 1) Alerta `[RN08] Acompanhamento pós-adoção só pode ser registrado para adoções concluídas`; 2) Registro salvo e listado com sucesso. | ✅ **Aprovado** |
| **CT11** | **Gerenciar funcionários restrito ao perfil Administrador** (`RF11`, `RN09`) | 1) Funcionário comum (`Carlos`) tenta cadastrar funcionário; 2) Administradora (`Ana Clara`) cadastra e remove novo funcionário. | 1) Bloqueado pela `RN09`; 2) Novo funcionário cadastrado e removido com sucesso. | 1) Lançada `RegraNegocioException("RN09")`; 2) Cadastro e remoção concluídos com sucesso pela Administradora. | ✅ **Aprovado** |

---

## 2. Verificação de Consistência: Modelos UML × Implementação Real

Foi realizada a auditoria cruzada entre os 9 diagramas do Astah (`astah-diagramas/imagens/`) e o código Java implementado (`src/main/java/br/edu/ufersa/aps/adocao/`):

1. **Casos de Uso (`UC01`) vs. Interface e Rotas (`index.html` / `AdocaoController`):**
   * Todos os 12 casos de uso possuem formulário/ação dedicada na interface web e endpoint correspondente no `AdocaoController`.
2. **Diagramas de Classes de Projeto (`CP01` e `CP02`) vs. Classes Java:**
   * Nomes de classes, atributos, tipos e métodos públicos coincidem integralmente (`Usuario`, `Adotante`, `Funcionario`, `Animal`, `SolicitacaoAdocao`, `Acompanhamento`, `AdocaoController`, `AdocaoService`, `AnimalService`, `AcompanhamentoService`, `AnimalRepository`, `AdotanteRepository`, `SolicitacaoRepository`, `AcompanhamentoRepository`).
3. **Diagramas de Sequência (`SD01` e `SD02`) vs. Fluxo de Chamadas:**
   * `AdocaoService.solicitar()` executa na ordem exata de `SD01`: `ehMaiorDeIdade()` → `possuiCadastroCompleto()` → `estaDisponivel()` → `contarPendentesPorAdotante()` → `salvar()`.
   * `AdocaoService.aprovar()` e `rejeitar()` executam na ordem exata de `SD02`: `iniciarAnalise()` → `aprovar()` → `reservar()` → `salvar(animal)` → `buscarPendentesPorAnimal()` → `encerrarDemaisPendentes()` → `salvar(solicitacao)`.
4. **Diagramas de Máquina de Estados (`SM01` e `SM02`) vs. Enums e Transições:**
   * `StatusSolicitacao` contém exatamente `{PENDENTE, EM_ANALISE, APROVADA, REJEITADA, CANCELADA, CONCLUIDA}`.
   * `StatusAnimal` contém exatamente `{DISPONIVEL, RESERVADO, ADOTADO, INATIVO}`.
   * Todas as transições inválidas lançam `RegraNegocioException`.

---

## 3. Limitações Conhecidas e Melhorias Futuras

Conforme exigido no edital do trabalho, registram-se de forma transparente as decisões de escopo do MVP, limitações técnicas e evoluções futuras:

1. **Requisitos Funcionais do Escopo:** Todos os requisitos funcionais planejados (`RF01` a `RF11`) e todas as regras de negócio (`RN01` a `RN09`) foram integralmente implementados no MVP.
2. **Limitações Técnicas do MVP:**
   * **Notificação ao adotante (Atividade paralela em `AD01`):** No MVP, a notificação ao adotante sobre aprovação ou rejeição ocorre por meio da atualização imediata do painel *"Minhas Solicitações"* na interface do sistema (com badge de status e justificativa), sem envio externo de e-mail (SMTP) ou SMS/WhatsApp.
   * **Autenticação simplificada (`RF09`):** Implementou-se autenticação por e-mail/senha na entidade `Usuario.autenticar()` associada à sessão HTTP (`HttpSession`) e um seletor rápido de perfil na barra superior para agilizar a demonstração de 15 minutos perante a banca, sem uso de tokens JWT ou Spring Security completo.
   * **Fotos dos animais:** O cadastro de animais foca nos atributos estruturados do domínio (`CP01`), sem upload de arquivos binários de imagem para bucket S3.
3. **Melhorias Futuras:**
   * Integração com **Amazon SES / SNS** para disparo real de e-mails e SMS quando o status da solicitação mudar.
   * Armazenamento de fotos dos animais no **Amazon S3**.
   * Emissão automática do Termo de Adoção Responsável assinado digitalmente em PDF ao concluir a adoção (`RF06`).

---

## 4. Matriz Final de Rastreabilidade (Requisitos ↔ Casos de Uso ↔ Classes/Métodos ↔ Testes ↔ Status)

| RF | Caso de Uso (`UC01`) |Regras (`RN`) | Classes e Métodos Principais (`CP01`/`CP02`/`SD01`/`SD02`) | Cenário(s) de Teste | Implementado? |
| :--- | :--- | :--- | :--- | :---: | :---: |
| **RF01** | `Gerenciar Animais` | `RN07` | `AnimalService.cadastrar()`, `atualizar()`, `removerOuInativar()`, `Animal.inativar()` | **CT06** | ✅ Sim |
| **RF02** | `Cadastrar-se`, `Gerenciar Adotantes` | `RN04` | `Adotante.ehMaiorDeIdade()`, `Adotante.possuiCadastroCompleto()`, `AdocaoController.cadastrarAdotante()` | **CT01, CT07** | ✅ Sim |
| **RF03** | `Consultar Animais` | `RN01` | `AdocaoController.listarAnimaisDisponiveis()`, `AnimalService.listarDisponiveis()` | **CT01** | ✅ Sim |
| **RF04** | `Solicitar Adocao` | `RN01`, `RN04`, `RN06` | `AdocaoController.solicitarAdocao()`, `AdocaoService.solicitar()`, `SolicitacaoRepository.contarPendentesPorAdotante()` | **CT01, CT02, CT07, CT08** | ✅ Sim |
| **RF05** | `Analisar Solicitacao`, `Registrar Justificativa de Rejeicao` | `RN01`, `RN02`, `RN03`, `RN05` | `AdocaoController.analisarSolicitacao()`, `AdocaoService.iniciarAnalise()`, `aprovar()`, `rejeitar()`, `SolicitacaoAdocao.aprovar()`, `rejeitar()`, `Animal.reservar()` | **CT03, CT04** | ✅ Sim |
| **RF06** | `Concluir Adocao` | `RN02` | `AdocaoController.concluirAdocao()`, `AdocaoService.concluir()`, `SolicitacaoAdocao.concluir()`, `Animal.marcarAdotado()` | **CT05** | ✅ Sim |
| **RF07** | `Cancelar Solicitacao` | `RN02` | `AdocaoService.cancelar()`, `SolicitacaoAdocao.cancelar()`, `Animal.disponibilizar()` | **CT09** | ✅ Sim |
| **RF08** | `Registrar Acompanhamento` | `RN08` | `AdocaoController.registrarAcompanhamento()`, `AcompanhamentoService.registrar()`, `Acompanhamento.registrarObservacao()` | **CT10** | ✅ Sim |
| **RF09** | `Autenticar-se` | — | `Usuario.autenticar()`, `AdocaoController.autenticar()`, `logout()` | **CT01–CT11** | ✅ Sim |
| **RF10** | `Acompanhar Solicitacao` | `RN05` | `AdocaoService.listarPorAdotante()` | **CT01, CT03, CT04, CT09** | ✅ Sim |
| **RF11** | `Gerenciar Funcionarios` | `RN09` | `Funcionario.isAdministrador()`, `AdocaoController.cadastrarFuncionario()`, `AdocaoController.removerFuncionario()` | **CT11** | ✅ Sim |
