# Modelagem de Análise — Sistema de Adoção de Animais

> **Disciplina:** Análise e Projeto de Sistemas Orientado a Objetos (UFERSA)  
> **Professor:** José Ferdinandy Silva Chagas  
> **Etapa 2:** Modelagem de Análise (Foco no domínio do problema, independente de tecnologia)

---

## 1. Diagrama de Casos de Uso (`UC01`)

![Figura 1 - UC01 - Casos de Uso - Sistema de Adoção de Animais](../astah-diagramas/imagens/UC01%20-%20Casos%20de%20Uso%20-%20Sistema%20de%20Adocao%20de%20Animais.png)

* **Arquivo-fonte Astah:** `astah-diagramas/DIagramas.asta`
* **Imagem exportada:** `astah-diagramas/imagens/UC01 - Casos de Uso - Sistema de Adocao de Animais.png`

### 1.1 Explicação do Diagrama de Casos de Uso
O diagrama **UC01** define a fronteira do **Sistema de Adoção de Animais** e organiza as interações a partir dos três atores do domínio: **Adotante**, **Funcionário** e **Administrador** (que especializa *Funcionário* por herança/generalização).
* Ao **Adotante** cabem os casos de uso voltados à experiência de busca e pedido de adoção: *Cadastrar-se*, *Consultar Animais*, *Solicitar Adocao*, *Cancelar Solicitacao* e *Acompanhar Solicitacao*.
* Ao **Funcionário** cabem os casos de uso operacionais do abrigo: *Gerenciar Animais*, *Gerenciar Adotantes*, *Analisar Solicitacao*, *Concluir Adocao* e *Registrar Acompanhamento*.
* Ao **Administrador** (que herda todos os casos de uso de *Funcionário* via generalização) cabe adicionalmente o caso de uso exclusivo *Gerenciar Funcionarios* (**RF11** / **RN09**).
* O caso de uso *Autenticar-se* é compartilhado pelos atores e reutilizado obrigatoriamente via relacionamento `<<include>>` pelas operações sensíveis de negócio (*Solicitar Adocao*, *Cancelar Solicitacao*, *Analisar Solicitacao*, *Concluir Adocao* e *Gerenciar Funcionarios*).
* Já o caso de uso *Registrar Justificativa de Rejeicao* relaciona-se via `<<extend>>` com *Analisar Solicitacao*, pois representa um comportamento condicional acionado exclusivamente quando a decisão do funcionário durante a análise é a rejeição do pedido (cumprindo a regra **RN05**).

### 1.2 Catálogo Resumido dos Casos de Uso

| Código | Caso de Uso | Ator Principal | Relacionamentos UML | RFs Cobertos |
| :--- | :--- | :--- | :--- | :--- |
| **UC01.1** | Cadastrar-se | Adotante | — | RF02 |
| **UC01.2** | Consultar Animais | Adotante | — | RF03 |
| **UC01.3** | Solicitar Adocao | Adotante | `<<include>>` Autenticar-se | RF04 |
| **UC01.4** | Cancelar Solicitacao | Adotante | `<<include>>` Autenticar-se | RF07 |
| **UC01.5** | Acompanhar Solicitacao | Adotante | — | RF10 |
| **UC01.6** | Gerenciar Animais | Funcionário | — | RF01 |
| **UC01.7** | Gerenciar Adotantes | Funcionário | — | RF02 |
| **UC01.8** | Analisar Solicitacao | Funcionário | `<<include>>` Autenticar-se; `<<extend>>` Registrar Justificativa de Rejeicao | RF05 |
| **UC01.9** | Registrar Justificativa de Rejeicao | Funcionário | `<<extend>>` de Analisar Solicitacao | RF05 |
| **UC01.10** | Concluir Adocao | Funcionário | `<<include>>` Autenticar-se | RF06 |
| **UC01.11** | Registrar Acompanhamento | Funcionário | — | RF08 |
| **UC01.12** | Autenticar-se | Adotante, Funcionário, Administrador | Incluído por UC01.3, UC01.4, UC01.8, UC01.10, UC01.13 | RF09 |
| **UC01.13** | Gerenciar Funcionarios | Administrador (herda de Funcionário) | `<<include>>` Autenticar-se | RF11 |

---

## 2. Descrições Textuais Detalhadas de Casos de Uso

