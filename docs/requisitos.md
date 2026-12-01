# Especificação de Requisitos — Sistema de Adoção de Animais

> **Disciplina:** Análise e Projeto de Sistemas Orientado a Objetos (UFERSA)  
> **Professor:** José Ferdinandy Silva Chagas  
> **Etapa 1:** Levantamento e Análise de Requisitos  

---

## 1. Contextualização do Problema e Justificativa

### 1.1 Contextualização do Problema
Segundo estimativas da Organização Mundial da Saúde (OMS) e levantamentos de organizações de proteção animal no Brasil, milhões de cães e gatos encontram-se em situação de abandono ou sob a tutela de abrigos e ONGs que operam no limite de sua capacidade física e financeira. Apesar do papel essencial dessas instituições, a gestão do processo de adoção ainda é realizada, na maioria dos casos, de maneira informal e fragmentada — utilizando planilhas descentralizadas, formulários em papel ou trocas de mensagens em redes sociais.

Essa ausência de um sistema estruturado gera diversos problemas operacionais: cadastro duplicado ou desatualizado de animais, falta de padronização na triagem de adotantes (como verificação de maioridade e dados de contato/endereço), dificuldade para controlar solicitações concorrentes para um mesmo animal, ausência de histórico sobre os motivos de rejeição de pedidos e perda de contato com o adotante após a entrega do animal, inviabilizando o acompanhamento pós-adoção e a prevenção de novos abandonos.

### 1.2 Justificativa da Solução
O desenvolvimento de um **Sistema de Adoção de Animais** orientado a objetos centraliza e padroniza todo o ciclo de vida do processo de adoção — desde a divulgação dos animais disponíveis até o registro de acompanhamentos pós-adoção. Com regras de negócio automatizadas e controle rigoroso de transição de estados (`DISPONIVEL`, `RESERVADO`, `ADOTADO`, `INATIVO` para animais; `PENDENTE`, `EM_ANALISE`, `APROVADA`, `REJEITADA`, `CANCELADA`, `CONCLUIDA` para solicitações), o sistema impede inconsistências (como duas adoções aprovadas simultaneamente para o mesmo animal ou a exclusão acidental de histórico de animais já adotados), aumenta a transparência para os candidatos à adoção e garante rastreabilidade completa para a equipe do abrigo.

---

## 2. Público-Alvo e Objetivos

### 2.1 Público-Alvo
* **Abrigos, ONGs e protetores independentes:** funcionários, voluntários e gestores responsáveis pela triagem de adoções, controle do plantel de animais e acompanhamento pós-adoção.
* **Cidadãos e famílias interessadas em adotar (Adotantes):** pessoas maiores de 18 anos que desejam consultar animais disponíveis para adoção responsável, submeter solicitações e acompanhar o andamento do processo.

### 2.2 Objetivo Geral
Desenvolver um sistema web orientado a objetos para gerenciar de ponta a ponta o processo de adoção responsável de animais em abrigos, garantindo a aplicação automatizada das regras de triagem, controle de estados e rastreabilidade pós-adoção.

### 2.3 Objetivos Específicos
1. **Centralizar o catálogo de animais:** permitir o cadastro, atualização, inativação e consulta filtrada (por espécie, porte e idade) dos animais sob tutela do abrigo.
2. **Estruturar o fluxo de solicitação e análise:** controlar o ciclo de vida das solicitações de adoção com validação automática de elegibilidade do adotante e disponibilidade do animal.
3. **Garantir a integridade das regras de negócio:** automatizar a reserva do animal na aprovação, o encerramento de solicitações pendentes concorrentes e a obrigatoriedade de justificativa em rejeições.
4. **Viabilizar o monitoramento pós-adoção:** oferecer suporte ao registro contínuo de acompanhamentos e condições do animal após a conclusão da adoção.

---

## 3. Atores do Sistema

O sistema contempla **3 atores humanos principais** com perfis e responsabilidades distintas (`PerfilUsuario`: `ADOTANTE`, `FUNCIONARIO` e `ADMINISTRADOR`), onde o **Administrador** é uma especialização (herança) de **Funcionário**:

| Ator | Perfil no Sistema | Responsabilidades Principais |
| :--- | :--- | :--- |
| **Adotante** | `ADOTANTE` | Realizar seu próprio cadastro e manter seus dados atualizados (CPF, data de nascimento, telefone, endereço); autenticar-se no sistema; consultar e filtrar animais disponíveis; registrar solicitações de adoção; acompanhar o status de suas solicitações; e cancelar solicitações ainda não concluídas. |
| **Funcionário** | `FUNCIONARIO` | Autenticar-se no sistema; gerenciar o cadastro de animais (cadastrar, atualizar e remover/inativar); consultar e gerenciar cadastros de adotantes; iniciar análise de solicitações pendentes; aprovar ou rejeitar solicitações (com justificativa obrigatória na rejeição); concluir a adoção quando o animal é entregue; e registrar acompanhamentos pós-adoção. |
| **Administrador** (Herda de Funcionário) | `ADMINISTRADOR` | Possui todas as prerrogativas operacionais do **Funcionário** e, exclusivamente, gerencia o quadro de funcionários e administradores do abrigo (cadastrar novos colaboradores e remover acessos de funcionários sem histórico vinculado). |

