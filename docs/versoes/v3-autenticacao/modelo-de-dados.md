# 🗃 Modelo de Dados

Coleções do **Matrículas** no **MongoDB Atlas** (banco `matriculas`). São mapeadas pelo Spring Data MongoDB a partir das classes do pacote `model` (veja o [diagrama de classes](diagrama-de-classes.md)), com nomes de campos em `camelCase`.

## Coleções

```mermaid
erDiagram
    users {
        ObjectId _id PK
        string _class "student | professor | secretary"
        string name
        string email UK "usuário do login"
        string passwordHash "BCrypt"
        string role "STUDENT | PROFESSOR | SECRETARY"
        string registrationNumber UK "só alunos"
        ObjectId courseId FK "só alunos"
        date createdAt
        date updatedAt
        date deletedAt "exclusão lógica"
    }

    courses {
        ObjectId _id PK
        string name UK
        int credits
        array subjectIds FK "ids de subjects"
    }

    subjects {
        ObjectId _id PK
        string code UK
        string name
        int credits
        decimal price "Decimal128"
    }

    semesters {
        ObjectId _id PK
        int year UK "único com term"
        int term UK "1 ou 2"
        date enrollmentStart
        date enrollmentEnd
        string status "PLANNING | ENROLLMENT_OPEN | CLOSED"
        date closedAt
    }

    offerings {
        ObjectId _id PK
        ObjectId semesterId FK, UK "único com subjectId"
        ObjectId subjectId FK, UK
        ObjectId professorId FK "users (professor)"
        int enrolledCount "0 a 60"
        string status "OPEN | FULL | ACTIVE | CANCELLED"
    }

    registrations {
        ObjectId _id PK
        ObjectId studentId FK, UK "único com semesterId"
        ObjectId semesterId FK, UK
        array enrollments "embutidos"
        date confirmedAt
        date createdAt
        date updatedAt
    }

    enrollment {
        ObjectId offeringId FK
        ObjectId subjectId FK
        string subjectCode "cópia"
        string subjectName "cópia"
        int credits "cópia"
        decimal price "cópia"
        string type "MANDATORY | ELECTIVE"
        string status "ACTIVE | CANCELLED"
        string cancellationReason "STUDENT_REQUEST | OFFERING_CANCELLED"
        date enrolledAt
        date cancelledAt
    }

    billing_notifications {
        ObjectId _id PK
        ObjectId studentId FK
        ObjectId semesterId FK
        string type "CONFIRMATION | UPDATE | ADJUSTMENT"
        array items "embutidos"
        decimal totalAmount
        date sentAt
    }

    billing_item {
        string subjectCode
        string subjectName
        int credits
        decimal price
    }

    users }o--|| courses : "courseId (aluno)"
    courses }o--o{ subjects : subjectIds
    offerings }o--|| semesters : semesterId
    offerings }o--|| subjects : subjectId
    offerings }o--|| users : "professorId"
    registrations }o--|| users : "studentId"
    registrations }o--|| semesters : semesterId
    registrations ||--o{ enrollment : "embute"
    enrollment }o--|| offerings : offeringId
    billing_notifications }o--|| users : studentId
    billing_notifications }o--|| semesters : semesterId
    billing_notifications ||--o{ billing_item : "embute"
```

`enrollment` e `billing_item` **não são coleções**: são subdocumentos guardados dentro de `registrations.enrollments` e `billing_notifications.items`.

## Decisões de modelagem

