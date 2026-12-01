# 🚀 Guia Rápido — Rodar o Projeto e Abrir o Banco de Dados (H2)

> Guia de bolso para iniciar o **Sistema de Adoção de Animais** e inspecionar o banco H2 (pelo navegador ou pelo VS Code) sem erros de porta ou arquivo travado.

---

## 1. Subir a Aplicação (Sempre Primeiro!)

No terminal, dentro da pasta do projeto:

```bash
./mvnw spring-boot:run
```

*(Ou via Docker, se preferir: `docker compose up -d --build`)*

Quando aparecer `Started AdocaoApplication`, a aplicação estará disponível em:
* **Sistema Web:** `http://localhost:8080`
* **H2 Console (Banco no Navegador):** `http://localhost:8080/h2-console`

### 👥 Contas de Demonstração (`senha: 123456`)
| Perfil | E-mail | Observação |
| :--- | :--- | :--- |
| **Administrador** | `ana.abrigo@ufersa.edu.br` | Gerencia animais, solicitações, acompanhamentos e funcionários (`RF11`) |
| **Funcionário** | `carlos.abrigo@ufersa.edu.br` | Gerencia animais, solicitações e acompanhamentos |
| **Adotante (Elegível)** | `maria@email.com` / `joao@email.com` | Maiores de 18 anos com cadastro completo |
| **Adotante (Bloqueio RN04)** | `lucas.menor@email.com` | 16 anos (testa bloqueio de maioridade) |
| **Adotante (Bloqueio RN04)** | `beatriz.incompleta@email.com` | Cadastro incompleto (sem CPF/endereço) |

> 💡 O botão **"🔄 Resetar Demo (Seed)"** na barra superior recria todos os dados iniciais a qualquer momento.

---

## 2. Abrir o Banco de Dados H2

### Opção A — H2 Console no Navegador *(Recomendado — 100% nativo e sem erros)*
1. Com o Spring Boot rodando, acesse: **`http://localhost:8080/h2-console`**
2. Preencha exatamente:
   * **Driver Class:** `org.h2.Driver`
   * **JDBC URL:**
     ```text
     jdbc:h2:file:./data/adocao_db;AUTO_SERVER=TRUE
     ```
   * **User Name:** `sa`
   * **Password:** *(deixar em branco)*
3. Clique em **Connect**. Todas as 6 tabelas aparecerão na barra lateral esquerda.

---

### Opção B — Extensão Database Client (JDBC) no VS Code
> ⚠️ **Não abra** `adocao_db.mv`, `adocao_db.lock` ou `adocao_db.trace` com ícone azul de SQLite — o banco é **H2**, não SQLite! Use sempre a conexão **JDBC**.

1. Certifique-se de que o **Spring Boot já está rodando** (`./mvnw spring-boot:run`).
2. No painel **Database** → `+` → aba **JDBC**, preencha:
   * **Nome:** `Adocao Animais H2`
   * **`* JDBC URL`:**
     ```text
     jdbc:h2:file:/home/maycon/Downloads/2026.2/aps-projeto/animal-adoption-system/data/adocao_db;AUTO_SERVER=TRUE
     ```
   * **`* Caminho do driver`:**
     ```text
     /home/maycon/.m2/repository/com/h2database/h2/2.2.224/h2-2.2.224.jar
     ```
   * **Botão `⚙️ JDBC` → `Nome do driver`:**
     ```text
     org.h2.Driver
     ```
   * **Nome de usuário:** `sa`
   * **Senha:** *(deixar em branco)*
3. Clique em **Salvar** e **+ Conectar**.

> ℹ️ Em [application.properties](../src/main/resources/application.properties), a URL deve conter `;AUTO_SERVER=TRUE` para permitir o Spring Boot e o VS Code conectados ao mesmo tempo:
> ```properties
> spring.datasource.url=jdbc:h2:file:./data/adocao_db;DB_CLOSE_DELAY=-1;AUTO_SERVER=TRUE
> ```

---

## 3. Consultas SQL Prontas (Todas as 6 Tabelas)

Cole em uma nova query e pressione `Ctrl+Enter` no bloco desejado:

```sql
-- 1. Resumo: contagem de registros em todas as tabelas
SELECT 'USUARIOS'             AS tabela, COUNT(*) AS total FROM USUARIOS
UNION ALL
SELECT 'ADOTANTES',           COUNT(*) FROM ADOTANTES
UNION ALL
SELECT 'FUNCIONARIOS',        COUNT(*) FROM FUNCIONARIOS
UNION ALL
SELECT 'ANIMAIS',             COUNT(*) FROM ANIMAIS
UNION ALL
SELECT 'SOLICITACOES_ADOCAO', COUNT(*) FROM SOLICITACOES_ADOCAO
UNION ALL
SELECT 'ACOMPANHAMENTOS',     COUNT(*) FROM ACOMPANHAMENTOS;

-- 2. Todos os usuários (usando subconsulta para evitar erro de metadados no VS Code)
SELECT * FROM (
    SELECT id, nome, email, perfil
    FROM USUARIOS
) t
ORDER BY id;

-- 3. Adotantes completos (USUARIOS + ADOTANTES)
SELECT u.id, u.nome, u.email, a.cpf, a.data_nascimento, a.telefone, a.endereco
FROM ADOTANTES a
JOIN USUARIOS u ON u.id = a.id
ORDER BY u.id;

-- 4. Funcionários e Administradores (USUARIOS + FUNCIONARIOS)
SELECT u.id, u.nome, u.email, u.perfil, f.matricula, f.cargo
FROM FUNCIONARIOS f
JOIN USUARIOS u ON u.id = f.id
ORDER BY u.id;

-- 5. Catálogo de animais (usando subconsulta para evitar erro de metadados no VS Code)
SELECT * FROM (
    SELECT id, nome, especie, raca, idade, porte, sexo, status, descricao
    FROM ANIMAIS
) t
ORDER BY status, nome;

-- 6. Solicitações de adoção completas (com adotante, animal e analista)
SELECT
    s.id AS solicitacao_id,
    s.status AS status_solicitacao,
    u_adot.nome AS adotante,
    an.nome AS animal,
    an.status AS status_animal,
    u_func.nome AS analista,
    s.justificativa_rejeicao,
    s.data_solicitacao,
    s.data_analise,
    s.data_conclusao
FROM SOLICITACOES_ADOCAO s
JOIN USUARIOS u_adot ON u_adot.id = s.adotante_id
JOIN ANIMAIS an ON an.id = s.animal_id
LEFT JOIN USUARIOS u_func ON u_func.id = s.analista_id
ORDER BY s.id;

-- 7. Acompanhamentos pós-adoção
SELECT
    ac.id AS acompanhamento_id,
    ac.data_registro,
    an.nome AS animal,
    u_adot.nome AS adotante,
    u_resp.nome AS funcionario_responsavel,
    ac.condicao_animal,
    ac.observacoes
FROM ACOMPANHAMENTOS ac
JOIN SOLICITACOES_ADOCAO s ON s.id = ac.solicitacao_id
JOIN ANIMAIS an ON an.id = s.animal_id
JOIN USUARIOS u_adot ON u_adot.id = s.adotante_id
JOIN USUARIOS u_resp ON u_resp.id = ac.responsavel_id
ORDER BY ac.data_registro DESC;
```

---

## 4. Solução Rápida de Erros Comuns

### ❌ Erro 1: `java.net.BindException: Endereço já em uso` (Porta 8080 ocupada)
Descubra qual processo está usando a porta `8080` e encerre-o:
```bash
lsof -i :8080
kill <PID>
./mvnw spring-boot:run
```

### ❌ Erro 2: `MVStoreException: The file is locked: .../data/adocao_db.mv.db`
Algum processo antigo (geralmente o worker da extensão do VS Code) está travando o arquivo:
```bash
lsof data/adocao_db.mv.db
kill <PID>
./mvnw spring-boot:run
```
Depois que o Spring Boot subir, reconecte na extensão do VS Code usando a URL com `;AUTO_SERVER=TRUE`.

### ❌ Erro 3: `Table "PG_DATABASE" not found` / `Unknown data type: "REGTYPE"` no VS Code
Acontece apenas quando o **Dialeto** está em `PostgreSQL` e você roda um `SELECT` simples em tabela única. Basta envolver o `SELECT` em `SELECT * FROM (...) t` (como nos blocos 2 e 5 acima) ou abrir pelo **H2 Console** (`http://localhost:8080/h2-console`).

### ✅ Rodar os Testes Automatizados (JUnit 5)
```bash
./mvnw test
```
*(Antes de rodar os testes, se a extensão do VS Code estiver conectada sem `AUTO_SERVER=TRUE`, feche a conexão.)*