---

## 4. Requisitos Funcionais (RF)

Os requisitos funcionais foram priorizados utilizando a técnica **MoSCoW** (*Must have*, *Should have*, *Could have*) e mapeados diretamente para o escopo do **MVP** e os casos de uso do diagrama `UC01`:

| ID | Requisito Funcional | Ator(es) | Prioridade | Escopo MVP | Caso de Uso (`UC01`) |
| :--- | :--- | :--- | :---: | :---: | :--- |
| **RF01** | **Gerenciar animais:** permitir cadastrar, consultar, atualizar e remover/inativar animais do abrigo. | Funcionário | *Must* | ✅ Sim | Gerenciar Animais |
| **RF02** | **Gerenciar adotantes:** permitir o autocadastro do adotante e a manutenção/consulta de seus dados cadastrais (nome, e-mail, CPF, data de nascimento, telefone e endereço). | Adotante / Funcionário | *Must* | ✅ Sim | Cadastrar-se / Gerenciar Adotantes |
| **RF03** | **Consultar e filtrar animais disponíveis:** permitir listar os animais com status `DISPONIVEL`, filtrando por espécie, porte (`PEQUENO`, `MEDIO`, `GRANDE`) e idade máxima. | Adotante | *Must* | ✅ Sim | Consultar Animais |
| **RF04** | **Registrar solicitação de adoção:** permitir que um adotante autenticado solicite a adoção de um animal disponível, criando uma solicitação com status inicial `PENDENTE`. | Adotante | *Must* | ✅ Sim | Solicitar Adocao |
| **RF05** | **Analisar solicitação de adoção:** permitir que um funcionário inicie a análise (`EM_ANALISE`) e decida por aprovar (`APROVADA`) ou rejeitar (`REJEITADA`, exigindo justificativa) uma solicitação. | Funcionário | *Must* | ✅ Sim | Analisar Solicitacao / Registrar Justificativa de Rejeicao |
| **RF06** | **Concluir adoção:** permitir que um funcionário finalize o processo de uma solicitação `APROVADA`, alterando o status da solicitação para `CONCLUIDA` e o do animal para `ADOTADO`. | Funcionário | *Must* | ✅ Sim | Concluir Adocao |
| **RF07** | **Cancelar solicitação de adoção:** permitir o cancelamento de uma solicitação de adoção (passando para `CANCELADA`) e, caso ela já estivesse `APROVADA`, retornar o animal para `DISPONIVEL`. | Adotante | *Should* | ✅ Sim | Cancelar Solicitacao |
| **RF08** | **Registrar acompanhamento pós-adoção:** permitir que um funcionário registre visitas ou relatos de acompanhamento (data, condição do animal e observações) vinculados a uma adoção concluída. | Funcionário | *Should* | ✅ Sim | Registrar Acompanhamento |
| **RF09** | **Autenticar usuário por perfil:** permitir autenticação por e-mail/senha (para os perfis `ADOTANTE`, `FUNCIONARIO` e `ADMINISTRADOR`) para controle de acesso às funcionalidades. | Adotante / Funcionário / Administrador | *Should* | ✅ Sim | Autenticar-se |
| **RF10** | **Acompanhar histórico de solicitações:** permitir que o adotante visualize todas as suas solicitações realizadas, o status atual de cada uma, datas e eventual justificativa de rejeição. | Adotante | *Could* | ✅ Sim | Acompanhar Solicitacao |
| **RF11** | **Gerenciar funcionários:** permitir que o Administrador cadastre novos funcionários/administradores do abrigo e remova funcionários sem histórico vinculado. | Administrador | *Should* | ✅ Sim | Gerenciar Funcionarios |

---

## 5. Regras de Negócio (RN)

Cada regra de negócio abaixo é verificável por testes funcionais e está diretamente vinculada aos requisitos funcionais e métodos das classes de domínio/serviço:

| ID | Descrição da Regra de Negócio | RFs Vinculados | Classes / Métodos no Projeto (`CP01`/`CP02`) |
| :--- | :--- | :--- | :--- |
| **RN01** | **Disponibilidade do animal:** Somente animais com status `DISPONIVEL` podem receber novas solicitações de adoção ou ser aprovados em análise. | RF03, RF04, RF05 | `Animal.estaDisponivel()`, `AdocaoService.solicitar()` |
| **RN02** | **Sincronização de estados Animal ↔ Solicitação:** Ao aprovar uma solicitação (`APROVADA`), o animal vinculado passa imediatamente para o status `RESERVADO`. Ao concluir a adoção (`CONCLUIDA`), o animal passa para `ADOTADO`. Caso uma solicitação `APROVADA` seja cancelada, o animal retorna para `DISPONIVEL`. | RF05, RF06, RF07 | `SolicitacaoAdocao.aprovar()`, `Animal.reservar()`, `SolicitacaoAdocao.concluir()`, `Animal.marcarAdotado()`, `Animal.disponibilizar()` |
| **RN03** | **Exclusividade de aprovação:** Um animal só pode ter **uma solicitação aprovada** por vez. Ao aprovar uma solicitação para um animal, todas as demais solicitações pendentes (`PENDENTE` ou `EM_ANALISE`) para aquele mesmo animal são encerradas/rejeitadas automaticamente. | RF05 | `AdocaoService.aprovar()`, `SolicitacaoRepository.buscarPendentesPorAnimal()` |
| **RN04** | **Elegibilidade do adotante:** Para registrar uma solicitação de adoção, o adotante deve ser **maior de 18 anos** e possuir **cadastro completo** (CPF, data de nascimento, telefone e endereço preenchidos). | RF02, RF04 | `Adotante.ehMaiorDeIdade()`, `Adotante.possuiCadastroCompleto()`, `AdocaoService.solicitar()` |
| **RN05** | **Justificativa obrigatória na rejeição:** Toda rejeição de solicitação de adoção por um funcionário exige o preenchimento obrigatório de uma justificativa não vazia. | RF05 | `SolicitacaoAdocao.rejeitar()`, `AdocaoService.rejeitar()` |
| **RN06** | **Limite de solicitações simultâneas:** Um adotante pode ter no máximo **2 solicitações pendentes** (`PENDENTE` ou `EM_ANALISE`) simultaneamente (`qtdPendentes < 2` no momento da nova solicitação). | RF04 | `SolicitacaoRepository.contarPendentesPorAdotante()`, `AdocaoService.solicitar()` |
| **RN07** | **Preservação de histórico de animal adotado:** Um animal com status `ADOTADO` não pode ser excluído fisicamente do sistema; caso seja removido do catálogo ativo, deve apenas ser inativado (`INATIVO`) para preservar o histórico de adoções e acompanhamentos. | RF01 | `Animal.inativar()`, `AnimalService.removerOuInativar()` |
| **RN08** | **Pré-condição de acompanhamento pós-adoção:** Registros de acompanhamento pós-adoção só podem ser criados para solicitações cujo status seja `CONCLUIDA`. | RF06, RF08 | `AcompanhamentoService.registrar()`, `Acompanhamento.registrarObservacao()` |
| **RN09** | **Exclusividade do Administrador na gestão de equipe:** Somente usuários autenticados com perfil `ADMINISTRADOR` (`Funcionario.isAdministrador() == true`) podem cadastrar ou remover funcionários do abrigo, sendo vedada a autoexclusão ou a remoção de funcionário com histórico de análises/acompanhamentos. | RF09, RF11 | `Funcionario.isAdministrador()`, `AdocaoController.cadastrarFuncionario()`, `AdocaoController.removerFuncionario()` |

---

## 6. Decisão de Escopo do MVP e Stack Tecnológica

* **Escopo fechado do MVP:** Implementação completa dos requisitos **RF01 a RF11** e das regras de negócio **RN01 a RN09**, cobrindo 100% dos diagramas modelados no Astah UML (`UC01`, `CA01`, `CP01`, `CP02`, `SD01`, `SD02`, `AD01`, `SM01`, `SM02`).
* **Limitações conhecidas / Fora do escopo do MVP (melhorias futuras):**
  * Envio real de notificações por e-mail/SMS ao adotante (no MVP a notificação ocorre via atualização de status na interface do sistema).
  * Upload de múltiplas fotos em nuvem (S3) para os animais.
* **Stack Tecnológica Definida:**
  * **Linguagem & Framework:** Java 17 + Spring Boot 3 (Spring Web, Spring Data JPA, Thymeleaf, Validation)
  * **Banco de Dados:** H2 Database (persistido em arquivo local/volume Docker)
  * **Testes:** JUnit 5
  * **Deploy:** Docker + Docker Compose em instância **Amazon EC2** (AWS)

---

## 7. Referências Bibliográficas (Base da Contextualização e Modelagem)

1. BOOCH, G.; RUMBAUGH, J.; JACOBSON, I. **UML: Guia do Usuário**. 2. ed. Rio de Janeiro: Elsevier, 2006.
2. LARMAN, C. **Utilizando UML e Padrões: Uma Introdução à Análise e ao Projeto Orientados a Objetos e ao Desenvolvimento Iterativo**. 3. ed. Porto Alegre: Bookman, 2007.
3. SOMMERVILLE, I. **Engenharia de Software**. 10. ed. São Paulo: Pearson, 2019.
4. INSTITUTO PET BRASIL (IPB). **Censo Pet IPB: Animais em condição de vulnerabilidade no Brasil**. São Paulo: IPB, 2023.