Foram selecionados os dois casos de uso centrais do domínio que concentram as principais regras de negócio e mudanças de estado do sistema: **Solicitar Adoção** e **Analisar Solicitação de Adoção**.

---

### 2.1 Descrição Textual — Caso de Uso: Solicitar Adoção (`UC01.3`)

| Campo | Descrição |
| :--- | :--- |
| **Identificador / Nome** | **UC01.3 — Solicitar Adocao** |
| **Ator Principal** | Adotante |
| **Atores Secundários** | — |
| **Resumo / Objetivo** | Permitir que um adotante autenticado registre formalmente o interesse em adotar um animal disponível no abrigo, gerando uma solicitação com status inicial `PENDENTE` após validação das regras de elegibilidade e disponibilidade. |
| **Caso de Uso Incluído** | `Autenticar-se` (`<<include>>`) |
| **Requisitos e Regras** | **RF04** · **RN01** (Animal disponível), **RN04** (Maioridade >= 18 anos e cadastro completo), **RN06** (Máximo de 2 solicitações pendentes simultâneas) |
| **Pré-condições** | 1. O adotante deve estar cadastrado e autenticado no sistema (`Autenticar-se`).<br>2. O animal desejado deve estar previamente cadastrado no catálogo do abrigo. |
| **Pós-condições (Sucesso)** | 1. Uma nova `SolicitacaoAdocao` é registrada no sistema com status `PENDENTE` e data/hora atual (`dataSolicitacao`).<br>2. A solicitação fica vinculada ao `Adotante` solicitante e ao `Animal` escolhido, disponível na fila de triagem dos funcionários. |
| **Pós-condições (Falha)** | 1. Nenhuma solicitação é criada.<br>2. O estado do animal permanece inalterado e o sistema informa ao adotante a regra de negócio que impediu o registro. |

#### Fluxo Principal (Caminho Feliz)
1. O **Adotante** consulta a listagem de animais disponíveis e seleciona a opção para solicitar a adoção de um animal específico.
2. O **Sistema** verifica a autenticação do adotante (`<<include>> Autenticar-se`).
3. O **Sistema** verifica se o adotante possui idade igual ou superior a 18 anos (**RN04** — `ehMaiorDeIdade()`).
4. O **Sistema** verifica se o adotante possui todos os dados cadastrais obrigatórios preenchidos: CPF, data de nascimento, telefone e endereço (**RN04** — `possuiCadastroCompleto()`).
5. O **Sistema** verifica se o animal selecionado encontra-se com status `DISPONIVEL` (**RN01** — `estaDisponivel()`).
6. O **Sistema** contabiliza as solicitações em aberto (`PENDENTE` ou `EM_ANALISE`) do adotante e confirma que a quantidade atual é inferior a 2 (`qtdPendentes < 2` — **RN06**).
7. O **Sistema** cria e persiste uma nova `SolicitacaoAdocao` com status `PENDENTE` e data/hora da solicitação.
8. O **Sistema** exibe ao adotante a confirmação do registro da solicitação com status `PENDENTE`. O caso de uso é encerrado com sucesso.

#### Fluxos Alternativos (Violações de Regras de Negócio)
* **FA01 — Adotante menor de 18 anos (No passo 3 — RN04):**
  * **3a.** O Sistema identifica que a idade do adotante calculada a partir de `dataNascimento` é inferior a 18 anos.
  * **3b.** O Sistema bloqueia a criação da solicitação e exibe mensagem informando que apenas maiores de 18 anos podem solicitar adoção.
  * **3c.** O caso de uso é encerrado sem criar a solicitação.
* **FA02 — Cadastro do adotante incompleto (No passo 4 — RN04):**
  * **4a.** O Sistema identifica que um ou mais campos obrigatórios do adotante (CPF, data de nascimento, telefone ou endereço) estão ausentes.
  * **4b.** O Sistema bloqueia a solicitação e orienta o adotante a completar seu cadastro antes de prosseguir.
  * **4c.** O caso de uso é encerrado.
* **FA03 — Animal não está disponível (No passo 5 — RN01):**
  * **5a.** O Sistema verifica que o status do animal é diferente de `DISPONIVEL` (por exemplo, `RESERVADO`, `ADOTADO` ou `INATIVO`).
  * **5b.** O Sistema recusa o pedido e exibe mensagem informando que o animal não está disponível para novas solicitações.
  * **5c.** O caso de uso é encerrado.
