## 📌 Descrição das Alterações
Descreva de forma clara e objetiva o que foi implementado, corrigido ou documentado neste Pull Request.

## 🏷️ Tipo de Mudança
- [ ] `feat` — Nova funcionalidade
- [ ] `fix` — Correção de bug
- [ ] `docs` — Documentação ou diagramas UML
- [ ] `test` — Adição ou ajuste de testes automatizados
- [ ] `refactor` / `style` — Refatoração ou melhoria visual sem mudança de regra
- [ ] `chore` / `build` — Configuração, Maven, Docker ou infraestrutura

## 🔗 Rastreabilidade (APS)
- **Requisitos / Regras impactados:** *(ex.: `RF05`, `RN02`, `RN03` ou N/A)*
- **Issue relacionada:** *(ex.: `Closes #1` ou N/A)*

## 🧪 Como Testar
Descreva o passo a passo para o revisor validar a alteração localmente ou via Docker:
1. Execute `./mvnw test`
2. Suba a aplicação com `./mvnw spring-boot:run`
3. Teste o fluxo '...' com o perfil '...'

## ✅ Checklist antes do Merge
- [ ] O projeto compila sem erros (`./mvnw compile`)
- [ ] Toda a suíte de testes JUnit 5 passa (`./mvnw test`)
- [ ] Nomes de classes, métodos e atributos em PT-BR permanecem coerentes com `astah-diagramas/DIagramas.asta`
- [ ] Documentação (`docs/` / `README.md`) atualizada, se necessário
- [ ] Nenhum arquivo temporário ou sensível (`target/`, `data/*.db`, `*.lock`, `*.pem`) foi incluído
