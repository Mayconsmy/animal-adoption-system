# Etapa 5 — Verificação e Validação
**Prazo sugerido: 06/12 · Status: ✅ Concluída (`docs/testes_validacao.md` + `AdocaoRegrasNegocioTest.java`)**

> Mínimo exigido: **3 cenários de teste funcional**. Foram planejados, automatizados e documentados **11 cenários (`CT01` a `CT11`)** cobrindo todas as regras de negócio (`RN01` a `RN09`).

## ✅ Tasks

### 5.1 Planejar e executar cenários (`docs/testes_validacao.md` — Seção 1)
- [x] Escolher cenários que cobrem o fluxo principal **e** regras de negócio.
- [x] Preencher a tabela completa com resultado esperado × resultado obtido × status.

| ID | Funcionalidade | Dados de entrada | Resultado esperado | Resultado obtido | Status |
|---|---|---|---|---|:-:|
| CT01 | Solicitar adoção de animal disponível (`RF04`, `RN01`, `RN04`) | Adotante válido (`Maria`) + animal `DISPONIVEL` (`Thor`) | Solicitação criada com status `PENDENTE` | Solicitação criada com status `PENDENTE` e data registrada | ✅ |
| CT02 | Solicitar adoção de animal indisponível (`RN01`) | Animal `ADOTADO` (`Simba`) | Sistema bloqueia e exibe mensagem `[RN01]` | Bloqueado com `RegraNegocioException("RN01")` e alerta na interface | ✅ |
| CT03 | Aprovar solicitação (`RF05`, `RN02`, `RN03`) | 2 solicitações `PENDENTE` para `Thor`; aprovar 1ª | Status `APROVADA`; animal `RESERVADO`; outra pendente encerrada (`REJEITADA`) | Aprovada, `Thor` reservado e pedido concorrente encerrado pela `RN03` | ✅ |
| CT04 | Rejeitar sem justificativa (`RN05`) | Rejeição com campo justificativa vazio | Sistema exige justificativa obrigatória | Bloqueado com `RegraNegocioException("RN05")` | ✅ |
| CT05 | Concluir adoção (`RF06`, `RN02`) | Solicitação `APROVADA` (`Mel`) | Animal `ADOTADO`; solicitação `CONCLUIDA` | `Mel` marcada como `ADOTADO` e solicitação `CONCLUIDA` | ✅ |
| CT06 | Excluir animal já adotado (`RN07`) | Animal `ADOTADO` (`Simba`) | Exclusão física bloqueada | Bloqueado com `RegraNegocioException("RN07")`, preservando histórico | ✅ |
| CT07 | Solicitação por adotante menor de 18 ou cadastro incompleto (`RN04`) | `Lucas Menor` (16 anos) / `Beatriz` (sem CPF/endereço) | Solicitação recusada pela `RN04` | Bloqueado com `RegraNegocioException("RN04")` | ✅ |
| CT08 | 3ª solicitação pendente simultânea do mesmo adotante (`RN06`) | Adotante já com 2 solicitações `PENDENTE` | Sistema bloqueia a 3ª solicitação | Bloqueado com `RegraNegocioException("RN06")` | ✅ |
| CT09 | Cancelar solicitação aprovada (`RF07`, `RN02`) | Solicitação `APROVADA` + ação cancelar | Solicitação `CANCELADA` e animal volta a `DISPONIVEL` | Cancelada e animal retornou a `DISPONIVEL` | ✅ |
| CT10 | Registrar acompanhamento pós-adoção (`RF08`, `RN08`) | 1) Solicitação `PENDENTE`; 2) Solicitação `CONCLUIDA` | 1) Bloqueado (`RN08`); 2) Acompanhamento salvo | 1) Bloqueado com `[RN08]`; 2) Registro salvo com sucesso | ✅ |

