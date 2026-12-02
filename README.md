<table>
  <tr>
    <td width="800px">
      <div align="justify">
        Sistema web de <b>matrículas universitárias</b>: a <b>secretaria</b> mantém cursos, disciplinas, professores e alunos e gera o currículo de cada semestre; os <b>alunos</b> se matriculam nas disciplinas durante o período de matrículas; os <b>professores</b> consultam os alunos de cada disciplina; e o <b>sistema de cobranças</b> é notificado das matrículas.
      </div>
    </td>
  </tr>
</table>

---

# 🏷 Matrículas — Sistema de Matrículas Universitárias 🎓

> [!NOTE]
> Projeto em construção. Este README é preenchido a cada entrega do laboratório, seguindo o template da disciplina.

## 🚧 Status do Projeto

![Status](https://img.shields.io/badge/status-em%20desenvolvimento-E4A449?style=for-the-badge)
![Versão](https://img.shields.io/badge/versão-0.0.1-060504?style=for-the-badge)

![Java](https://img.shields.io/badge/Java-25-ED8B00?style=for-the-badge&logo=openjdk&logoColor=white)
![Spring Boot](https://img.shields.io/badge/Spring%20Boot-4.0-6DB33F?style=for-the-badge&logo=springboot&logoColor=white)
![Maven](https://img.shields.io/badge/Maven-C71A36?style=for-the-badge&logo=apachemaven&logoColor=white)
![React](https://img.shields.io/badge/React-19-61DAFB?style=for-the-badge&logo=react&logoColor=black)
![Vite](https://img.shields.io/badge/Vite-646CFF?style=for-the-badge&logo=vite&logoColor=white)
![MongoDB Atlas](https://img.shields.io/badge/MongoDB-Atlas-47A248?style=for-the-badge&logo=mongodb&logoColor=white)
![GitHub repo size](https://img.shields.io/github/repo-size/lsivolella/Lab3?style=for-the-badge)
![GitHub last commit](https://img.shields.io/github/last-commit/lsivolella/Lab3?style=for-the-badge)

---

## 📚 Índice

- [Sobre o Projeto](#-sobre-o-projeto)
- [Funcionalidades Principais](#-funcionalidades-principais)
- [Perfis de Usuário](#-perfis-de-usuário)
- [Regras de Negócio e Decisões de Projeto](#-regras-de-negócio-e-decisões-de-projeto)
- [Modelagem](#-modelagem)
    - [Diagrama de Casos de Uso](#-diagrama-de-casos-de-uso)
    - [Histórias de Usuário](#-histórias-de-usuário)
- [Tecnologias Utilizadas](#-tecnologias-utilizadas)
- [Instalação e Execução](#-instalação-e-execução)
    - [Variáveis de Ambiente](#-variáveis-de-ambiente)
    - [Como Executar a Aplicação](#-como-executar-a-aplicação)
    - [Contas de Demonstração](#-contas-de-demonstração)
    - [Testes](#-testes)
- [Autores](#-autores)
- [Contribuição](#-contribuição)
- [Agradecimentos](#-agradecimentos)
- [Licença](#-licença)

---

## 📝 Sobre o Projeto

O **Matrículas** é o protótipo desenvolvido no **Laboratório 03** da disciplina **Desenvolvimento e Integração de Aplicações Web (DIAW)** da PUC Minas: um sistema para informatizar as matrículas de uma universidade.

A **secretaria** gera o currículo de cada semestre e mantém as informações sobre cursos, disciplinas, professores e alunos. Durante o **período de matrículas**, cada aluno escolhe até **4 disciplinas obrigatórias** (1ª opção) e **2 optativas** (alternativas), podendo cancelar matrículas enquanto o período estiver aberto. Ao fim do período, só as disciplinas com pelo menos **3 alunos** vão ocorrer; as demais são canceladas. Cada disciplina aceita no máximo **60 alunos**.

Quando o aluno confirma a matrícula do semestre, o **sistema de cobranças** é notificado para cobrá-lo pelas disciplinas. Os **professores** consultam os alunos matriculados nas disciplinas que lecionam.

> [!NOTE]
> O sistema só pode ser utilizado após autenticação (login com usuário e senha), para alunos, professores e secretaria.

---

## ✨ Funcionalidades Principais

> [!NOTE]
> Funcionalidades previstas no Modelo de Análise. A lista é atualizada conforme a implementação avança.

- 🔐 **Autenticação:** login com usuário (e-mail) e senha para alunos, professores e secretaria; troca de senha.
- 🗂 **Cadastros da secretaria:** cursos (nome, créditos e disciplinas), disciplinas (código, nome, créditos e valor), professores e alunos.
- 📅 **Currículo do semestre:** disciplinas ofertadas no semestre, cada uma com seu professor.
- ⏱ **Período de matrículas:** abertura com datas de início e fim e encerramento com ativação ou cancelamento das disciplinas.
- 📝 **Matrícula:** o aluno se matricula em até 4 disciplinas obrigatórias e 2 optativas, cancela matrículas e confirma a matrícula do semestre.
- 👥 **Turmas do professor:** lista de alunos matriculados em cada disciplina que leciona.
- 💳 **Integração com cobranças:** notificação ao sistema de cobranças com as disciplinas e o valor total do aluno.

---

## 👥 Perfis de Usuário

| Perfil                      | Quem é                                         | O que faz no sistema                                                                                                                          |
| --------------------------- | ---------------------------------------------- | --------------------------------------------------------------------------------------------------------------------------------------------- |
| 🏛 **Secretaria**           | Funcionário da secretaria da universidade      | Mantém cursos, disciplinas, professores e alunos; gera o currículo do semestre; abre e encerra o período de matrículas; acompanha as ofertas |
| 🎓 **Aluno**                | Estudante vinculado a um curso                 | Consulta as disciplinas ofertadas; matricula-se; cancela matrículas; confirma a matrícula do semestre; consulta as próprias matrículas         |
| 👩‍🏫 **Professor**            | Docente da universidade                        | Consulta os alunos matriculados nas disciplinas que leciona                                                                                   |
| 💳 **Sistema de Cobranças** | Sistema externo (ator secundário)              | Recebe as matrículas de cada aluno no semestre para cobrá-lo                                                                                  |

> [!NOTE]
> Não há autocadastro: a secretaria cria as contas de alunos e professores com uma senha inicial, e a conta da secretaria é criada pelo sistema na instalação.

---

## 📏 Regras de Negócio e Decisões de Projeto

- **Limites por aluno:** até **4 matrículas obrigatórias** (1ª opção) e **2 optativas** (alternativas) por semestre, sem repetir disciplina. O tipo é escolhido pelo aluno no momento da matrícula.
- **Período de matrículas:** matricular e cancelar só são possíveis entre as datas de início e fim definidas pela secretaria, e enquanto o período não for encerrado. Só um semestre fica com o período aberto por vez.
- **Ciclo de vida de um semestre:**

    ```mermaid
    stateDiagram-v2
        [*] --> PLANEJAMENTO: secretaria cria o semestre
        PLANEJAMENTO --> PLANEJAMENTO: secretaria altera o currículo
        PLANEJAMENTO --> MATRICULAS_ABERTAS: secretaria abre o período
        MATRICULAS_ABERTAS --> ENCERRADO: secretaria encerra o período
        ENCERRADO --> [*]
    ```

    No código, os estados são `PLANNING`, `ENROLLMENT_OPEN` e `CLOSED`. Com o período aberto, os alunos só conseguem se matricular entre as datas de início e fim.

- **Limite de 60 alunos:** ao atingir 60 inscritos, a oferta fica _Lotada_ e para de aceitar matrículas. A contagem de vagas é atualizada de forma atômica no banco, para dois alunos não ocuparem a última vaga ao mesmo tempo. Se alguém cancelar com o período aberto, a oferta volta a aceitar matrículas.
- **Mínimo de 3 alunos:** no encerramento do período, ofertas com 3 ou mais alunos ficam _Ativas_ (vão ocorrer no semestre); com menos, ficam _Canceladas_, junto com as matrículas nelas.
- **Ciclo de vida de uma oferta:**

    ```mermaid
    stateDiagram-v2
        [*] --> ABERTA: secretaria gera o currículo
        ABERTA --> LOTADA: 60º aluno matriculado
        LOTADA --> ABERTA: um aluno cancela (período aberto)
        ABERTA --> ATIVA: encerramento com ≥ 3 alunos
        LOTADA --> ATIVA: encerramento
        ABERTA --> CANCELADA: encerramento com < 3 alunos
        ATIVA --> [*]
        CANCELADA --> [*]
    ```

    No código, os estados são `OPEN`, `FULL`, `ACTIVE` e `CANCELLED`.

- **Notificação de cobrança:** o sistema de cobranças é notificado quando o aluno **confirma a matrícula do semestre**. Depois da confirmação, cada nova matrícula ou cancelamento envia a nova situação, que substitui a anterior. No encerramento do período, os alunos afetados por disciplinas canceladas geram um **aviso de ajuste**, e as matrículas ainda não confirmadas são confirmadas automaticamente e notificadas.
- **Sistema de cobranças simulado:** por ser externo, o sistema de cobranças é representado por uma interface no backend; a implementação do protótipo registra cada notificação no banco e no log.

---

## 📐 Modelagem

Os artefatos de modelagem ficam na pasta [`docs/`](docs), versionados junto com o código. Os diagramas são escritos em Mermaid, e o GitHub os exibe como imagens. Cada documento tem uma seção **Histórico de versões**.

- 🎭 **Diagrama de casos de uso:** [docs/casos-de-uso.md](docs/casos-de-uso.md)
- 📖 **Histórias de usuário:** [docs/historias-de-usuario.md](docs/historias-de-usuario.md)
- 🧩 **Diagrama de classes (domínio e camada de serviço):** [docs/diagrama-de-classes.md](docs/diagrama-de-classes.md)
- 📦 **Diagrama de pacotes (visão lógica):** [docs/diagrama-de-pacotes.md](docs/diagrama-de-pacotes.md)
- 🗃 **Modelo de dados (coleções do MongoDB):** [docs/modelo-de-dados.md](docs/modelo-de-dados.md)
- 🕓 **Versões entregues dos modelos:** [docs/versoes](docs/versoes)

### 🎭 Diagrama de Casos de Uso

```mermaid
flowchart LR
    secretaria["🏛 Secretaria"]
    aluno["🎓 Aluno"]
    professor["👩‍🏫 Professor"]
    cobrancas["💳 Sistema de Cobranças"]

    subgraph sistema["Sistema de Matrículas"]
        direction TB
        UC01(["UC01 · Entrar / sair"])
        UC02(["UC02 · Trocar senha"])
        UC03(["UC03 · Manter cursos"])
        UC04(["UC04 · Manter disciplinas"])
        UC05(["UC05 · Manter professores"])
        UC06(["UC06 · Manter alunos"])
        UC07(["UC07 · Gerar currículo do semestre"])
        UC08(["UC08 · Abrir período de matrículas"])
        UC09(["UC09 · Encerrar período de matrículas"])
        UC10(["UC10 · Acompanhar ofertas"])
        UC11(["UC11 · Consultar disciplinas ofertadas"])
        UC12(["UC12 · Matricular-se em disciplina"])
        UC13(["UC13 · Cancelar matrícula"])
        UC14(["UC14 · Consultar minhas matrículas"])
        UC15(["UC15 · Confirmar matrícula do semestre"])
        UC16(["UC16 · Consultar alunos da disciplina"])
        UC17(["UC17 · Notificar cobrança"])
    end

    secretaria --- UC01
    secretaria --- UC02
    secretaria --- UC03
    secretaria --- UC04
    secretaria --- UC05
    secretaria --- UC06
    secretaria --- UC07
    secretaria --- UC08
    secretaria --- UC09
    secretaria --- UC10
    secretaria --- UC16

    aluno --- UC01
    aluno --- UC02
    aluno --- UC11
    aluno --- UC12
    aluno --- UC13
    aluno --- UC14
    aluno --- UC15

    professor --- UC01
    professor --- UC02
    professor --- UC16

    UC12 -. "«include»" .-> UC11
    UC15 -. "«include»" .-> UC17
    UC09 -. "«include»" .-> UC17
    UC17 -. "«extend»" .-> UC12
    UC17 -. "«extend»" .-> UC13
    UC17 --- cobrancas
```

A descrição de cada caso de uso e o fluxo principal de um semestre estão em [docs/casos-de-uso.md](docs/casos-de-uso.md).

### 📖 Histórias de Usuário

| ID   | Papel                | História                                                                                                                                         | Prioridade |
| ---- | -------------------- | ------------------------------------------------------------------------------------------------------------------------------------------------ | ---------- |
| US01 | Usuário              | **Como** usuário, **quero** entrar com meu usuário e minha senha, **para** usar as funções do meu perfil.                                         | Alta       |
| US02 | Usuário              | **Como** usuário, **quero** trocar minha senha, **para** substituir a senha inicial e manter minha conta segura.                                  | Média      |
| US03 | Secretaria           | **Como** secretaria, **quero** manter os cursos, **para** organizar as disciplinas que cada curso oferece.                                        | Alta       |
| US04 | Secretaria           | **Como** secretaria, **quero** manter as disciplinas, **para** poder ofertá-las nos semestres.                                                    | Alta       |
| US05 | Secretaria           | **Como** secretaria, **quero** manter os professores, **para** que eles possam lecionar e acessar o sistema.                                      | Alta       |
| US06 | Secretaria           | **Como** secretaria, **quero** manter os alunos, **para** que eles possam se matricular.                                                          | Alta       |
| US07 | Secretaria           | **Como** secretaria, **quero** montar o currículo do semestre com as disciplinas e seus professores, **para** que os alunos saibam em que podem se matricular. | Alta       |
| US08 | Secretaria           | **Como** secretaria, **quero** abrir o período de matrículas, **para** que os alunos possam se matricular.                                         | Alta       |
| US09 | Secretaria           | **Como** secretaria, **quero** encerrar o período de matrículas, **para** definir quais disciplinas vão ocorrer no semestre.                       | Alta       |
| US10 | Secretaria           | **Como** secretaria, **quero** ver a situação de cada disciplina ofertada, **para** acompanhar o andamento das matrículas.                         | Média      |
| US11 | Aluno                | **Como** aluno, **quero** ver as disciplinas ofertadas no semestre, **para** escolher em quais vou me matricular.                                  | Alta       |
| US12 | Aluno                | **Como** aluno, **quero** me matricular numa disciplina como obrigatória ou optativa, **para** cursá-la no semestre.                              | Alta       |
| US13 | Aluno                | **Como** aluno, **quero** cancelar uma matrícula, **para** desistir da disciplina.                                                                | Alta       |
| US14 | Aluno                | **Como** aluno, **quero** ver minhas matrículas do semestre, **para** saber em que disciplinas estou inscrito.                                    | Alta       |
| US15 | Aluno                | **Como** aluno, **quero** confirmar minhas matrículas do semestre, **para** que eu seja cobrado pelas disciplinas.                                | Alta       |
| US16 | Professor            | **Como** professor, **quero** ver os alunos matriculados em cada disciplina que leciono, **para** me preparar para as aulas.                       | Alta       |
| US17 | Sistema de Cobranças | **Como** sistema de cobranças, **quero** ser notificado das matrículas de cada aluno no semestre, **para** cobrá-lo pelas disciplinas.            | Alta       |

Os critérios de aceitação de cada história estão em [docs/historias-de-usuario.md](docs/historias-de-usuario.md).

---

## 🛠 Tecnologias Utilizadas

### 💻 Front-end

- **Framework:** React 19 com TypeScript
- **Build tool:** Vite
- **Rotas:** React Router
- **Estilo:** Tailwind CSS

### 🖥 Back-end

- **Linguagem/Runtime:** Java 25
- **Framework:** Spring Boot 4.0.x (Web MVC, Security, Validation, Data MongoDB)
- **Build e dependências:** Apache Maven
- **Banco de dados:** MongoDB Atlas
- **Documentação da API:** springdoc-openapi (Swagger UI)

---

## 🔧 Instalação e Execução

### Pré-requisitos

- **Java JDK 25** (backend; o Maven Wrapper do projeto baixa o Maven)
- **Node.js** LTS com **npm** (frontend)
- Um cluster **MongoDB Atlas** (o plano gratuito M0 basta)

### 🔑 Variáveis de Ambiente

O backend lê os segredos de `backend/.env`, que é ignorado pelo Git. Copie o exemplo e preencha a _connection string_ do Atlas (**Database → Connect → Drivers**):

```bash
cp backend/.env.example backend/.env
```

| Variável                  | Descrição                                                        |
| ------------------------- | ---------------------------------------------------------------- |
| `MONGODB_URI`             | _Connection string_ do Atlas, com usuário e senha do banco.      |
| `MONGODB_DATABASE`        | Nome do banco (padrão: `matriculas`).                            |
| `SEED_SECRETARY_EMAIL`    | E-mail da conta da secretaria criada na primeira execução.       |
| `SEED_SECRETARY_PASSWORD` | Senha dessa conta. Sem ela, a conta não é criada.                |
| `SEED_DEMO_PASSWORD`      | Senha do professor e do aluno de demonstração.                   |

> [!IMPORTANT]
> Escreva os valores sem aspas: o arquivo é lido como `.properties`, e as aspas passariam a fazer parte do valor.

### ⚡ Como Executar a Aplicação

Em dois terminais:

```bash
# Terminal 1 - backend (http://localhost:8080)
cd backend
./mvnw spring-boot:run
```

```bash
# Terminal 2 - frontend (http://localhost:5173)
cd frontend
npm install
npm run dev
```

O frontend encaminha as chamadas `/api` para o backend (proxy do Vite). A documentação da API (Swagger UI) fica em **http://localhost:8080/docs**.

### 🔐 Contas de Demonstração

Ninguém se cadastra sozinho: a secretaria cria professores e alunos. Na primeira execução, o backend cria as contas abaixo (apenas as que ainda não existem), com as senhas definidas no `.env`:

| Perfil     | E-mail                      | Observação                                       |
| ---------- | --------------------------- | ------------------------------------------------ |
| Secretaria | `secretaria@matriculas.edu` | Conta inicial da secretaria (`SEED_SECRETARY_*`). |
| Professor  | `professor@matriculas.edu`  | Ana Ribeiro.                                     |
| Aluno      | `aluno@matriculas.edu`      | Bruno Almeida, do curso Engenharia de Software.  |

O login usa sessão (cookie `JSESSIONID`) com proteção CSRF; cada área da API é liberada apenas para o perfil correspondente.

### 🧪 Testes

```bash
cd backend
./mvnw test
```

Os testes de login (`AuthControllerTests`) não precisam do banco; o teste `contextLoads` conecta ao Atlas configurado no `.env`.

---

## 👥 Autores

| 👤 Nome         | 🖼 Foto                                                                                  | :octocat: GitHub                             | 📤 E-mail                                                   |
| --------------- | --------------------------------------------------------------------------------------- | -------------------------------------------- | ----------------------------------------------------------- |
| Lucas Sivolella | <img src="https://github.com/lsivolella.png" width="60" alt="Foto de Lucas Sivolella"/> | [@lsivolella](https://github.com/lsivolella) | [lucassivolella@gmail.com](mailto:lucassivolella@gmail.com) |

---

## 🤝 Contribuição

1. Faça um _fork_ do projeto.
2. Crie uma branch: `git checkout -b feature/minha-feature`.
3. Faça commits seguindo o padrão **Conventional Commits**: `git commit -m "feat(frontend): add new feature"`.
4. Envie a branch: `git push origin feature/minha-feature`.
5. Abra um _Pull Request_.

> [!IMPORTANT]
> O padrão de mensagens de commit do projeto está descrito em [`COMMIT.md`](COMMIT.md).

---

## 🙏 Agradecimentos

- **PUC Minas — Engenharia de Software**, pela disciplina e pelo enunciado do laboratório.
- **Prof. João Paulo Carneiro Aramuni**, pela orientação e pelos materiais da disciplina.

---

## 📄 Licença

Projeto acadêmico desenvolvido para a disciplina DIAW da PUC Minas. Nenhuma licença de uso foi definida até o momento.
