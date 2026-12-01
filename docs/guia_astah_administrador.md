# Guia Passo a Passo — Atualização dos Diagramas no Astah UML (Ator Administrador)

> **Arquivo-alvo no Astah:** `astah-diagramas/DIagramas.asta`  
> **Objetivo:** Incluir o ator **Administrador** e suas responsabilidades (`RF11` / `RN09`) mantendo 100% de consistência com os diagramas existentes e o código-fonte Java.

---

## 📌 Resumo do Impacto nos 9 Diagramas

Você **não** precisa alterar todos os diagramas. Veja o mapa exato do que muda e do que permanece intacto:

| Código | Nome do Diagrama no Astah | Precisa Alterar? | O que fazer |
| :--- | :--- | :---: | :--- |
| **`UC01`** | `UC01 - Casos de Uso - Sistema de Adocao de Animais` | ✅ **SIM** | Adicionar ator `Administrador` (herdando de `Funcionario`) e o caso de uso `Gerenciar Funcionarios`. |
| **`CA01`** | `CA01 - Classes de Analise` | ⚪ *Opcional* | Caso `PerfilUsuario` apareça ou queira detalhar `Funcionario`, ver seção 2. (Se `CA01` só tiver classes conceituais sem enums, não precisa mexer!). |
| **`CP01`** | `CP01 - Classes de Projeto - Dominio` | ✅ **SIM** | Adicionar o valor `ADMINISTRADOR` no `<<enumeration>> PerfilUsuario` e o método `+ isAdministrador() : boolean` em `Funcionario`. |
| **`CP02`** | `CP02 - Classes de Projeto - Servicos e Repositorios` | ✅ **SIM** | Adicionar `FuncionarioRepository` e os métodos de gerenciar funcionários em `AdocaoController`. |
| **`SD01`** | `SD01 - Solicitar Adocao` | ❌ **NÃO** | Permanece idêntico. |
| **`SD02`** | `SD02 - Analisar Solicitacao de Adocao` | ❌ **NÃO** | Permanece idêntico. |
| **`AD01`** | `AD01 - Processo de Adocao de Animais` | ❌ **NÃO** | Permanece idêntico. |
| **`SM01`** | `SM01 - Maquina de Estados - SolicitacaoAdocao` | ❌ **NÃO** | Permanece idêntico. |
| **`SM02`** | `SM02 - Maquina de Estados - Animal` | ❌ **NÃO** | Permanece idêntico. |

---

## 1. Alterações no Diagrama `UC01 - Casos de Uso - Sistema de Adocao de Animais`

### 1.1 Visão Geral (Como deve ficar)

```mermaid
flowchart LR
    F["👤 Funcionario"]
    ADM["👤 Administrador"]

    subgraph Sistema ["Sistema de Adocao de Animais"]
        UC_GA(["Gerenciar Animais"])
        UC_GAD(["Gerenciar Adotantes"])
        UC_AS(["Analisar Solicitacao"])
        UC_CA(["Concluir Adocao"])
        UC_RA(["Registrar Acompanhamento"])
        UC_GF(["Gerenciar Funcionarios"])
        UC_AUT(["Autenticar-se"])
    end

    ADM -- "Generalização (──▷)" --> F
    F --> UC_GA
    F --> UC_GAD
    F --> UC_AS
    F --> UC_CA
    F --> UC_RA

    ADM --> UC_GF
    UC_GF -. "<<include>>" .-> UC_AUT
```

### 1.2 Passo a Passo no Astah (`UC01`)

1. **Abrir o diagrama:** Na aba *Structure Tree* (canto superior esquerdo do Astah), dê duplo clique em **`UC01 - Casos de Uso - Sistema de Adocao de Animais`**.
2. **Criar o Ator `Administrador`:**
   * Na barra de ferramentas superior do diagrama, clique no ícone **Actor** (boneco palito).
   * Clique no espaço em branco **abaixo do ator `Funcionario`** (fora do retângulo de fronteira do sistema).
   * Digite exatamente: `Administrador` e pressione `Enter`.
