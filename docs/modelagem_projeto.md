# Modelagem de Projeto — Sistema de Adoção de Animais

> **Disciplina:** Análise e Projeto de Sistemas Orientado a Objetos (UFERSA)  
> **Professor:** José Ferdinandy Silva Chagas  
> **Etapa 3:** Modelagem de Projeto (Arquitetura, Classes de Projeto, Sequência, Atividades, Estados e Princípios OO)

---

## 1. Arquitetura em Camadas do Sistema

O projeto adota uma **Arquitetura em Camadas** alinhada ao padrão MVC/DDD simplificado em **Java 17 + Spring Boot 3**, separando claramente responsabilidades de interface, controle, lógica de negócio, modelo de domínio rico e persistência:

```mermaid
flowchart TD
    UI["Camada de Apresentação / Interface Web (Thymeleaf + Bootstrap 5)"]
    CTRL["Camada de Controle (AdocaoController)"]
    SVC["Camada de Aplicação / Serviços (AdocaoService, AnimalService, AcompanhamentoService)"]
    DOM["Camada de Domínio (Usuario, Adotante, Funcionario, Animal, SolicitacaoAdocao, Acompanhamento + Enums)"]
    REPO["Camada de Persistência / Repositórios (AnimalRepository, AdotanteRepository, SolicitacaoRepository, AcompanhamentoRepository)"]
    DB[("Banco de Dados Relacional (H2 Database)")]

    UI --> CTRL
    CTRL --> SVC
    SVC --> DOM
    SVC --> REPO
    REPO --> DOM
    REPO --> DB
```

* **Apresentação / Interface (`templates/`):** Páginas HTML renderizadas com Thymeleaf para os perfis `ADOTANTE` e `FUNCIONARIO`.
* **Controle (`controller`):** `AdocaoController` recebe as requisições da interface e delega a execução para a camada de serviços.
* **Serviços (`service`):** `AdocaoService`, `AnimalService` e `AcompanhamentoService` orquestram casos de uso que envolvem múltiplas entidades e repositórios (como verificar limite de solicitações no banco ou encerrar solicitações concorrentes — **RN03** e **RN06**).
* **Domínio (`domain`):** Entidades ricas que encapsulam seu próprio estado e validam suas invariantes e transições (`Animal`, `SolicitacaoAdocao`, `Adotante`, `Funcionario`, `Usuario`, `Acompanhamento`) apoiadas pelos tipos enumerados (`PerfilUsuario`, `StatusSolicitacao`, `StatusAnimal`, `PorteAnimal`).
* **Persistência (`repository`):** Interfaces de repositório (`AnimalRepository`, `AdotanteRepository`, `SolicitacaoRepository`, `AcompanhamentoRepository`) responsáveis pelo acesso e armazenamento dos objetos de domínio.

---

## 2. Diagramas de Classes de Projeto (`CP01` e `CP02`)

Para garantir alta legibilidade, o diagrama de classes de projeto foi modularizado em dois subdiagramas complementares: **Domínio (`CP01`)** e **Serviços, Controle e Repositórios (`CP02`)**.

### 2.1 Diagrama de Classes de Projeto — Camada de Domínio (`CP01`)

![Figura 3 - CP01 - Classes de Projeto - Domínio](../astah-diagramas/imagens/CP01%20-%20Classes%20de%20Projeto%20-%20Dominio.png)

* **Arquivo-fonte Astah:** `astah-diagramas/DIagramas.asta`
* **Imagem exportada:** `astah-diagramas/imagens/CP01 - Classes de Projeto - Dominio.png`

#### Explicação Técnica (`CP01`)
O diagrama **CP01** refina as classes conceituais da etapa de análise transformando-as em classes de software Java com **visibilidade estrita** (`-` `private`, `#` `protected`, `+` `public`), **tipagem forte** (`long`, `int`, `boolean`, `String`, `LocalDate`, `LocalDateTime`), **enumerações** e **operações de negócio**:

1. **Hierarquia de `Usuario` (Herança/Generalização):**
   * `Usuario` define atributos protegidos (`# id : long`, `# nome : String`, `# email : String`, `# perfil : PerfilUsuario`) e privado (`- senhaHash : String`), expondo `+ autenticar(email : String, senha : String) : boolean` e `+ getPerfil() : PerfilUsuario`.
   * `Funcionario` herda de `Usuario`, adicionando `- matricula : String`, `- cargo : String`, `+ getMatricula() : String` e `+ isAdministrador() : boolean` (que identifica se o colaborador possui `PerfilUsuario.ADMINISTRADOR` para a **RN09**).
   * `Adotante` herda de `Usuario`, adicionando `- cpf : String`, `- dataNascimento : LocalDate`, `- telefone : String`, `- endereco : String` e os métodos de autovalidação da **RN04**: `+ ehMaiorDeIdade() : boolean` e `+ possuiCadastroCompleto() : boolean`.
2. **Entidade `Animal`:**
   * Atributos privados: `- id : long`, `- nome : String`, `- especie : String`, `- raca : String`, `- idade : int`, `- porte : PorteAnimal`, `- sexo : String`, `- descricao : String`, `- status : StatusAnimal`.
   * Operações que encapsulam as mudanças de estado (**RN01**, **RN02**, **RN07**): `+ estaDisponivel() : boolean`, `+ reservar() : void`, `+ marcarAdotado() : void`, `+ disponibilizar() : void` e `+ inativar() : void`.
3. **Entidade `SolicitacaoAdocao`:**
   * Atributos privados: `- id : long`, `- dataSolicitacao : LocalDateTime`, `- status : StatusSolicitacao`, `- justificativaRejeicao : String`, `- dataAnalise : LocalDateTime`, `- dataConclusao : LocalDateTime`.
   * Associações navegáveis: referência para `animal : Animal (1)`, `adotante : Adotante (1)`, `analista : Funcionario (0..1)` e composição (`♦`) com `acompanhamentos : Acompanhamento (0..*)`.
   * Operações de transição de estado (**RN02**, **RN05**): `+ iniciarAnalise(func : Funcionario) : void`, `+ aprovar(func : Funcionario) : void`, `+ rejeitar(func : Funcionario, justificativa : String) : void`, `+ cancelar() : void` e `+ concluir() : void`.
4. **Entidade `Acompanhamento`:**
   * Atributos privados: `- id : long`, `- dataRegistro : LocalDate`, `- condicaoAnimal : String`, `- observacoes : String`.
   * Operação: `+ registrarObservacao(texto : String) : void`.
   * Vinculado por composição à `SolicitacaoAdocao (1)` e associado ao `Funcionario` responsável (`1`).
5. **Enumerações (`<<enumeration>>`):**
   * `PerfilUsuario`: `ADOTANTE`, `FUNCIONARIO`, `ADMINISTRADOR`
   * `StatusSolicitacao`: `PENDENTE`, `EM_ANALISE`, `APROVADA`, `REJEITADA`, `CANCELADA`, `CONCLUIDA`
   * `StatusAnimal`: `DISPONIVEL`, `RESERVADO`, `ADOTADO`, `INATIVO`
   * `PorteAnimal`: `PEQUENO`, `MEDIO`, `GRANDE`

---

### 2.2 Diagrama de Classes de Projeto — Serviços, Controle e Repositórios (`CP02`)

![Figura 4 - CP02 - Classes de Projeto - Serviços e Repositórios](../astah-diagramas/imagens/CP02%20-%20Classes%20de%20Projeto%20-%20Servicos%20e%20Repositorios.png)

* **Arquivo-fonte Astah:** `astah-diagramas/DIagramas.asta`
* **Imagem exportada:** `astah-diagramas/imagens/CP02 - Classes de Projeto - Servicos e Repositorios.png`

#### Explicação Técnica (`CP02`)
O diagrama **CP02** modela as classes de coordenação e persistência utilizando **Injeção de Dependência** e o padrão **Repository**:

