# 🎭 Diagrama de Casos de Uso

Atores e casos de uso do **Matrículas — Sistema de Matrículas Universitárias**. As histórias de usuário que detalham cada caso estão em [historias-de-usuario.md](historias-de-usuario.md).

## Atores

| Ator                         | Tipo       | Descrição                                                                                                       |
| ---------------------------- | ---------- | --------------------------------------------------------------------------------------------------------------- |
| 🏛 **Secretaria**            | Primário   | Mantém cursos, disciplinas, professores e alunos; gera o currículo do semestre; abre e encerra o período de matrículas. |
| 🎓 **Aluno**                 | Primário   | Consulta as ofertas, matricula-se, cancela matrículas e confirma a matrícula do semestre.                       |
| 👩‍🏫 **Professor**             | Primário   | Consulta os alunos matriculados nas disciplinas que leciona.                                                    |
| 💳 **Sistema de Cobranças**  | Secundário | Sistema externo que recebe as matrículas de cada aluno para cobrá-lo.                                           |

Secretaria, aluno e professor são **usuários autenticados**: todos entram com usuário e senha (UC01) e podem trocar a senha (UC02).

## Diagrama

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

> [!NOTE]
> `«include»`: o caso de uso de origem sempre executa o de destino. `«extend»`: UC17 acrescenta comportamento a UC12 e UC13 **somente** quando o aluno já confirmou a matrícula do semestre. Em UC16, o professor vê apenas as ofertas que leciona; a secretaria vê todas.

## Descrição dos casos de uso

| ID   | Caso de uso                       | Atores                                    | Descrição                                                                                                    | História |
| ---- | --------------------------------- | ----------------------------------------- | ------------------------------------------------------------------------------------------------------------ | -------- |
| UC01 | Entrar / sair                     | Secretaria, Aluno, Professor              | Inicia e encerra a sessão com usuário (e-mail) e senha.                                                      | US01     |
| UC02 | Trocar senha                      | Secretaria, Aluno, Professor              | Altera a senha informando a atual.                                                                           | US02     |
| UC03 | Manter cursos                     | Secretaria                                | Cadastra, consulta, edita e exclui cursos (nome, créditos e disciplinas).                                    | US03     |
| UC04 | Manter disciplinas                | Secretaria                                | Cadastra, consulta, edita e exclui disciplinas (código, nome, créditos e valor).                             | US04     |
| UC05 | Manter professores                | Secretaria                                | Cadastra, consulta, edita e exclui professores, com senha inicial.                                           | US05     |
| UC06 | Manter alunos                     | Secretaria                                | Cadastra, consulta, edita e desativa alunos, com curso, número de matrícula e senha inicial.                 | US06     |
| UC07 | Gerar currículo do semestre       | Secretaria                                | Cria o semestre e define as disciplinas ofertadas, cada uma com seu professor.                               | US07     |
| UC08 | Abrir período de matrículas       | Secretaria                                | Define as datas e abre o período em que os alunos podem se matricular.                                       | US08     |
| UC09 | Encerrar período de matrículas    | Secretaria                                | Ativa as ofertas com 3 alunos ou mais, cancela as demais e notifica a cobrança dos alunos afetados.           | US09     |
| UC10 | Acompanhar ofertas                | Secretaria                                | Mostra inscritos, vagas e situação de cada oferta do semestre.                                               | US10     |
| UC11 | Consultar disciplinas ofertadas   | Aluno                                     | Lista as ofertas do semestre com professor, valor e vagas restantes.                                         | US11     |
| UC12 | Matricular-se em disciplina       | Aluno                                     | Inscreve o aluno numa oferta como obrigatória (até 4) ou optativa (até 2), respeitando o limite de 60 alunos. | US12     |
| UC13 | Cancelar matrícula                | Aluno                                     | Cancela uma matrícula durante o período e libera a vaga.                                                     | US13     |
| UC14 | Consultar minhas matrículas       | Aluno                                     | Mostra as matrículas do semestre, vagas de obrigatória/optativa usadas, créditos e valor total.              | US14     |
| UC15 | Confirmar matrícula do semestre   | Aluno                                     | Confirma as matrículas e dispara a notificação de cobrança.                                                  | US15     |
| UC16 | Consultar alunos da disciplina    | Professor, Secretaria                     | Lista os alunos matriculados numa oferta.                                                                    | US16     |
| UC17 | Notificar cobrança                | Sistema de Cobranças                      | Envia ao sistema de cobranças as disciplinas e o valor total do aluno no semestre.                           | US17     |

## Fluxo principal: um semestre de matrículas

```mermaid
sequenceDiagram
    actor Sec as Secretaria
    participant S as Sistema de Matrículas
    actor A as Aluno
    actor P as Professor
    participant C as Sistema de Cobranças

    Sec->>S: Gerar currículo (ofertas + professores)
    Sec->>S: Abrir período de matrículas (início, fim)
    A->>S: Consultar ofertas
    A->>S: Matricular-se (até 4 obrigatórias + 2 optativas)
    Note over S: Oferta com 60 alunos fica "Lotada"
    opt Ajustes durante o período
        A->>S: Cancelar matrícula / matricular-se em outra
    end
    A->>S: Confirmar matrícula do semestre
    S->>C: Notificar cobrança (disciplinas + valor total)
    Sec->>S: Encerrar período de matrículas
    Note over S: ≥ 3 alunos: oferta "Ativa"<br/>< 3 alunos: oferta "Cancelada"
    S->>C: Notificar ajustes dos alunos afetados
    P->>S: Consultar alunos das minhas disciplinas
```

---

## 🕓 Histórico de versões

| Versão | Data       | Entrega           | Alterações      |
| ------ | ---------- | ----------------- | --------------- |
| v1     | 02/12/2026 | Modelo de Análise | Versão inicial. |
