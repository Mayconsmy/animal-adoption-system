# ♿ Declaração de Acessibilidade — PataViva

O projeto **PataViva (Sistema de Adoção de Animais — UFERSA)** busca oferecer uma interface web clara, responsiva e acessível para todos os perfis de usuários (**Adotantes**, **Funcionários** e **Administradores**), em computadores e dispositivos móveis.

---

## 🎯 Compromisso com Acessibilidade

Nossa interface (construída com **Thymeleaf** e **Bootstrap 5**) procura seguir boas práticas inspiradas nas diretrizes **WCAG 2.1 (Nível AA)**:

* **Contraste e legibilidade:** suporte nativo a **tema claro e tema escuro** (`theme.js`) com ajuste de contraste para textos, botões, tabelas e badges de status.
* **Estrutura semântica HTML5:** uso de cabeçalhos hierárquicos, formulários com `<label>` associados aos respectivos campos e feedback visual explícito para validações e mensagens de erro/sucesso.
* **Navegação por teclado:** campos de formulário, botões de ação e modais interativos acessíveis via `Tab`, `Enter` e `Esc`.
* **Design responsivo:** adaptação de tabelas, cards de animais e painéis administrativos para telas de desktop, tablets e smartphones.

---

## 🖥️ Ambientes Testados

* **Navegadores Desktop:** Google Chrome, Mozilla Firefox e Microsoft Edge (Linux e Windows).
* **Dispositivos Móveis:** Chrome (Android) e Safari (iOS) em `https://mayconsoares.g4.dep.ufersa.dev.br`.

---

## ⚠️ Limitações Conhecidas

Por tratar-se de um projeto acadêmico desenvolvido dentro do escopo da disciplina de Análise e Projeto de Sistemas (UFERSA), algumas melhorias de acessibilidade ainda estão planejadas para versões futuras:

* Auditoria completa com leitores de tela (*NVDA* / *VoiceOver*) em todas as tabelas dinâmicas e modais;
* Atributos `aria-live` dedicados para anúncios automáticos de alertas flash após redirecionamentos;
* Textos alternativos personalizados por foto enviada de cada animal (previsto junto ao upload de imagens em nuvem).

---

## 📩 Como Reportar Barreiras de Acessibilidade

Se você encontrar qualquer barreira de acessibilidade ao utilizar o **PataViva**, avise os mantenedores:

* **Issue no GitHub:** abra uma issue utilizando o template **🐛 Relatório de Bug** descrevendo a tela, o navegador/tecnologia assistiva e a dificuldade encontrada.
* **E-mail de contato:** `1mayconsm2@gmail.com`

Analisaremos o relato e buscaremos corrigir o problema o mais rápido possível.