* **FA04 — Limite de solicitações pendentes atingido (No passo 6 — RN06):**
  * **6a.** O Sistema identifica que o adotante já possui 2 solicitações ativas em status `PENDENTE` ou `EM_ANALISE`.
  * **6b.** O Sistema impede o novo registro e informa o limite máximo de 2 solicitações simultâneas em aberto por adotante.
  * **6c.** O caso de uso é encerrado.

#### Fluxos de Exceção
* **FE01 — Erro de persistência ao salvar solicitação (No passo 7):**
  * **7a.** Ocorre uma falha técnica de comunicação ou gravação no repositório de dados.
  * **7b.** O Sistema desfaz a operação, registra o erro e exibe uma mensagem amigável solicitando que o adotante tente novamente.

---

### 2.2 Descrição Textual — Caso de Uso: Analisar Solicitação de Adoção (`UC01.8`)

| Campo | Descrição |
| :--- | :--- |
| **Identificador / Nome** | **UC01.8 — Analisar Solicitacao** |
| **Ator Principal** | Funcionário |
| **Atores Secundários** | — |
| **Resumo / Objetivo** | Permitir que um funcionário do abrigo avalie uma solicitação de adoção, colocando-a em análise (`EM_ANALISE`) e decidindo por sua aprovação (`APROVADA`, reservando o animal e encerrando pedidos concorrentes) ou rejeição (`REJEITADA`, mediante justificativa obrigatória). |
| **Casos de Uso Relacionados** | `Autenticar-se` (`<<include>>`) · `Registrar Justificativa de Rejeicao` (`<<extend>>`) |
| **Requisitos e Regras** | **RF05** · **RN01** (Animal disponível), **RN02** (Animal passa a `RESERVADO`), **RN03** (Exclusividade de aprovação e encerramento automático das demais pendentes), **RN05** (Justificativa obrigatória na rejeição) |
| **Pré-condições** | 1. O funcionário deve estar autenticado no sistema com perfil `FUNCIONARIO`.<br>2. Deve existir uma `SolicitacaoAdocao` registrada com status `PENDENTE` (ou já `EM_ANALISE`). |
| **Pós-condições (Sucesso - Aprovação)** | 1. A solicitação analisada passa para o status `APROVADA`, registrando o `Funcionario` analista e a `dataAnalise`.<br>2. O `Animal` vinculado tem seu status alterado para `RESERVADO` (**RN02**).<br>3. Todas as demais solicitações pendentes para o mesmo animal são encerradas/rejeitadas automaticamente (**RN03**). |
| **Pós-condições (Sucesso - Rejeição)** | 1. A solicitação analisada passa para o status `REJEITADA`, registrando o `Funcionario` analista, a `dataAnalise` e a `justificativaRejeicao` (**RN05**).<br>2. O `Animal` permanece com seu status atual (`DISPONIVEL`). |
| **Pós-condições (Falha)** | 1. A decisão de aprovação/rejeição não é efetivada e o sistema exibe a mensagem de erro correspondente à regra violada. |

#### Fluxo Principal (Aprovação da Solicitação)
1. O **Funcionário** acessa o painel de solicitações de adoção e seleciona uma solicitação para avaliação.
2. O **Sistema** valida a autenticação do funcionário (`<<include>> Autenticar-se`).
3. O **Sistema** vincula o funcionário como analista responsável e atualiza o status da solicitação para `EM_ANALISE` (`iniciarAnalise(func)`).
4. O **Funcionário** avalia os dados do adotante e do animal e escolhe a opção **Aprovar Solicitação**.
5. O **Sistema** verifica que o animal vinculado encontra-se `DISPONIVEL` (**RN01** / **RN02**).
6. O **Sistema** atualiza o status da solicitação para `APROVADA` e registra a data/hora da análise (`dataAnalise`).
7. O **Sistema** altera o status do animal para `RESERVADO` (`animal.reservar()` — **RN02**) e persiste a atualização do animal.
8. O **Sistema** busca todas as outras solicitações pendentes (`PENDENTE` ou `EM_ANALISE`) para o mesmo animal e as encerra/rejeita automaticamente (**RN03** — `encerrarDemaisPendentes()`).
9. O **Sistema** salva a solicitação aprovada e exibe a confirmação de aprovação (`APROVADA`) ao funcionário. O caso de uso é encerrado.