### 5.2 Executar e registrar
- [x] Executar cada cenário e validar lógica de domínio.
- [x] Registrar o **resultado obtido** em `docs/testes_validacao.md`.
- [x] Automatizar os 11 cenários com JUnit 5 em `src/test/java/br/edu/ufersa/aps/adocao/AdocaoRegrasNegocioTest.java`.

### 5.3 Verificar consistência modelos × implementação
- [x] Revisar casos de uso (`UC01`) vs telas/rotas implementadas (`index.html` / `AdocaoController`).
- [x] Revisar diagramas de classes (`CP01`, `CP02`) e sequência (`SD01`, `SD02`) vs código real (100% compatíveis).
- [x] Revisar diagramas de estados (`SM01`, `SM02`) vs transições permitidas no código.
- [x] Revisar matriz de rastreabilidade (`RF ↔ UC ↔ classes ↔ código ↔ teste`).

### 5.4 Documentar limitações (`docs/testes_validacao.md` — Seção 3)
- [x] Documentar escopo implementado (100% dos RFs `RF01`–`RF11` e `RN01`–`RN09`).
- [x] Listar limitações técnicas do MVP (notificação via status na interface sem servidor SMTP externo, autenticação simplificada em sessão, sem upload de fotos em S3).
- [x] Propor melhorias futuras (Amazon SES/SNS, Amazon S3, geração de Termo de Adoção em PDF).

## 🔗 Matriz final de rastreabilidade (Completa em `docs/testes_validacao.md` — Seção 4)

| RF | UC | Classes/Métodos | Teste | Implementado? |
|---|---|---|---|:---:|
| RF01 | Gerenciar Animais | `AnimalService.cadastrar()`, `atualizar()`, `removerOuInativar()`, `Animal.inativar()` | CT06 | ✅ |
| RF02 | Cadastrar-se / Gerenciar Adotantes | `Adotante.ehMaiorDeIdade()`, `possuiCadastroCompleto()` | CT01, CT07 | ✅ |
| RF03 | Consultar Animais | `AdocaoController.listarAnimaisDisponiveis()`, `AnimalService.listarDisponiveis()` | CT01 | ✅ |
| RF04 | Solicitar Adocao | `AdocaoService.solicitar()`, `SolicitacaoRepository.contarPendentesPorAdotante()` | CT01, CT02, CT07, CT08 | ✅ |
| RF05 | Analisar Solicitacao / Justificativa | `AdocaoService.iniciarAnalise()`, `aprovar()`, `rejeitar()`, `SolicitacaoAdocao.aprovar()`, `rejeitar()`, `Animal.reservar()` | CT03, CT04 | ✅ |
| RF06 | Concluir Adocao | `AdocaoService.concluir()`, `SolicitacaoAdocao.concluir()`, `Animal.marcarAdotado()` | CT05 | ✅ |
| RF07 | Cancelar Solicitacao | `AdocaoService.cancelar()`, `SolicitacaoAdocao.cancelar()`, `Animal.disponibilizar()` | CT09 | ✅ |
| RF08 | Registrar Acompanhamento | `AcompanhamentoService.registrar()`, `Acompanhamento.registrarObservacao()` | CT10 | ✅ |
| RF09 | Autenticar-se | `Usuario.autenticar()`, `AdocaoController.loginPorCredenciais()` | CT01–CT11 | ✅ |
| RF10 | Acompanhar Solicitacao | `AdocaoService.listarPorAdotante()` | CT01, CT03, CT04, CT09 | ✅ |

## 📦 Entregáveis
- [x] Tabela de cenários preenchida (`docs/testes_validacao.md`)
- [x] Testes unitários/integração JUnit 5 (`src/test/java/br/edu/ufersa/aps/adocao/AdocaoRegrasNegocioTest.java`)
- [x] Matriz final de rastreabilidade (`docs/testes_validacao.md`)
- [x] Seção de limitações e melhorias futuras (`docs/testes_validacao.md`)