3. **Criar a Herança (Generalização) entre `Administrador` e `Funcionario`:**
   * Na barra de ferramentas superior, selecione **Generalization** (seta com ponta triangular vazia/branca `──▷`).
   * Clique primeiro no ator **`Administrador`** (subclasse/especialização) e depois clique no ator **`Funcionario`** (superclasse).
   * *Significado UML:* O `Administrador` herda automaticamente todos os casos de uso do `Funcionario` (*Gerenciar Animais*, *Gerenciar Adotantes*, *Analisar Solicitacao*, *Concluir Adocao*, *Registrar Acompanhamento* e *Autenticar-se*).
4. **Criar o Caso de Uso `Gerenciar Funcionarios`:**
   * Na barra de ferramentas, clique no ícone **UseCase** (elipse).
   * Clique **dentro** do retângulo `Sistema de Adocao de Animais` (próximo à parte inferior, perto dos casos de uso do funcionário).
   * Digite exatamente: `Gerenciar Funcionarios` e pressione `Enter`.
5. **Associar `Administrador` a `Gerenciar Funcionarios`:**
   * Selecione a ferramenta **Association** (linha contínua simples `───`).
   * Clique no ator **`Administrador`** e depois no caso de uso **`Gerenciar Funcionarios`**.
6. **Adicionar o `<<include>>` com `Autenticar-se`:**
   * Selecione a ferramenta **Include** (seta tracejada com `<<include>>`).
   * Clique primeiro em **`Gerenciar Funcionarios`** (caso de uso base) e depois em **`Autenticar-se`** (caso de uso incluído).

---

## 2. Alterações no Diagrama `CP01 - Classes de Projeto - Dominio`

### 2.1 Visão Geral (Como deve ficar)

```mermaid
classDiagram
    class Usuario {
        # id : long
        # nome : String
        # email : String
        - senhaHash : String
        # perfil : PerfilUsuario
        + autenticar(email : String, senha : String) boolean
        + getPerfil() PerfilUsuario
    }

    class Funcionario {
        - matricula : String
        - cargo : String
        + getMatricula() String
        + isAdministrador() boolean
    }

    class PerfilUsuario {
        <<enumeration>>
        ADOTANTE
        FUNCIONARIO
        ADMINISTRADOR
    }

    Usuario <|-- Funcionario
    Usuario --> PerfilUsuario
```

### 2.2 Passo a Passo no Astah (`CP01`)

1. **Abrir o diagrama:** Dê duplo clique em **`CP01 - Classes de Projeto - Dominio`**.
2. **Atualizar a Enumeração `PerfilUsuario`:**
   * Localize a caixa `<<enumeration>> PerfilUsuario` (que atualmente possui `ADOTANTE` e `FUNCIONARIO`).
   * Clique com o botão direito sobre `PerfilUsuario` → **Add Attribute** (ou dê duplo clique no último item e pressione `Enter`).
   * Digite exatamente:
     ```text
     ADMINISTRADOR
     ```
3. **Atualizar a Classe `Funcionario`:**
   * Localize a classe **`Funcionario`**.
   * Clique com o botão direito sobre a classe `Funcionario` → **Add Operation** (ou clique no compartimento de métodos).
   * Adicione a operação com visibilidade pública (`+`):
     ```text
     isAdministrador() : boolean
     ```
   * *(Explicação para o projeto)*: Como todo Administrador é um Funcionário do abrigo com `perfil = PerfilUsuario.ADMINISTRADOR`, o método `isAdministrador()` verifica se `this.perfil == PerfilUsuario.ADMINISTRADOR` (cumprindo a **RN09**).

---

## 3. Alterações no Diagrama `CP02 - Classes de Projeto - Servicos e Repositorios`

### 3.1 Visão Geral (Como deve ficar)