1. **`AdocaoController`:**
   * Mantém referências privadas (`1`) para `- adocaoService : AdocaoService`, `- animalService : AnimalService`, `- acompanhamentoService : AcompanhamentoService` e `- funcionarioRepo : FuncionarioRepository`.
   * Operações públicas:
     * `+ listarAnimaisDisponiveis(especie : String, porte : PorteAnimal) : List`
     * `+ solicitarAdocao(adotanteId : long, animalId : long) : SolicitacaoAdocao`
     * `+ analisarSolicitacao(solicitacaoId : long, funcId : long, aprovar : boolean, justificativa : String) : void`
     * `+ concluirAdocao(solicitacaoId : long, funcId : long) : void`
     * `+ registrarAcompanhamento(solicitacaoId : long, funcId : long, condicao : String, obs : String) : void`
     * `+ cadastrarFuncionario(adminId : long, novoFunc : Funcionario) : Funcionario` (**RF11** / **RN09**)
     * `+ removerFuncionario(adminId : long, funcId : long) : void` (**RF11** / **RN09**)
2. **`AdocaoService`:**
   * Depende das interfaces `SolicitacaoRepository`, `AdotanteRepository` e `AnimalRepository`.
   * Operações públicas:
     * `+ solicitar(adotanteId : long, animalId : long) : SolicitacaoAdocao`
     * `+ iniciarAnalise(solicitacaoId : long, funcId : long) : SolicitacaoAdocao`
     * `+ aprovar(solicitacaoId : long, funcId : long) : SolicitacaoAdocao`
     * `+ rejeitar(solicitacaoId : long, funcId : long, justificativa : String) : SolicitacaoAdocao`
     * `+ cancelar(solicitacaoId : long, adotanteId : long) : void`
     * `+ concluir(solicitacaoId : long, funcId : long) : SolicitacaoAdocao`
     * `+ listarPorAdotante(adotanteId : long) : List`
3. **`AnimalService`:**
   * Depende da interface `AnimalRepository`.
   * Operações públicas:
     * `+ cadastrar(animal : Animal) : Animal`
     * `+ listarDisponiveis(especie : String, porte : PorteAnimal, idadeMax : int) : List`
     * `+ atualizar(animal : Animal) : Animal`
     * `+ removerOuInativar(animalId : long) : void` (**RN07**)
4. **`AcompanhamentoService`:**
   * Depende das interfaces `AcompanhamentoRepository` e `SolicitacaoRepository`.
   * Operações públicas:
     * `+ registrar(solicitacaoId : long, funcId : long, condicao : String, observacoes : String) : Acompanhamento` (**RN08**)
     * `+ listarPorSolicitacao(solicitacaoId : long) : List`
5. **Interfaces de Repositório (`<<interface>>`):**
   * `AcompanhamentoRepository`, `SolicitacaoRepository`, `AdotanteRepository`, `AnimalRepository` e `FuncionarioRepository`.

---

## 3. Diagramas de Sequência (`SD01` e `SD02`)

Foram modelados dois diagramas de sequência cobrindo os casos de uso mais críticos do sistema, evidenciando a troca de mensagens entre *Ator → Controller → Service → Entidades de Domínio → Repositories*.

### 3.1 Diagrama de Sequência — Solicitar Adoção (`SD01`)

![Figura 5 - SD01 - Solicitar Adoção](../astah-diagramas/imagens/SD01%20-%20Solicitar%20Adocao.png)

* **Arquivo-fonte Astah:** `astah-diagramas/DIagramas.asta`
* **Imagem exportada:** `astah-diagramas/imagens/SD01 - Solicitar Adocao.png`

