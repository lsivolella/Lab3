# 📖 Histórias de Usuário

Histórias do **Matrículas — Sistema de Matrículas Universitárias**, no formato _"Como [papel], quero [ação], para [benefício]"_, com critérios de aceitação. Os papéis são:

- **Usuário:** qualquer pessoa com conta no sistema (aluno, professor ou secretaria);
- **Secretaria:** funcionário da secretaria da universidade, que mantém os cadastros e conduz o semestre;
- **Aluno:** estudante vinculado a um curso, que se matricula nas disciplinas;
- **Professor:** docente responsável por disciplinas ofertadas no semestre;
- **Sistema de Cobranças:** sistema externo da universidade que cobra os alunos pelas disciplinas.

| ID                                                          | Papel                | História                                    | Prioridade |
| ----------------------------------------------------------- | -------------------- | ------------------------------------------- | ---------- |
| [US01](#us01--entrar-e-sair-do-sistema)                     | Usuário              | Entrar e sair do sistema                    | Alta       |
| [US02](#us02--trocar-a-senha)                               | Usuário              | Trocar a senha                              | Média      |
| [US03](#us03--manter-cursos)                                | Secretaria           | Manter cursos                               | Alta       |
| [US04](#us04--manter-disciplinas)                           | Secretaria           | Manter disciplinas                          | Alta       |
| [US05](#us05--manter-professores)                           | Secretaria           | Manter professores                          | Alta       |
| [US06](#us06--manter-alunos)                                | Secretaria           | Manter alunos                               | Alta       |
| [US07](#us07--gerar-o-currículo-do-semestre)                | Secretaria           | Gerar o currículo do semestre               | Alta       |
| [US08](#us08--abrir-o-período-de-matrículas)                | Secretaria           | Abrir o período de matrículas               | Alta       |
| [US09](#us09--encerrar-o-período-de-matrículas)             | Secretaria           | Encerrar o período de matrículas            | Alta       |
| [US10](#us10--acompanhar-as-ofertas-do-semestre)            | Secretaria           | Acompanhar as ofertas do semestre           | Média      |
| [US11](#us11--consultar-as-disciplinas-ofertadas)           | Aluno                | Consultar as disciplinas ofertadas          | Alta       |
| [US12](#us12--matricular-se-em-uma-disciplina)              | Aluno                | Matricular-se em uma disciplina             | Alta       |
| [US13](#us13--cancelar-uma-matrícula)                       | Aluno                | Cancelar uma matrícula                      | Alta       |
| [US14](#us14--consultar-minhas-matrículas)                  | Aluno                | Consultar minhas matrículas                 | Alta       |
| [US15](#us15--confirmar-a-matrícula-do-semestre)            | Aluno                | Confirmar a matrícula do semestre           | Alta       |
| [US16](#us16--consultar-os-alunos-das-minhas-disciplinas)   | Professor            | Consultar os alunos das minhas disciplinas  | Alta       |
| [US17](#us17--receber-as-matrículas-para-cobrança)          | Sistema de Cobranças | Receber as matrículas para cobrança         | Alta       |

---

## US01 — Entrar e sair do sistema

> **Como** usuário (aluno, professor ou secretaria), **quero** entrar com meu usuário e minha senha, **para** usar as funções do meu perfil.

**Critérios de aceitação**

- O usuário é o e-mail cadastrado; a senha é validada a cada login.
- Sem login, só a tela de entrada está acessível.
- Credenciais erradas mostram "Usuário ou senha incorretos." sem indicar qual dos dois está errado.
- Depois de entrar, vejo apenas o menu e as telas do meu perfil.
- A sessão continua ativa ao recarregar a página.
- Ao sair, a sessão é encerrada e as páginas internas voltam a exigir login.
- Não há autocadastro: as contas de alunos e professores são criadas pela secretaria, e a conta da secretaria é criada pelo sistema na instalação.

## US02 — Trocar a senha

> **Como** usuário, **quero** trocar minha senha, **para** substituir a senha inicial e manter minha conta segura.

**Critérios de aceitação**

- Preciso informar a senha atual.
- A nova senha tem entre 8 e 72 caracteres e precisa ser confirmada.
- Senha atual errada mostra um aviso e nada é alterado.

## US03 — Manter cursos

> **Como** secretaria, **quero** cadastrar, consultar, editar e excluir cursos, **para** organizar as disciplinas que cada curso oferece.

**Critérios de aceitação**

- Um curso tem **nome** e **número de créditos**.
- Posso associar e desassociar as **disciplinas** que compõem o curso.
- O nome do curso não pode se repetir.
- Um curso com alunos vinculados não pode ser excluído.

## US04 — Manter disciplinas

> **Como** secretaria, **quero** cadastrar, consultar, editar e excluir disciplinas, **para** poder ofertá-las nos semestres.

**Critérios de aceitação**

- Uma disciplina tem **código**, **nome**, **número de créditos** e **valor** (usado na cobrança do aluno).
- O código não pode se repetir.
- Uma disciplina que já foi ofertada em algum semestre não pode ser excluída.

## US05 — Manter professores

> **Como** secretaria, **quero** cadastrar, consultar, editar e excluir professores, **para** que eles possam lecionar e acessar o sistema.

**Critérios de aceitação**

- O cadastro pede nome, e-mail e uma **senha inicial**, que o professor pode trocar depois (US02).
- O e-mail não pode estar em uso por outro usuário.
- Um professor responsável por oferta em um semestre em andamento (em planejamento ou com matrículas abertas) não pode ser excluído; quem lecionou apenas em semestres encerrados tem a conta desativada, para manter o histórico.

## US06 — Manter alunos

> **Como** secretaria, **quero** cadastrar, consultar, editar e excluir alunos, **para** que eles possam se matricular.

**Critérios de aceitação**

- O cadastro pede nome, e-mail, **número de matrícula**, **curso** e uma **senha inicial**, que o aluno pode trocar depois (US02).
- O e-mail e o número de matrícula não podem estar em uso.
- Um aluno com matrículas em disciplinas não é apagado: a conta é desativada (exclusão lógica) e ele não consegue mais entrar.
- Um aluno matriculado em um semestre em andamento não pode ser excluído, pois suas inscrições ocupam vagas.

## US07 — Gerar o currículo do semestre

> **Como** secretaria, **quero** montar o currículo de um semestre com as disciplinas ofertadas e seus professores, **para** que os alunos saibam em que podem se matricular.

**Critérios de aceitação**

- Crio um semestre informando o ano e o período (1 ou 2), sem repetir semestres.
- Para cada disciplina ofertada, escolho o professor responsável.
- Uma disciplina aparece no máximo uma vez no currículo de um semestre.
- O currículo pode ser alterado até a abertura do período de matrículas.

## US08 — Abrir o período de matrículas

> **Como** secretaria, **quero** definir e abrir o período de matrículas de um semestre, **para** que os alunos possam se matricular.

**Critérios de aceitação**

- Informo a data de início e a de fim (a de fim depois da de início).
- O currículo precisa ter ao menos uma disciplina ofertada.
- Só um semestre pode estar com o período de matrículas aberto por vez.
- Os alunos só conseguem se matricular ou cancelar matrículas entre a data de início e a de fim, e enquanto o período não for encerrado.

## US09 — Encerrar o período de matrículas

> **Como** secretaria, **quero** encerrar o período de matrículas, **para** definir quais disciplinas vão ocorrer no semestre.

**Critérios de aceitação**

- O encerramento pede confirmação e não pode ser desfeito.
- Cada disciplina ofertada com **pelo menos 3 alunos** fica **ativa**; com menos de 3, é **cancelada**.
- As matrículas em disciplinas canceladas são canceladas, e os alunos afetados passam a ver o motivo ("Disciplina cancelada por falta de alunos").
- As matrículas que os alunos não confirmaram são confirmadas automaticamente.
- O sistema de cobranças recebe a situação final de cada aluno afetado (US17).
- Depois do encerramento, ninguém mais se matricula nem cancela matrículas naquele semestre.

## US10 — Acompanhar as ofertas do semestre

> **Como** secretaria, **quero** ver a situação de cada disciplina ofertada, **para** acompanhar o andamento das matrículas.

**Critérios de aceitação**

- Para cada oferta vejo disciplina, professor, número de inscritos, vagas restantes (de 60) e situação: _Aberta_, _Lotada_, _Ativa_ ou _Cancelada_.
- Posso ver a lista de alunos matriculados em cada oferta.

## US11 — Consultar as disciplinas ofertadas

> **Como** aluno, **quero** ver as disciplinas ofertadas no semestre, **para** escolher em quais vou me matricular.

**Critérios de aceitação**

- Vejo o período de matrículas (datas) e se ele está aberto.
- Cada oferta mostra código, nome, créditos, valor, professor e vagas restantes.
- Ofertas lotadas aparecem como _Lotada_ e não aceitam matrícula.
- Posso buscar por código ou nome da disciplina.

## US12 — Matricular-se em uma disciplina

> **Como** aluno, **quero** me matricular em uma disciplina ofertada, escolhendo se ela é de 1ª opção (obrigatória) ou alternativa (optativa), **para** cursá-la no semestre.

**Critérios de aceitação**

- Só é possível durante o período de matrículas aberto (US08).
- Posso ter até **4 matrículas obrigatórias** e **2 optativas** no semestre.
- Não posso me matricular duas vezes na mesma disciplina.
- A oferta aceita no máximo **60 alunos**; ao chegar a 60, ela fica _Lotada_ e as matrículas nela são encerradas.
- Se eu já tiver confirmado a matrícula do semestre (US15), o sistema de cobranças recebe a nova situação (US17).

## US13 — Cancelar uma matrícula

> **Como** aluno, **quero** cancelar uma matrícula feita anteriormente, **para** desistir da disciplina.

**Critérios de aceitação**

- Só é possível durante o período de matrículas aberto.
- O cancelamento pede confirmação.
- A vaga é liberada; se a oferta estava _Lotada_, volta a aceitar matrículas.
- Se eu já tiver confirmado a matrícula do semestre (US15), o sistema de cobranças recebe a nova situação (US17).

## US14 — Consultar minhas matrículas

> **Como** aluno, **quero** ver minhas matrículas do semestre, **para** saber em que disciplinas estou inscrito.

**Critérios de aceitação**

- Vejo cada matrícula com disciplina, professor, tipo (obrigatória ou optativa) e situação.
- Vejo quantas vagas de obrigatória (de 4) e de optativa (de 2) ainda posso usar.
- Vejo o total de créditos e o valor total do semestre.
- Vejo se a matrícula do semestre está confirmada e quando a cobrança foi notificada.
- Depois do encerramento do período, vejo quais disciplinas ficaram ativas e quais foram canceladas.

## US15 — Confirmar a matrícula do semestre

> **Como** aluno, **quero** confirmar minhas matrículas do semestre, **para** que eu seja cobrado pelas disciplinas.

**Critérios de aceitação**

- Só é possível durante o período de matrículas aberto e com ao menos uma matrícula ativa.
- Antes de confirmar, vejo o resumo: disciplinas, créditos e valor total.
- Ao confirmar, o sistema de cobranças é notificado (US17).
- Depois de confirmar, ainda posso me matricular ou cancelar enquanto o período estiver aberto; cada alteração envia a nova situação à cobrança.

## US16 — Consultar os alunos das minhas disciplinas

> **Como** professor, **quero** ver os alunos matriculados em cada disciplina que leciono, **para** me preparar para as aulas.

**Critérios de aceitação**

- Vejo apenas as ofertas em que sou o professor responsável, agrupadas por semestre.
- Para cada oferta vejo o número de inscritos, a situação e a lista de alunos (nome, número de matrícula e e-mail), em ordem alfabética.
- Não vejo matrículas canceladas.

## US17 — Receber as matrículas para cobrança

> **Como** sistema de cobranças, **quero** ser notificado das matrículas de cada aluno no semestre, **para** cobrá-lo pelas disciplinas.

**Critérios de aceitação**

- A notificação traz o aluno, o semestre, as disciplinas com seus valores e o valor total.
- É enviada quando o aluno confirma a matrícula (US15), a cada alteração depois da confirmação (US12, US13) e no encerramento do período, para os alunos afetados (US09).
- Cada notificação substitui a anterior do mesmo aluno no mesmo semestre.
- Todas as notificações ficam registradas, com data e hora, para consulta.

---

## 🕓 Histórico de versões

| Versão | Data       | Entrega           | Alterações      |
| ------ | ---------- | ----------------- | --------------- |
| v1     | 02/12/2026 | Modelo de Análise | Versão inicial. |
| v2     | 02/12/2026 | Protótipo         | US05 e US06: regras de exclusão de professores e alunos com semestre em andamento. |
