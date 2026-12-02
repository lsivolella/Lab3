# 📦 Diagrama de Pacotes (Visão Lógica)

Organização lógica do **Matrículas** em pacotes e as dependências entre eles. As setas indicam "depende de" (usa classes de).

## Visão geral

```mermaid
flowchart LR
    subgraph FE["Frontend · React + Vite (SPA)"]
        direction TB
        fe_ui["Apresentação<br/>pages · components"]
        fe_state["Estado e navegação<br/>context · hooks · routes"]
        fe_api["Acesso à API<br/>api"]
        fe_base["Base<br/>types · utils"]
        fe_ui --> fe_state
        fe_ui --> fe_api
        fe_state --> fe_api
        fe_ui --> fe_base
        fe_api --> fe_base
    end

    subgraph BE["Backend · Spring Boot (MVC em camadas)"]
        direction TB
        be_controller["controller"]
        be_service["service"]
        be_billing["billing"]
        be_repository["repository"]
        be_model["model"]
        be_controller --> be_service
        be_service --> be_billing
        be_service --> be_repository
        be_repository --> be_model
    end

    subgraph EXT["Serviços externos"]
        db[("MongoDB Atlas<br/>banco matriculas")]
        billing_ext["Sistema de Cobranças<br/>(simulado)"]
    end

    fe_api -- "HTTP/JSON · /api" --> be_controller
    be_repository -- "Spring Data MongoDB" --> db
    be_billing -. "notificação" .-> billing_ext
```

## Backend (`com.lucas.matriculas`)

```mermaid
flowchart TB
    application["(raiz)<br/><i>MatriculasApplication</i>"]
    config["config<br/><i>SecurityConfig, CsrfCookieFilter, MongoConfig,<br/>SeedProperties, SecretarySeeder, DemoDataSeeder</i>"]
    controller["controller<br/><i>Auth, User, Course, Subject, Professor,<br/>Student, Semester, Registration,<br/>ClassRoster, ApiExceptionHandler</i>"]
    service["service<br/><i>User, AppUserDetails, Course, Subject,<br/>Professor, Student, Semester,<br/>Registration, ClassRoster, Billing</i>"]
    billing["billing<br/><i>BillingGateway, LoggingBillingGateway</i>"]
    repository["repository<br/><i>Spring Data MongoDB +<br/>SubjectOfferingRepositoryCustom</i>"]
    model["model<br/><i>documentos e objetos embutidos</i>"]
    dto["dto<br/><i>auth · user · course · subject · professor ·<br/>student · semester · registration · billing</i>"]
    enums["enums<br/><i>Role, SemesterStatus, OfferingStatus,<br/>EnrollmentType, EnrollmentStatus,<br/>CancellationReason, BillingNotificationType</i>"]

    application -. "component scan" .-> config
    application -. "component scan" .-> controller
    controller --> service
    controller --> dto
    service --> repository
    service --> billing
    service --> model
    service --> dto
    service --> enums
    billing --> model
    config --> service
    config --> repository
    config --> model
    config --> enums
    repository --> model
    repository --> enums
    dto --> model
    dto --> enums
    model --> enums
```

| Pacote       | Camada (MVC)                  | Responsabilidade                                                                                                                                     |
| ------------ | ----------------------------- | ---------------------------------------------------------------------------------------------------------------------------------------------------- |
| (raiz)       | —                             | `MatriculasApplication`: classe principal; o pacote dela é a base do _component scan_ e dos repositórios.                                           |
| `controller` | **Controller**                | Endpoints REST: recebe e valida os DTOs, chama os services e devolve DTOs. Inclui o tratamento de erros em JSON (_problem details_, RFC 9457).        |
| `service`    | **Model** (regras de negócio) | Regras do domínio: cadastros, currículo, período de matrículas, inscrições, confirmação, lista de alunos e montagem das notificações de cobrança.    |
| `billing`    | Integração                    | Contrato com o sistema de cobranças externo (`BillingGateway`) e a implementação simulada do protótipo.                                              |
| `repository` | **Model** (persistência)      | Interfaces Spring Data MongoDB e as operações atômicas de reserva e liberação de vagas.                                                              |
| `model`      | **Model** (domínio)           | Documentos do MongoDB (`@Document`) e objetos embutidos, com os métodos das regras de cada classe.                                                   |
| `dto`        | Contrato da API               | Objetos de entrada (com Bean Validation) e de saída; os documentos nunca são expostos diretamente.                                                   |
| `enums`      | Domínio                       | Papéis, situações do semestre, da oferta e da inscrição, tipos de inscrição, motivos de cancelamento e tipos de notificação.                          |
| `config`     | Infraestrutura                | Segurança (sessão, CSRF, permissões por papel), gerenciador de transações do MongoDB, _seed_ da secretaria e dados de demonstração.                 |

> A **View** do MVC é o frontend React, que consome a API em JSON.

## Frontend (`frontend/src`)

```mermaid
flowchart TB
    pages["pages<br/><i>Login, Home, Profile, Courses, Subjects,<br/>Professors, Students, Semesters, Offerings,<br/>MyRegistration, MyClasses</i>"]
    components["components<br/><i>AppLayout, AuthLayout, ChangePasswordForm,<br/>OfferingCard, RegistrationSummary,<br/>StudentList, forms/, ui/</i>"]
    routes["routes<br/><i>RequireAuth, RequireRole</i>"]
    hooks["hooks<br/><i>useAuth</i>"]
    context["context<br/><i>AuthProvider</i>"]
    api["api<br/><i>client, auth, courses, subjects,<br/>professors, students, semesters,<br/>registrations, classes, messages</i>"]
    types["types<br/><i>espelham os DTOs</i>"]
    utils["utils<br/><i>datas, moeda, rótulos de situação</i>"]

    pages --> components
    pages --> api
    pages --> hooks
    pages --> types
    pages --> utils
    components --> api
    components --> hooks
    components --> types
    components --> utils
    routes --> hooks
    routes --> types
    hooks --> context
    context --> api
    context --> types
    api --> types
    utils --> types
```

| Pacote              | Responsabilidade                                                                    |
| ------------------- | ----------------------------------------------------------------------------------- |
| `pages`             | Uma tela por rota, agrupadas por perfil (secretaria, aluno, professor).             |
| `components`        | Layout com menu por perfil, cards, listas, formulários e componentes de UI (`ui/`). |
| `routes`            | Proteção das rotas: exige login e o papel certo para cada tela.                     |
| `context` · `hooks` | Sessão do usuário compartilhada pelo app.                                           |
| `api`               | Cliente HTTP (sessão e CSRF), chamadas por recurso e tradução das mensagens da API. |
| `types`             | Tipos TypeScript equivalentes aos DTOs do backend.                                  |
| `utils`             | Formatação de datas e moeda e rótulos em português das situações.                   |

---

## 🕓 Histórico de versões

| Versão | Data       | Entrega            | Alterações      |
| ------ | ---------- | ------------------ | --------------- |
| v1     | 02/12/2026 | Projeto Estrutural | Versão inicial. |
| v2     | 02/12/2026 | Autenticação       | Frontend: página inicial por perfil (`Home`), `AuthLayout` e `ChangePasswordForm`; `routes` passa a usar `types` (papel exigido por `RequireRole`). |