#### Explicação Técnica (`SD01`)
O diagrama **SD01** detalha a realização do caso de uso **Solicitar Adoção (`RF04`)**:
1. O ator `adotante : Adotante` invoca `1: solicitarAdocao(adotanteId, animalId)` em `controller : AdocaoController`, que repassa `2: solicitar(adotanteId, animalId)` para `adocaoService : AdocaoService`.
2. O `adocaoService` consulta a entidade `adotanteObj : Adotante` através das mensagens `3: ehMaiorDeIdade()` (retorno `4: maiorIdade : boolean`) e `5: possuiCadastroCompleto()` (retorno `6: cadastroCompleto : boolean`), validando a **RN04**.
3. Em seguida, verifica na entidade `animalObj : Animal` a mensagem `7: estaDisponivel()` (retorno `8: disponivel : boolean`), validando a **RN01**.
4. O serviço consulta `solicitacaoRepo : SolicitacaoRepository` via `9: contarPendentesPorAdotante(adotanteId)` (retorno `10: qtdPendentes : int`), validando a **RN06**.
5. Um fragmento combinado **`alt`** avalia a guarda `[maiorIdade && cadastroCompleto && disponivel && qtdPendentes < 2]`:
   * **Ramo verdadeiro (Sucesso):** o serviço invoca `11: salvar(novaSolicitacao)` no `solicitacaoRepo`, recebe `12: solicitacaoSalva`, retorna `13: solicitacaoSalva` ao controller, que apresenta `14: exibirConfirmacao(PENDENTE)` ao adotante.
   * **Ramo alternativo (Violação de regra):** o serviço sinaliza `15: erroRegraNegocio(RN01/RN04/RN06)` ao controller, que exibe `16: exibirMensagemErro()` ao adotante.

---

### 3.2 Diagrama de Sequência — Analisar Solicitação de Adoção (`SD02`)

![Figura 6 - SD02 - Analisar Solicitação de Adoção](../astah-diagramas/imagens/SD02%20-%20Analisar%20Solicitacao%20de%20Adocao.png)

* **Arquivo-fonte Astah:** `astah-diagramas/DIagramas.asta`
* **Imagem exportada:** `astah-diagramas/imagens/SD02 - Analisar Solicitacao de Adocao.png`

#### Explicação Técnica (`SD02`)
O diagrama **SD02** detalha a realização do caso de uso **Analisar Solicitação de Adoção (`RF05`)**:
1. O ator `funcionario : Funcionario` chama `1: analisarSolicitacao(solicitacaoId, funcId, aprovar, justificativa)` no `controller : AdocaoController`.
2. O controller aciona `2: iniciarAnalise(solicitacaoId, funcId)` no `adocaoService`, que delega `3: iniciarAnalise(func)` para a entidade `solicitacao : SolicitacaoAdocao` (transicionando-a para `EM_ANALISE`).
3. O fragmento combinado **`alt`** divide os três caminhos de decisão:
   * **Caminho 1 — Aprovação (`[aprovar == true && animal disponivel (RN02, RN03)]`):**
     * O serviço chama `4: aprovar(func)` na `solicitacao` e `5: reservar()` na entidade `animal : Animal`, persistindo o novo estado do animal com `6: salvar(animal)` em `animalRepo : AnimalRepository` (**RN02**).
     * Em seguida, busca solicitações concorrentes em `solicitacaoRepo` com `7: buscarPendentesPorAnimal(animalId)` (retorno `8: outrasPendentes : List`), executa `9: encerrarDemaisPendentes(outrasPendentes)` (**RN03**) e persiste a solicitação aprovada com `10: salvar(solicitacao)`.
     * Retorna `11: solicitacaoAprovada` ao controller, que exibe `12: exibirConfirmacao(APROVADA)`.
   * **Caminho 2 — Rejeição válida (com justificativa preenchida — RN05):**
     * O serviço invoca `13: rejeitar(func, justificativa)` na `solicitacao`, persiste via `14: salvar(solicitacao)` no `solicitacaoRepo`, retorna `15: solicitacaoRejeitada` e o controller apresenta `16: exibirConfirmacao(REJEITADA)`.
   * **Caminho 3 — Erro de rejeição sem justificativa (violação da RN05):**
     * O serviço retorna `17: erroJustificativaObrigatoria()` ao controller, que exibe `18: exibirErro(Justificativa obrigatoria)` ao funcionário.

---

## 4. Diagrama de Atividades (`AD01`)

![Figura 7 - AD01 - Processo de Adoção de Animais](../astah-diagramas/imagens/AD01%20-%20Processo%20de%20Adocao%20de%20Animais.png)

