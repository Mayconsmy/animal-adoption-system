# Guia de Contribuição — PataViva (Sistema de Adoção de Animais)

Obrigado por contribuir com o **PataViva**, projeto final da disciplina de **Análise e Projeto de Sistemas Orientado a Objetos (UFERSA)**.

Este guia define os padrões adotados pela equipe para manter a organização do repositório e a **coerência entre requisitos, diagramas UML e código-fonte**.

---

##  Regra do Projeto

> Todo requisito funcional (`RF`) ou regra de negócio (`RN`) alterado ou adicionado deve manter rastreabilidade completa: **Requisitos (`docs/requisitos.md`) → Diagramas UML (`astah-diagramas/DIagramas.asta`) → Código Java (`src/`) → Testes Automatizados (`src/test/`)**.

---

## Pré-requisitos do Ambiente

* **Java 17 ou 21 LTS** (ou **Docker + Docker Compose**)
* **Git**
* **Astah UML** *(caso altere diagramas em `astah-diagramas/DIagramas.asta`)*

### Rodando localmente
```bash
git clone https://github.com/Mayconsmy/animal-adoption-system.git
cd animal-adoption-system

# Executar a aplicação
./mvnw spring-boot:run

# Executar a suíte de testes (obrigatório antes de abrir PR)
./mvnw test
```

---

## 🌿 Fluxo de Branches e Pull Requests

1. **Sincronize a `main`** antes de começar:
   ```bash
   git checkout main
   git pull origin main
   ```
2. **Crie uma branch descritiva** com prefixo conforme o tipo de alteração:
   * `feat/<descricao>` — nova funcionalidade
   * `fix/<descricao>` — correção de bug
   * `docs/<descricao>` — documentação ou diagramas UML
   * `test/<descricao>` — testes automatizados
   * `chore/<descricao>` / `build/<descricao>` — configuração, Maven ou Docker
3. **Valide os testes** antes de enviar:
   ```bash
   ./mvnw test
   ```
4. **Envie a branch e abra um Pull Request** para a `main`, descrevendo o que foi alterado e quais `RF`/`RN` foram impactados.
5. **Revisão:** outro integrante do grupo deve revisar e aprovar o PR antes do merge na `main`.

---

## 📝 Padrão de Commits (Conventional Commits)

Use mensagens curtas, no imperativo e em português seguindo o padrão `tipo(escopo): descrição`:

* `feat(ui): adiciona filtro por porte no catálogo de animais`
* `fix(controller): mantém transação em removerFuncionario`
* `test(regras): adiciona cenário de teste para RN09`
* `docs(projeto): atualiza diagrama CP02 após inclusão do Administrador`
* `build(docker): ajusta Dockerfile multi-stage`

---

## Padrões de Código e Nomenclatura

* **Idioma de domínio:** entidades, enums, serviços, métodos e atributos de negócio devem permanecer em **Português (PT-BR)**, exatamente com os mesmos nomes dos diagramas UML (`Usuario`, `Adotante`, `Funcionario`, `Animal`, `SolicitacaoAdocao`, `Acompanhamento`).
* **Arquitetura em camadas:** respeitar a separação `domain` → `repository` → `service` → `controller` → `templates`.
* **Regras de negócio:** validações de domínio devem lançar `RegraNegocioException` informando o código da regra (`RN01`–`RN09` / `RF01`–`RF11`).
* **Arquivos que não devem ser commitados:** pasta `target/`, banco local `data/*.db`, arquivos `.lock` do Astah e chaves privadas (`.pem`).

---

## Reportando Problemas

Ao abrir uma **Issue**, informe:
1. Qual perfil de usuário estava logado (`ADOTANTE`, `FUNCIONARIO` ou `ADMINISTRADOR`);
2. Passo a passo para reproduzir o problema;
3. Comportamento esperado × comportamento obtido (com prints ou logs, se possível).

*(Para vulnerabilidades de segurança, consulte o arquivo [`SECURITY.md`](SECURITY.md).)*