#### Fluxos Alternativos
* **FA01 — Funcionário decide Rejeitar a solicitação (`<<extend>> Registrar Justificativa de Rejeicao` — No passo 4 — RN05):**
  * **4a.** Após iniciar a análise, o **Funcionário** seleciona a opção **Rejeitar Solicitação** e informa o texto da justificativa de rejeição.
  * **4b.** O **Sistema** valida que a justificativa foi preenchida e não está em branco (**RN05**).
  * **4c.** O **Sistema** atualiza o status da solicitação para `REJEITADA`, armazena a `justificativaRejeicao`, o funcionário analista e a `dataAnalise` (`rejeitar(func, justificativa)`).
  * **4d.** O **Sistema** persiste a solicitação e exibe a confirmação de rejeição (`REJEITADA`) ao funcionário. O caso de uso é encerrado.
* **FA02 — Tentativa de rejeição sem justificativa (No passo 4b — RN05):**
  * **4b.1.** O Sistema detecta que o campo de justificativa está vazio ou em branco.
  * **4b.2.** O Sistema impede a rejeição e exibe mensagem de erro exigindo o preenchimento da justificativa obrigatória (**RN05**).
  * **4b.3.** O fluxo retorna para que o funcionário informe a justificativa.
* **FA03 — Animal já reservado ou indisponível no momento da aprovação (No passo 5 — RN01 / RN03):**
  * **5a.** O Sistema identifica que o animal não está mais `DISPONIVEL` (por exemplo, outra solicitação foi aprovada antes).
  * **5b.** O Sistema bloqueia a aprovação e informa ao funcionário que o animal já possui reserva ou adoção ativa.

#### Fluxos de Exceção
* **FE01 — Falha de persistência durante aprovação e reserva (Nos passos 7–9):**
  * **9a.** Caso ocorra falha ao atualizar o banco de dados, a transação é revertida para evitar inconsistência entre o status da solicitação e o status do animal, exibindo mensagem de erro ao funcionário.

---

## 3. Diagrama de Classes de Análise (`CA01`)

![Figura 2 - CA01 - Classes de Análise](../astah-diagramas/imagens/CA01%20-%20Classes%20de%20Analise.png)

* **Arquivo-fonte Astah:** `astah-diagramas/DIagramas.asta`
* **Imagem exportada:** `astah-diagramas/imagens/CA01 - Classes de Analise.png`

### 3.1 Explicação das Classes Conceituais e Relacionamentos
O diagrama **CA01** representa o modelo conceitual do domínio da aplicação, capturando as entidades de negócio, seus atributos conceituais e suas associações com multiplicidades, sem acoplamento a tecnologias ou camadas de infraestrutura:

1. **`Usuario` (Superclasse Conceitual):**
   * Representa qualquer pessoa que interage de forma identificada com o sistema, concentrando os atributos comuns `nome` e `email`.
   * Especializa-se por **herança (generalização)** nas subclasses **`Adotante`** e **`Funcionario`**.
2. **`Adotante` (Subclasse de `Usuario`):**
   * Representa o candidato interessado em adotar animais. Possui os atributos específicos de triagem: `cpf`, `dataNascimento`, `telefone` e `endereco` (necessários para validar a **RN04**).
   * **Relacionamento *solicita*:** Um `Adotante` (`1`) pode realizar zero ou várias `SolicitacaoAdocao` (`0..*`).
3. **`Funcionario` (Subclasse de `Usuario`):**
   * Representa o colaborador do abrigo responsável pela gestão dos animais, análise das solicitações e acompanhamento pós-adoção. Possui `matricula` e `cargo`.
   * **Relacionamento *analisa*:** Um `Funcionario` (`0..1`) analisa zero ou várias `SolicitacaoAdocao` (`0..*`) — a multiplicidade `0..1` no lado do funcionário indica que uma solicitação recém-criada (`PENDENTE`) ainda não possui analista atribuído até entrar em análise.
   * **Relacionamento *registra*:** Um `Funcionario` (`1`) registra zero ou vários `Acompanhamento` (`0..*`).
4. **`Animal`:**
   * Representa o animal acolhido pelo abrigo, contendo seus dados de identificação e perfil: `nome`, `especie`, `raca`, `idade`, `porte`, `sexo`, `descricao` e `status`.
   * **Relacionamento *refere-se a*:** Cada `SolicitacaoAdocao` (`0..*`) refere-se obrigatoriamente a um único `Animal` (`1`), enquanto um animal pode receber várias solicitações ao longo do tempo.