* **Arquivo-fonte Astah:** `astah-diagramas/DIagramas.asta`
* **Imagem exportada:** `astah-diagramas/imagens/AD01 - Processo de Adocao de Animais.png`

### 4.1 Explicação Técnica (`AD01`)
O diagrama **AD01** modela o fluxo completo de ponta a ponta do negócio utilizando **3 raias (*swimlanes*)**: **Adotante**, **Sistema** e **Funcionario**:
1. **Início (Raia Adotante):** O adotante realiza *Consultar Animais Disponiveis* e aciona *Solicitar Adocao*.
2. **Validação Automática (Raia Sistema):** O sistema executa *Validar Regras (RN01, RN04, RN06)*.
   * Se `[regra violada]`, executa *Exibir Motivo de Recusa* e encerra no nó final.
   * Se `[valido]`, executa *Criar Solicitacao (Pendente)* e transfere o fluxo para a raia do funcionário.
3. **Análise e Decisão (Raia Funcionario):** O funcionário executa *Analisar Solicitacao (Em Analise)*, abrindo um nó de decisão:
   * Se `[rejeitar]`: o funcionário deve *Informar Justificativa Obrigatoria (RN05)* e o sistema executa *Registrar Solicitacao Rejeitada*, encerrando o fluxo.
   * Se `[aprovar]`: o fluxo atinge uma **barra de bifurcação (*fork*)** na raia do Sistema, disparando **3 atividades paralelas**:
     1. *Rejeitar Demais Solicitacoes Pendentes (RN03)*
     2. *Atualizar Animal para Reservado (RN02)*
     3. *Notificar Adotante da Aprovacao*
4. **Sincronização (*join*), Conclusão e Pós-Adoção:** Após a barra de união (*join*), o funcionário executa *Concluir Adocao (RF06)*, o sistema realiza *Marcar Animal Adotado e Solicitacao Concluida*, e o funcionário realiza *Registrar Acompanhamento Pos-Adocao (RF08)*, atingindo o nó final do processo.

---

## 5. Diagramas de Máquina de Estados (`SM01` e `SM02`)

Para cobrir de forma completa os ciclos de vida exigidos pelo domínio, foram modeladas as máquinas de estados das duas entidades mutáveis centrais: **`SolicitacaoAdocao` (`SM01`)** e **`Animal` (`SM02`)**.

### 5.1 Diagrama de Estados — `SolicitacaoAdocao` (`SM01`)

![Figura 8 - SM01 - Estados de SolicitacaoAdocao](../astah-diagramas/imagens/SM01%20-%20Estados%20de%20SolicitacaoAdocao.png)

* **Arquivo-fonte Astah:** `astah-diagramas/DIagramas.asta`
* **Imagem exportada:** `astah-diagramas/imagens/SM01 - Estados de SolicitacaoAdocao.png`

#### Explicação Técnica (`SM01`)
Os estados correspondem exatamente aos valores do enum `StatusSolicitacao`:
* **Transição Inicial → `PENDENTE`:** disparada pela ação `/ solicitar()`.
* **De `PENDENTE`:**
  * `iniciarAnalise(func)` → transiciona para **`EM_ANALISE`**.
  * `cancelar() [pelo adotante]` → transiciona para o estado final **`CANCELADA`**.
  * `encerrarAutomaticamente() [outra aprovada - RN03]` → transiciona para o estado final **`REJEITADA`**.
* **De `EM_ANALISE`:**
  * `aprovar(func) [animal disponivel] / animal.reservar()` → transiciona para **`APROVADA`** e aciona a reserva do animal (**RN02**).
  * `rejeitar(func, justificativa) [justificativa preenchida - RN05]` → transiciona para o estado final **`REJEITADA`**.
  * `cancelar() [pelo adotante]` → transiciona para o estado final **`CANCELADA`**.
* **De `APROVADA`:**
  * `concluir() / animal.marcarAdotado()` → transiciona para o estado final **`CONCLUIDA`** e marca o animal como adotado (**RN02**, **RF06**).
  * `cancelar() / animal.disponibilizar()` → transiciona para o estado final **`CANCELADA`** e devolve o animal ao estado disponível (**RN02**, **RF07**).