- **Uma coleção para todos os usuários.** `Student`, `Professor` e `Secretary` herdam de `User` e ficam na coleção `users`. O Spring Data grava o tipo em `_class` (com `@TypeAlias`) para recriar a subclasse certa na leitura; o login busca só pelo `email`, sem precisar saber o papel.
- **Referências por id.** Os documentos se ligam por `ObjectId` (`courseId`, `subjectId`, `professorId`…), sem `@DBRef`. As consultas que juntam dados de várias coleções são feitas nos _services_.
- **Inscrições embutidas na matrícula do semestre.** Cada `registrations` reúne todas as inscrições do aluno no semestre. Assim, os limites de 4 obrigatórias e 2 optativas são conferidos num único documento, e a lista de alunos de uma oferta sai de uma consulta por `enrollments.offeringId`.
- **Cópia dos dados da disciplina.** Cada inscrição guarda código, nome, créditos e valor da disciplina no momento da inscrição, para que uma mudança posterior de preço não altere o que já foi cobrado.
- **Contador de vagas.** `offerings.enrolledCount` é atualizado com `findAndModify` condicional (`status = OPEN` e `enrolledCount < 60`), uma operação atômica do MongoDB: se dois alunos disputarem a última vaga, só um consegue.
- **Transações.** Inscrever, cancelar e encerrar o período alteram mais de um documento (`offerings` e `registrations`), então rodam numa transação do MongoDB (`@Transactional` com `MongoTransactionManager`). O Atlas usa _replica set_, que suporta transações, inclusive no plano gratuito.
- **Valores monetários.** `price` e `totalAmount` são `BigDecimal` no Java e `Decimal128` no MongoDB, sem erros de arredondamento.

## Índices

| Coleção                 | Índice                                  | Tipo   | Para quê                                                    |
| ----------------------- | --------------------------------------- | ------ | ----------------------------------------------------------- |
| `users`                 | `email`                                 | único  | Login e e-mail sem repetição.                               |
| `users`                 | `registrationNumber`                    | único, esparso | Número de matrícula sem repetição (só alunos têm o campo). |
| `courses`               | `name`                                  | único  | Nome de curso sem repetição.                                |
| `subjects`              | `code`                                  | único  | Código de disciplina sem repetição.                         |
| `semesters`             | `year` + `term`                         | único  | Um documento por semestre.                                  |
| `offerings`             | `semesterId` + `subjectId`              | único  | Disciplina no máximo uma vez por currículo.                 |
| `offerings`             | `professorId`                           | simples | Disciplinas de um professor.                               |
| `registrations`         | `studentId` + `semesterId`              | único  | Uma matrícula por aluno por semestre.                       |
| `registrations`         | `enrollments.offeringId`                | simples | Lista de alunos de uma oferta.                             |
| `billing_notifications` | `studentId` + `semesterId`              | simples | Histórico de cobrança do aluno.                            |

## Exemplo de documento: `registrations`

```json
{
    "_id": { "$oid": "6750a1f0c2b7e81a3d9f0001" },
    "studentId": { "$oid": "6750a1f0c2b7e81a3d9f0a10" },
    "semesterId": { "$oid": "6750a1f0c2b7e81a3d9f0b20" },
    "enrollments": [
        {
            "offeringId": { "$oid": "6750a1f0c2b7e81a3d9f0c31" },
            "subjectId": { "$oid": "6750a1f0c2b7e81a3d9f0d41" },
            "subjectCode": "ES101",
            "subjectName": "Algoritmos e Estruturas de Dados",
            "credits": 4,
            "price": { "$numberDecimal": "850.00" },
            "type": "MANDATORY",
            "status": "ACTIVE",
            "enrolledAt": { "$date": "2027-01-20T13:05:00Z" }
        },
        {
            "offeringId": { "$oid": "6750a1f0c2b7e81a3d9f0c32" },
            "subjectId": { "$oid": "6750a1f0c2b7e81a3d9f0d42" },
            "subjectCode": "ES230",
            "subjectName": "Computação Gráfica",
            "credits": 2,
            "price": { "$numberDecimal": "420.00" },
            "type": "ELECTIVE",
            "status": "CANCELLED",
            "cancellationReason": "OFFERING_CANCELLED",
            "enrolledAt": { "$date": "2027-01-20T13:07:00Z" },
            "cancelledAt": { "$date": "2027-02-01T03:00:00Z" }
        }
    ],
    "confirmedAt": { "$date": "2027-01-21T10:00:00Z" },
    "createdAt": { "$date": "2027-01-20T13:05:00Z" },
    "updatedAt": { "$date": "2027-02-01T03:00:00Z" }
}
```

---

## 🕓 Histórico de versões

| Versão | Data       | Entrega            | Alterações      |
| ------ | ---------- | ------------------ | --------------- |
| v1     | 02/12/2026 | Projeto Estrutural | Versão inicial. |