5. **`SolicitacaoAdocao`:**
   * Classe central do fluxo de negócio que conecta o `Adotante`, o `Animal` e o `Funcionario` analista. Registra `dataSolicitacao`, `status`, `justificativaRejeicao`, `dataAnalise` e `dataConclusao`.
   * **Relacionamento *possui*:** Uma `SolicitacaoAdocao` (`1`) concluída pode possuir zero ou vários registros de `Acompanhamento` (`0..*`).
6. **`Acompanhamento`:**
   * Representa os registros de monitoramento pós-adoção vinculados a uma solicitação concluída (**RN08**) e realizados por um funcionário, contendo `dataRegistro`, `condicaoAnimal` e `observacoes`.

---

## 4. Matriz de Rastreabilidade e Consistência (Análise: Requisitos ↔ Casos de Uso ↔ Classes ↔ Regras)

A tabela abaixo comprova que **100% dos Requisitos Funcionais (`RF01` a `RF10`) e Regras de Negócio (`RN01` a `RN08`)** estão cobertos pelos Casos de Uso (`UC01`) e pelas Classes de Análise (`CA01`):

| RF | Descrição Resumida | Caso(s) de Uso (`UC01`) | Classes de Análise Envolvidas (`CA01`) | Regras de Negócio Vinculadas |
| :--- | :--- | :--- | :--- | :--- |
| **RF01** | Cadastrar, consultar, atualizar e remover/inativar animais | `Gerenciar Animais` | `Funcionario`, `Animal` | **RN07** (Animal adotado não pode ser excluído, apenas inativado) |
| **RF02** | Cadastrar e manter dados do adotante (CRUD) | `Cadastrar-se`, `Gerenciar Adotantes` | `Usuario`, `Adotante`, `Funcionario` | **RN04** (Dados completos e maioridade exigidos para adoção) |
| **RF03** | Consultar/filtrar animais disponíveis (espécie, porte, idade) | `Consultar Animais` | `Adotante`, `Animal` | **RN01** (Exibir animais disponíveis para adoção) |
| **RF04** | Registrar solicitação de adoção | `Solicitar Adocao`, `Autenticar-se` | `Adotante`, `Animal`, `SolicitacaoAdocao` | **RN01** (Animal disponível), **RN04** (Adotante >= 18 e cadastro completo), **RN06** (Máx. 2 solicitações pendentes) |
| **RF05** | Analisar solicitação (iniciar análise, aprovar ou rejeitar com justificativa) | `Analisar Solicitacao`, `Registrar Justificativa de Rejeicao`, `Autenticar-se` | `Funcionario`, `SolicitacaoAdocao`, `Animal` | **RN01**, **RN02** (Reserva do animal), **RN03** (Aprovação única e encerramento das demais pendentes), **RN05** (Justificativa obrigatória) |
| **RF06** | Concluir adoção e atualizar o status do animal | `Concluir Adocao`, `Autenticar-se` | `Funcionario`, `SolicitacaoAdocao`, `Animal` | **RN02** (Solicitação passa a `CONCLUIDA` e animal a `ADOTADO`) |
| **RF07** | Cancelar solicitação de adoção | `Cancelar Solicitacao`, `Autenticar-se` | `Adotante`, `SolicitacaoAdocao`, `Animal` | **RN02** (Se estava aprovada/reservada, animal volta a `DISPONIVEL`) |
| **RF08** | Registrar acompanhamento pós-adoção | `Registrar Acompanhamento` | `Funcionario`, `SolicitacaoAdocao`, `Acompanhamento`, `Animal` | **RN08** (Acompanhamento permitido apenas para adoções concluídas) |
| **RF09** | Autenticação por perfil (`ADOTANTE` / `FUNCIONARIO` / `ADMINISTRADOR`) | `Autenticar-se` | `Usuario`, `Adotante`, `Funcionario` | — |
| **RF10** | Histórico e acompanhamento de solicitações do adotante | `Acompanhar Solicitacao` | `Adotante`, `SolicitacaoAdocao`, `Animal` | **RN05** (Exibição da justificativa em caso de rejeição) |
| **RF11** | Cadastrar e remover funcionários do abrigo | `Gerenciar Funcionarios`, `Autenticar-se` | `Usuario`, `Funcionario` | **RN09** (Restrito ao perfil `ADMINISTRADOR`) |