```mermaid
classDiagram
    class AdocaoController {
        - adocaoService : AdocaoService
        - animalService : AnimalService
        - acompanhamentoService : AcompanhamentoService
        - funcionarioRepo : FuncionarioRepository
        + listarAnimaisDisponiveis(especie : String, porte : PorteAnimal) List
        + solicitarAdocao(adotanteId : long, animalId : long) SolicitacaoAdocao
        + analisarSolicitacao(solicitacaoId : long, funcId : long, aprovar : boolean, justificativa : String) void
        + concluirAdocao(solicitacaoId : long, funcId : long) void
        + registrarAcompanhamento(solicitacaoId : long, funcId : long, condicao : String, obs : String) void
        + cadastrarFuncionario(adminId : long, novoFunc : Funcionario) Funcionario
        + removerFuncionario(adminId : long, funcId : long) void
    }

    class FuncionarioRepository {
        <<interface>>
        + salvar(funcionario : Funcionario) Funcionario
        + buscarPorId(id : long) Funcionario
        + buscarPorEmail(email : String) Funcionario
        + listarTodos() List
        + remover(id : long) void
    }

    AdocaoController --> FuncionarioRepository : - funcionarioRepo (1)
```

### 3.2 Passo a Passo no Astah (`CP02`)

1. **Abrir o diagrama:** Dê duplo clique em **`CP02 - Classes de Projeto - Servicos e Repositorios`**.
2. **Adicionar operações administrativas em `AdocaoController`:**
   * Clique com o botão direito na classe **`AdocaoController`** → **Add Operation**.
   * Adicione as duas operações públicas abaixo (que representam o caso de uso *Gerenciar Funcionários* — `RF11` / `RN09`):
     ```text
     cadastrarFuncionario(adminId : long, novoFunc : Funcionario) : Funcionario
     ```
     ```text
     removerFuncionario(adminId : long, funcId : long) : void
     ```
3. **(Opcional, caso queira explicitar o repositório no diagrama `CP02`) Criar a Interface `FuncionarioRepository`:**
   * Na barra de ferramentas, clique em **Interface** (ou crie uma **Class** e adicione o estereótipo `interface` na aba *Stereotype* das propriedades à esquerda).
   * Nomeie como: `FuncionarioRepository` (posicione ao lado das demais interfaces `AnimalRepository`, `AdotanteRepository`, etc.).
   * Adicione as operações:
     * `salvar(funcionario : Funcionario) : Funcionario`
     * `buscarPorId(id : long) : Funcionario`
     * ` listarTodos() : List`
     * `remover(id : long) : void`
   * Crie uma seta de associação navegável (**Association**) de `AdocaoController` para `FuncionarioRepository` com o papel `- funcionarioRepo` e multiplicidade `1`.

---

## 4. Como Exportar as Imagens Atualizadas no Astah

Após concluir as edições acima nos diagramas `UC01`, `CP01` e `CP02`:

1. Salve o projeto no Astah (`Ctrl + S` em `astah-diagramas/DIagramas.asta`).
2. No menu superior do Astah, vá em: **Tools → Export Image → Multiple Diagrams → PNG...**
3. Marque os diagramas alterados:
   * `UC01 - Casos de Uso - Sistema de Adocao de Animais`
   * `CP01 - Classes de Projeto - Dominio`
   * `CP02 - Classes de Projeto - Servicos e Repositorios`
4. Selecione a pasta de destino:
   ```text
   astah-diagramas/imagens/
   ```
5. Confirme a substituição dos arquivos `.png` mantendo exatamente os mesmos nomes de arquivo (para que os links de imagem nos arquivos `docs/modelagem_analise.md` e `docs/modelagem_projeto.md` continuem funcionando automaticamente).

---

## 5. Checklist Rápido de Validação Visual

Antes de fechar o Astah, confira:
- [ ] No **`UC01`**, a seta de herança sai de **`Administrador`** e aponta a ponta triangular vazia (`──▷`) para **`Funcionario`**?
- [ ] No **`UC01`**, a seta `<<include>>` sai de **`Gerenciar Funcionarios`** e aponta para **`Autenticar-se`**?
- [ ] No **`CP01`**, `ADMINISTRADOR` está escrito em letras maiúsculas e sem acento dentro de `PerfilUsuario`?
- [ ] No **`CP01`**, o método `+ isAdministrador() : boolean` aparece com o sinal `+` (`public`) em `Funcionario`?
- [ ] As imagens `.png` exportadas na pasta `astah-diagramas/imagens/` estão nítidas e sem textos cortados?
