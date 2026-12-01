# Relatório Técnico (PDF) e Apresentação Oral
**Relatório: 07/12 · Slides e ensaio: 08/12 · Apresentação: 09/12**

## PARTE A — Relatório técnico (PDF)

> Estrutura **obrigatória** definida pelo professor. Cada diagrama: legível, com título/numeração e breve explicação.

### Tasks por seção
- [ ] **Capa**: instituição, disciplina, professor, título, integrantes, data.
- [ ] **1. Introdução**: contextualização do problema · justificativa · objetivos do sistema. *(de `01_etapa1`)*
- [ ] **2. Especificação de Requisitos**: atores · requisitos funcionais · regras de negócio.
- [ ] **3. Modelagem de Análise**: diagrama de casos de uso · descrição textual dos UCs selecionados · diagrama de classes de análise.
- [ ] **4. Modelagem de Projeto**: classes de projeto · sequência · atividades · estados.
- [ ] **5. Implementação**:
  - [ ] Tecnologias e ferramentas
  - [ ] Arquitetura geral da aplicação (diagrama de camadas/componentes simples)
  - [ ] Principais funcionalidades implementadas
  - [ ] **Capturas de tela** do sistema (legendadas)
  - [ ] **Correspondência UML ↔ implementação** (usar o mapa de `04_etapa4`)
- [ ] **6. Testes e Validação**: cenários · resultados obtidos · evidências.
- [ ] **7. Considerações Finais**: resultados alcançados · dificuldades · limitações · melhorias futuras.
- [ ] **8. Referências e Anexos**: referências (livros de UML/OO, artigos, docs de frameworks) · **URL do repositório** · materiais complementares.
- [ ] **Instruções de instalação e execução** (obrigatório no relatório — pode ser o README resumido, em seção ou anexo).
- [ ] Indicar **funcionalidades não implementadas** e justificativas.

### Revisão do relatório
- [ ] Revisão ortográfica e de formatação (ABNT básica, numeração de figuras/tabelas).
- [ ] Verificar legibilidade dos diagramas **no PDF** (zoom a 100%).
- [ ] Verificar se o repositório é **acessível** (público ou professor adicionado como colaborador).
- [ ] Exportar para **PDF** e conferir o arquivo final.

---

## PARTE B — Apresentação oral (09/12 · 15 minutos · todos falam)

### Roteiro sugerido (tempo)
| Tempo | Conteúdo | Quem |
|---|---|---|
| 0:00–2:00 | 1. Contextualização do problema e objetivos | **Maycon** |
| 2:00–4:00 | 2. Requisitos funcionais, atores e análise (`UC01`/`CA01`) | **Maycon** |
| 4:00–7:00 | 3. Modelagem UML de projeto (`CP`, `SD`, `AD`, `SM` — destacar decisões) | **Pedro** |
| 7:00–8:30 | 4. Implementação: tecnologias, arquitetura e mapa UML ↔ código | **Pedro** |
| 8:30–13:00 | 5. **Demonstração prática** (sistema em execução, regras de negócio e testes) | **Caio** |
| 13:00–15:00 | 6. Considerações finais + discussão técnica | **Todos (Maycon, Pedro e Caio)** |

### Tasks
- [ ] Criar slides **enxutos** (diagramas grandes, pouco texto).
- [ ] Definir **roteiro da demo** (passo a passo) e o usuário/senha de cada perfil.
- [ ] Popular o banco com **dados de demonstração** (seed) e ter um **"reset"** para repetir a demo.
- [ ] Preparar **plano B**: vídeo/screenshots da demo caso o sistema falhe.
- [ ] Levar o sistema rodando localmente (sem depender de internet, se possível).
- [ ] **Ensaio cronometrado** (08/12), mínimo 2 vezes.
- [ ] Preparar respostas para perguntas prováveis (cada integrante deve saber responder):
  - Por que escolheram esta arquitetura/padrão?
  - Onde está implementada a regra RN0X? Mostre no código.
  - Por que este diagrama de estados/atividades? Como aparece no código?
  - O que não foi implementado e por quê?
  - Qual trecho foi gerado com IA e como vocês o validaram?

---

## ✅ CHECKLIST FINAL DE ENTREGA (09/12)

- [ ] Relatório técnico em **PDF** (todas as seções obrigatórias)
- [ ] **Link do repositório** no relatório e funcionando
- [ ] README com instalação/execução
- [ ] Sistema funcionando na máquina da apresentação, com dados de demonstração
- [ ] ≥ 2 perfis de usuário, ≥ 5 RFs, ≥ 3 entidades relacionadas, CRUD, fluxo com mudança de estado, persistência, interface
- [ ] Artefatos UML: casos de uso, **2 descrições textuais**, classes de análise, classes de projeto, sequência, atividades, estados
- [ ] ≥ 3 cenários de teste com esperado × obtido
- [ ] Diagramas **coerentes com o código final**
- [ ] Todos os integrantes sabem explicar modelos e código
