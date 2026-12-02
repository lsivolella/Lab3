# 🧩 Diagrama de Classes

Classes do **Matrículas — Sistema de Matrículas Universitárias**, em duas visões:

1. **Modelo de domínio** (pacotes `com.lucas.matriculas.model` e `com.lucas.matriculas.enums`): documentos do MongoDB, objetos embutidos e enumerações, com atributos e métodos.
2. **Camada de serviço** (pacotes `service`, `billing` e `repository`): as regras de negócio, a integração com o sistema de cobranças e as consultas especiais ao banco.

Os nomes no código estão em inglês; a tabela [Glossário](#glossário) traz a correspondência com os termos do enunciado.

## 1. Modelo de domínio

```mermaid
classDiagram
    direction TB

    class User {
        <<abstract>>
        -String id
        -String name
        -String email
        -String passwordHash
        -Role role
        -Instant createdAt
        -Instant updatedAt
        -Instant deletedAt
        +isActive() boolean
        +deactivate(Instant now) void
    }

    class Student {
        -String registrationNumber
        -String courseId
    }

    class Professor

    class Secretary

    class Course {
        -String id
        -String name
        -int credits
        -List~String~ subjectIds
        +addSubject(String subjectId) void
        +removeSubject(String subjectId) void
        +hasSubject(String subjectId) boolean
    }

    class Subject {
        -String id
        -String code
        -String name
        -int credits
        -BigDecimal price
    }

    class Semester {
        -String id
        -int year
        -int term
        -LocalDate enrollmentStart
        -LocalDate enrollmentEnd
        -SemesterStatus status
        -Instant closedAt
        +getLabel() String
        +canEditCurriculum() boolean
        +openEnrollment(LocalDate start, LocalDate end) void
        +isEnrollmentOpen(LocalDate today) boolean
        +close(Instant now) void
    }

    class SubjectOffering {
        +int MAX_STUDENTS = 60$
        +int MIN_STUDENTS = 3$
        -String id
        -String semesterId
        -String subjectId
        -String professorId
        -int enrolledCount
        -OfferingStatus status
        +remainingSeats() int
        +isAcceptingEnrollments() boolean
        +resolveEnrollmentPeriod() OfferingStatus
    }

    class Registration {
        -String id
        -String studentId
        -String semesterId
        -List~Enrollment~ enrollments
        -Instant confirmedAt
        -Instant createdAt
        -Instant updatedAt
        +isConfirmed() boolean
        +activeEnrollments() List~Enrollment~
        +countActive(EnrollmentType type) int
        +findActive(String offeringId) Optional~Enrollment~
        +enroll(SubjectOffering offering, Subject subject, EnrollmentType type, Instant now) Enrollment
        +cancel(String offeringId, CancellationReason reason, Instant now) Enrollment
        +confirm(Instant now) void
        +totalCredits() int
        +totalAmount() BigDecimal
    }

    class Enrollment {
        <<embedded>>
        -String offeringId
        -String subjectId
        -String subjectCode
        -String subjectName
        -int credits
        -BigDecimal price
        -EnrollmentType type
        -EnrollmentStatus status
        -CancellationReason cancellationReason
        -Instant enrolledAt
        -Instant cancelledAt
        +isActive() boolean
        +cancel(CancellationReason reason, Instant now) void
    }

    class BillingNotification {
        -String id
        -String studentId
        -String semesterId
        -BillingNotificationType type
        -List~BillingItem~ items
        -BigDecimal totalAmount
        -Instant sentAt
        +from(Registration registration, BillingNotificationType type, Instant now)$ BillingNotification
    }

    class BillingItem {
        <<embedded>>
        -String subjectCode
        -String subjectName
        -int credits
        -BigDecimal price
    }

    class Role {
        <<enumeration>>
        STUDENT
        PROFESSOR
        SECRETARY
    }

    class SemesterStatus {
        <<enumeration>>
        PLANNING
        ENROLLMENT_OPEN
        CLOSED
    }

    class OfferingStatus {
        <<enumeration>>
        OPEN
        FULL
        ACTIVE
        CANCELLED
    }

    class EnrollmentType {
        <<enumeration>>
        MANDATORY
        ELECTIVE
        -int limit
        +getLimit() int
    }

    class EnrollmentStatus {
        <<enumeration>>
        ACTIVE
        CANCELLED
    }

    class CancellationReason {
        <<enumeration>>
        STUDENT_REQUEST
        OFFERING_CANCELLED
    }

    class BillingNotificationType {
        <<enumeration>>
        CONFIRMATION
        UPDATE
        ADJUSTMENT
    }

    User <|-- Student
    User <|-- Professor
    User <|-- Secretary

    Student "*" --> "1" Course : courseId
    Course "*" o-- "*" Subject : subjectIds

    SubjectOffering "*" --> "1" Semester : semesterId
    SubjectOffering "*" --> "1" Subject : subjectId
    SubjectOffering "*" --> "1" Professor : professorId

    Registration "*" --> "1" Student : studentId
    Registration "*" --> "1" Semester : semesterId
    Registration "1" *-- "0..*" Enrollment : enrollments
    Enrollment "*" --> "1" SubjectOffering : offeringId

    BillingNotification "*" --> "1" Student : studentId
    BillingNotification "*" --> "1" Semester : semesterId
    BillingNotification "1" *-- "0..*" BillingItem : items

    User ..> Role
    Semester ..> SemesterStatus
    SubjectOffering ..> OfferingStatus
    Enrollment ..> EnrollmentType
    Enrollment ..> EnrollmentStatus
    Enrollment ..> CancellationReason
    BillingNotification ..> BillingNotificationType
```

### Classes do domínio

| Classe                | Responsabilidade                                                                                                                                                           |
| --------------------- | -------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| `User`                | Conta de acesso, abstrata: nome, e-mail (usado como usuário no login), senha (hash BCrypt) e papel. A exclusão é lógica (`deletedAt`).                                    |
| `Student`             | Aluno: número de matrícula e curso.                                                                                                                                        |
| `Professor`           | Professor; leciona as disciplinas ofertadas (`SubjectOffering.professorId`).                                                                                              |
| `Secretary`           | Secretaria; mantém os cadastros e conduz o semestre.                                                                                                                       |
| `Course`              | Curso: nome, número de créditos e as disciplinas que o compõem.                                                                                                            |
| `Subject`             | Disciplina: código, nome, créditos e valor cobrado do aluno.                                                                                                               |
| `Semester`            | Semestre (ex.: 2027/1) e seu período de matrículas. O conjunto das suas ofertas é o **currículo do semestre**.                                                            |
| `SubjectOffering`     | Disciplina ofertada num semestre, com o professor responsável, o número de inscritos e a situação.                                                                        |
| `Registration`        | **Matrícula do aluno no semestre**: reúne as inscrições em disciplinas, aplica os limites de 4 obrigatórias e 2 optativas e guarda a confirmação.                        |
| `Enrollment`          | Inscrição numa disciplina ofertada, embutida na `Registration`. Copia código, nome, créditos e valor da disciplina no momento da inscrição.                               |
| `BillingNotification` | Notificação enviada ao sistema de cobranças: aluno, semestre, disciplinas ativas com valores e total.                                                                     |
| `BillingItem`         | Disciplina cobrada numa notificação, embutida na `BillingNotification`.                                                                                                   |

### Métodos do domínio

| Método                                         | Regra                                                                                                                                                                       |
| ---------------------------------------------- | --------------------------------------------------------------------------------------------------------------------------------------------------------------------------- |
| `Semester.openEnrollment(start, end)`          | Só a partir de `PLANNING`; exige `end` depois de `start`; passa a `ENROLLMENT_OPEN`.                                                                                        |
| `Semester.isEnrollmentOpen(today)`             | `ENROLLMENT_OPEN` e `today` entre `enrollmentStart` e `enrollmentEnd`.                                                                                                       |
| `Semester.close(now)`                          | Só a partir de `ENROLLMENT_OPEN`; passa a `CLOSED` e registra `closedAt`.                                                                                                   |
| `SubjectOffering.isAcceptingEnrollments()`     | Situação `OPEN` (com vagas). Ofertas `FULL` não aceitam novas inscrições.                                                                                                   |
| `SubjectOffering.resolveEnrollmentPeriod()`    | No encerramento: `ACTIVE` se `enrolledCount >= MIN_STUDENTS`; senão, `CANCELLED`.                                                                                           |
| `Registration.enroll(offering, subject, type, now)` | Recusa disciplina repetida e tipo sem vaga (`countActive(type) >= type.getLimit()`, ou seja, 4 obrigatórias e 2 optativas).                                            |
| `Registration.cancel(offeringId, reason, now)` | Cancela a inscrição ativa naquela oferta, com o motivo: pedido do aluno ou oferta cancelada.                                                                               |
| `Registration.confirm(now)`                    | Exige ao menos uma inscrição ativa; registra `confirmedAt`.                                                                                                                 |
| `BillingNotification.from(registration, type, now)` | Monta a notificação com as inscrições ativas e soma o total.                                                                                                           |

> [!NOTE]
> A **ocupação das vagas** (`enrolledCount` e a passagem entre `OPEN` e `FULL`) não é feita pelos métodos da classe: ela é atualizada de forma atômica no banco por `SubjectOfferingRepositoryCustom` (veja a camada de serviço), para que dois alunos não ocupem a última vaga ao mesmo tempo.

## 2. Camada de serviço

```mermaid
classDiagram
    direction LR

    class UserService {
        +getCurrentUser(String email) UserResponse
        +changePassword(String email, ChangePasswordRequest request) void
        +normalizeEmail(String email)$ String
    }

    class AppUserDetailsService {
        +loadUserByUsername(String email) UserDetails
    }

    class CourseService {
        +list() List~CourseResponse~
        +get(String id) CourseResponse
        +create(CourseRequest request) CourseResponse
        +update(String id, CourseRequest request) CourseResponse
        +delete(String id) void
    }

    class SubjectService {
        +list() List~SubjectResponse~
        +get(String id) SubjectResponse
        +create(SubjectRequest request) SubjectResponse
        +update(String id, SubjectRequest request) SubjectResponse
        +delete(String id) void
    }

    class ProfessorService {
        +list() List~ProfessorResponse~
        +get(String id) ProfessorResponse
        +create(ProfessorRequest request) ProfessorResponse
        +update(String id, ProfessorRequest request) ProfessorResponse
        +delete(String id) void
    }

    class StudentService {
        +list() List~StudentResponse~
        +get(String id) StudentResponse
        +create(StudentRequest request) StudentResponse
        +update(String id, StudentRequest request) StudentResponse
        +delete(String id) void
    }

    class SemesterService {
        +list() List~SemesterResponse~
        +get(String id) SemesterResponse
        +create(SemesterRequest request) SemesterResponse
        +listOfferings(String semesterId) List~OfferingResponse~
        +addOffering(String semesterId, OfferingRequest request) OfferingResponse
        +updateOffering(String semesterId, String offeringId, OfferingRequest request) OfferingResponse
        +removeOffering(String semesterId, String offeringId) void
        +openEnrollment(String semesterId, EnrollmentPeriodRequest request) SemesterResponse
        +closeEnrollment(String semesterId) SemesterResponse
    }

    class RegistrationService {
        +listAvailableOfferings() List~OfferingResponse~
        +getMyRegistration(String studentEmail) RegistrationResponse
        +enroll(String studentEmail, EnrollmentRequest request) RegistrationResponse
        +cancel(String studentEmail, String offeringId) RegistrationResponse
        +confirm(String studentEmail) RegistrationResponse
    }

    class ClassRosterService {
        +listMyOfferings(String professorEmail) List~OfferingResponse~
        +listStudents(String offeringId, String requesterEmail) List~EnrolledStudentResponse~
    }

    class BillingService {
        +notifyRegistration(Registration registration, BillingNotificationType type) BillingNotification
        +listByStudent(String studentId) List~BillingNotificationResponse~
    }

    class BillingGateway {
        <<interface>>
        +send(BillingNotification notification) void
    }

    class LoggingBillingGateway {
        +send(BillingNotification notification) void
    }

    class SubjectOfferingRepositoryCustom {
        <<interface>>
        +reserveSeat(String offeringId) boolean
        +releaseSeat(String offeringId) void
    }

    class RegistrationRepository {
        <<interface>>
        +findByStudentIdAndSemesterId(String studentId, String semesterId) Optional~Registration~
        +findByEnrollmentsOfferingId(String offeringId) List~Registration~
        +findBySemesterId(String semesterId) List~Registration~
    }

    BillingGateway <|.. LoggingBillingGateway
    BillingService --> BillingGateway
    RegistrationService --> BillingService
    RegistrationService --> SubjectOfferingRepositoryCustom
    RegistrationService --> RegistrationRepository
    SemesterService --> BillingService
    SemesterService --> RegistrationRepository
    ClassRosterService --> RegistrationRepository
```

| Classe                            | Responsabilidade                                                                                                                                                                                                                                 |
| --------------------------------- | ------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------------ |
| `UserService`                     | Usuário logado (`/me`), troca de senha e normalização do e-mail (sem espaços, minúsculas), usada no login e nos cadastros.                                                                                                                                                                                                         |
| `AppUserDetailsService`           | Ponte com o Spring Security: carrega o usuário pelo e-mail para validar a senha no login; contas excluídas não entram.                                                                                                                           |
| `CourseService`, `SubjectService` | Cadastros da secretaria, com as regras de exclusão (curso com alunos, disciplina já ofertada).                                                                                                                                                   |
| `ProfessorService`, `StudentService` | Cadastro de professores e alunos com senha inicial; e-mail e número de matrícula únicos; aluno com matrículas é desativado em vez de apagado.                                                                                                 |
| `SemesterService`                 | Currículo do semestre (ofertas), abertura e encerramento do período. No encerramento: resolve cada oferta (ativa ou cancelada), cancela as inscrições das ofertas canceladas, confirma as matrículas pendentes e notifica a cobrança.          |
| `RegistrationService`             | Ações do aluno: ofertas disponíveis, matrícula do semestre, inscrever-se, cancelar e confirmar. Reserva e libera vagas pelo repositório e notifica a cobrança quando a matrícula já está confirmada.                                         |
| `ClassRosterService`              | Lista de alunos de cada oferta: o professor vê só as suas; a secretaria vê todas.                                                                                                                                                                |
| `BillingService`                  | Monta a `BillingNotification`, grava e envia pelo `BillingGateway`.                                                                                                                                                                              |
| `BillingGateway`                  | Contrato com o sistema de cobranças externo.                                                                                                                                                                                                     |
| `LoggingBillingGateway`           | Implementação do protótipo: como não há sistema de cobranças real, registra o envio no log.                                                                                                                                                      |
| `SubjectOfferingRepositoryCustom` | Operações atômicas sobre as vagas: `reserveSeat` incrementa `enrolledCount` só se a oferta estiver `OPEN` e com menos de 60 inscritos (e passa a `FULL` ao chegar a 60); `releaseSeat` decrementa e volta de `FULL` para `OPEN`.              |
| `RegistrationRepository`          | Consultas das matrículas: do aluno no semestre, de uma oferta (lista de alunos) e de um semestre inteiro (encerramento).                                                                                                                          |

Os demais repositórios (`UserRepository`, `StudentRepository`, `ProfessorRepository`, `CourseRepository`, `SubjectRepository`, `SemesterRepository`, `SubjectOfferingRepository`, `BillingNotificationRepository`) são interfaces Spring Data MongoDB com consultas derivadas do nome dos métodos (ex.: `findByEmail`, `existsByCode`). Os _controllers_ e os DTOs estão no [diagrama de pacotes](diagrama-de-pacotes.md).

## Regras representadas

- `User` é abstrata: todo usuário é **aluno**, **professor** ou **secretaria**, e o `role` corresponde à subclasse.
- Um aluno tem **uma** `Registration` por semestre, com **até 4** inscrições ativas `MANDATORY` e **até 2** `ELECTIVE`, sem repetir oferta.
- Uma oferta tem **no máximo 60** inscritos (`MAX_STUDENTS`) e só ocorre com **pelo menos 3** (`MIN_STUDENTS`).
- Uma disciplina aparece **no máximo uma vez** no currículo de cada semestre.
- As referências entre documentos são feitas por **id** (`studentId`, `subjectId`…), não por objetos aninhados; `Enrollment` e `BillingItem` são **embutidos** e não existem fora do documento pai.
- Os ciclos de vida de `SemesterStatus` e `OfferingStatus` estão no [README](../../../README.md#-regras-de-negócio-e-decisões-de-projeto).

## Glossário

| Enunciado                    | Código                |
| ---------------------------- | --------------------- |
| Usuário                      | `User`                |
| Aluno                        | `Student`             |
| Professor                    | `Professor`           |
| Secretaria                   | `Secretary`           |
| Curso                        | `Course`              |
| Disciplina                   | `Subject`             |
| Semestre / currículo         | `Semester` + ofertas  |
| Disciplina ofertada          | `SubjectOffering`     |
| Matrícula do semestre        | `Registration`        |
| Matrícula em disciplina      | `Enrollment`          |
| Obrigatória (1ª opção)       | `EnrollmentType.MANDATORY` |
| Optativa (alternativa)       | `EnrollmentType.ELECTIVE`  |
| Sistema de cobranças         | `BillingGateway`      |
| Notificação de cobrança      | `BillingNotification` |

---

## 🕓 Histórico de versões

| Versão | Data       | Entrega            | Alterações      |
| ------ | ---------- | ------------------ | --------------- |
| v1     | 02/12/2026 | Projeto Estrutural | Versão inicial. |
| v2     | 02/12/2026 | Autenticação       | `UserService.normalizeEmail`: o e-mail é comparado sem diferença de maiúsculas no login, no _seed_ e nos cadastros. |