* **Estados Finais:** `CANCELADA`, `CONCLUIDA` e `REJEITADA`.

---

### 5.2 Diagrama de Estados — `Animal` (`SM02`)

![Figura 9 - SM02 - Estados de Animal](../astah-diagramas/imagens/SM02%20-%20Estados%20de%20Animal.png)

* **Arquivo-fonte Astah:** `astah-diagramas/DIagramas.asta`
* **Imagem exportada:** `astah-diagramas/imagens/SM02 - Estados de Animal.png`

#### Explicação Técnica (`SM02`)
Os estados correspondem exatamente aos valores do enum `StatusAnimal`:
* **Transição Inicial → `DISPONIVEL`:** disparada ao `/ cadastrar()` o animal no sistema.
* **De `DISPONIVEL`:**
  * `reservar() [solicitacao aprovada - RN02]` → transiciona para **`RESERVADO`**.
  * `inativar()` → transiciona para o estado final **`INATIVO`**.
* **De `RESERVADO`:**
  * `marcarAdotado() [adocao concluida - RF06]` → transiciona para **`ADOTADO`**.
  * `disponibilizar() [aprovacao cancelada]` → retorna para **`DISPONIVEL`**.
* **De `ADOTADO`:**
  * `inativar() [exclusao proibida - RN07]` → transiciona para **`INATIVO`** (garantindo que animais adotados jamais sejam excluídos fisicamente).

---

## 6. Princípios de Orientação a Objetos e Padrões Aplicados

Esta seção sintetiza as decisões de projeto orientado a objetos para fundamentar o relatório técnico e a arguição da banca:

| Princípio / Padrão | Como e Onde Foi Aplicado no Projeto |
| :--- | :--- |
| **Encapsulamento e Modelo de Domínio Rico** | Todos os atributos de `Animal`, `SolicitacaoAdocao`, `Adotante`, `Funcionario` e `Acompanhamento` são privados (`-`) ou protegidos (`#`). O estado interno (`StatusAnimal`, `StatusSolicitacao`) nunca é alterado de forma arbitrária por *setters* abertos, mas exclusivamente por métodos de negócio (`aprovar()`, `rejeitar()`, `concluir()`, `reservar()`, `marcarAdotado()`, `inativar()`) que validam se a transição de estado é permitida. |
| **Herança e Generalização** | A classe abstrata/base `Usuario` centraliza os dados e comportamentos comuns de identificação e autenticação (`id`, `nome`, `email`, `senhaHash`, `perfil`, `autenticar()`), sendo especializada pelas subclasses `Adotante` e `Funcionario`. |
| **Composição vs. Agregação/Associação** | `SolicitacaoAdocao` possui uma relação de **composição (`♦`)** com `Acompanhamento` (registros de acompanhamento não existem sem a solicitação de adoção que lhes deu origem), enquanto mantém **associações** com `Adotante`, `Animal` e `Funcionario`. |
| **Alta Coesão e Responsabilidade Única (SRP - SOLID)** | Cada classe possui uma responsabilidade bem delimitada: entidades cuidam de suas regras intrínsecas (`Adotante.ehMaiorDeIdade()`, `Animal.estaDisponivel()`); serviços (`AdocaoService`, `AnimalService`, `AcompanhamentoService`) coordenam fluxos transacionais; repositórios isolam consultas ao banco; e o `AdocaoController` trata apenas o roteamento HTTP/interface. |
| **Baixo Acoplamento e Inversão de Dependência (DIP - SOLID)** | As classes de serviço (`AdocaoService`, `AnimalService`, `AcompanhamentoService`) não dependem de implementações concretas de banco de dados, mas apenas das interfaces `AnimalRepository`, `AdotanteRepository`, `SolicitacaoRepository` e `AcompanhamentoRepository`. |
| **Padrão Repository** | Abstrai a coleção de entidades persistidas por meio de interfaces com métodos expressivos do domínio (`contarPendentesPorAdotante()`, `buscarPendentesPorAnimal()`), facilitando testes unitários e substituição de mecanismo de persistência. |
