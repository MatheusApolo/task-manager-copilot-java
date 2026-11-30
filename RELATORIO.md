# Relatório da atividade

## Integrantes
- Matheus de Castro Campos
- Rodrigo César de Fayad Generoso

## Prompts utilizados

Todos os prompts foram executados no GitHub Copilot Chat do VS Code.

### 1. Contexto do projeto (passos 3 e 4)
```text
Leia AGENTS.md e .github/copilot-instructions.md. Não altere arquivos.
Explique a arquitetura do projeto, as regras de domínio, quando cada Skill
deve ser usada e o fluxo completo de POST /api/tasks, do JSON recebido
até a gravação no H2, citando as classes envolvidas.
```
Juntamos os prompts dos passos 3 e 4 do roteiro em um só para economizar tempo. O Copilot descreveu a arquitetura Controller -> Service -> Repository -> H2, as regras de domínio, o papel de cada Skill e o fluxo do POST em 13 etapas, sem alterar arquivos.

### 2. Plano da prioridade (passo 7)
```text
Leia AGENTS.md e use backend-java, frontend e testing quando aplicável.
Novo requisito: toda tarefa deve possuir prioridade LOW, MEDIUM ou HIGH.
O campo é obrigatório na API e o formulário do frontend deve vir com MEDIUM selecionado.
Não implemente ainda. Analise impactos em entidade, DTOs, serviço, API,
frontend, validação e testes. Apresente um plano incremental e os arquivos afetados.
```
Acrescentamos ao prompt do roteiro duas decisões que já tínhamos tomado: a prioridade é obrigatória na API e o formulário vem com MEDIUM selecionado.

### 3. Implementação da prioridade (passos 7 e 8)
```text
Implemente o plano com estes ajustes:
- Aceito: enum TaskPriority, entidade, DTOs, serviço, frontend e o tratamento de
  HttpMessageNotReadableException no GlobalExceptionHandler retornando ApiError 400.
- Rejeito: testes de validação dentro de TaskServiceTest (o Service com Mockito não
  executa Bean Validation), um teste por valor de prioridade e alteração do README.
- Em TaskServiceTest (Skill testing, Arrange/Act/Assert): adapte os testes existentes
  sem enfraquecer asserções, verifique a prioridade na criação e a troca de prioridade no update.
- Crie TaskControllerTest com @WebMvcTest cobrindo: priority ausente -> 400 e
  priority inválida ("URGENT") -> 400 com JSON de erro.
Não adicione dependências. Ao final execute mvn test e resuma as alterações.
```

### 4. Depuração controlada (passo 9)
```text
A listagem deixou de funcionar. Não altere nada ainda.
Investigue frontend e backend, identifique causa raiz, apresente evidência
e proponha a menor correção. Aguarde minha autorização para editar.
```

### 5. Autorização da correção e ajustes do review
```text
Autorizo a correção: restaure '/api/tasks' em app.js.
Depois, usando a Skill testing, corrija dois achados:
1. MEDIUM: em shouldCreateTaskWhenInputIsValid use ArgumentCaptor<Task> para verificar
   que a Task passada a repository.save tem título, status e prioridade do request.
   Hoje o teste passaria mesmo se o Service ignorasse a prioridade.
2. LOW: em TaskControllerTest troque @MockBean (descontinuado no Spring Boot 3.4) por
   @MockitoBean (org.springframework.test.context.bean.override.mockito.MockitoBean).
Não enfraqueça asserções. Execute mvn test.
```

### 6. Plano do desafio (busca e filtro)
```text
Leia AGENTS.md e use backend-java, frontend e testing.
Desafio: implementar busca por título e filtro por status em GET /api/tasks.
Critérios de aceite:
- GET /api/tasks?title=copilot&status=PENDING funciona;
- os filtros podem ser usados separadamente ou juntos, e sem filtro lista tudo;
- a busca por título ignora maiúsculas/minúsculas e encontra trechos do título;
- status inválido em ?status= deve retornar 400 com ApiError, não erro genérico;
- os filtros aparecem no frontend;
- testes cobrem as combinações principais;
- nenhum Controller acessa Repository diretamente.
Não implemente ainda. Apresente análise de impacto, plano incremental e arquivos afetados.
```

### 7. Implementação do desafio
```text
Implemente o plano incrementalmente com estes ajustes:
- Aceito: consultas derivadas no TaskRepository, Service escolhendo a consulta,
  Controller apenas repassando title e status opcionais, título em branco tratado
  como não informado, MethodArgumentTypeMismatchException -> 400 com ApiError
  identificando o campo status, e filtros no frontend mantidos ao atualizar.
- Rejeito: alteração do README.
- Testes (Skill testing, Arrange/Act/Assert, sem enfraquecer asserções):
  TaskServiceTest com 4 cenários (sem filtro, só título, só status, ambos) e
  título em branco; TaskControllerTest com repasse dos filtros e status inválido -> 400;
  TaskRepositoryTest com @DataJpaTest cobrindo busca parcial case-insensitive
  e combinação título + status.
Não adicione dependências. Execute mvn clean test e resuma as alterações.
```

### 8. Code review do desafio (passo 10)
```text
Use a Skill code-review. Analise somente o git diff --cached atual e não edite arquivos.
Classifique achados em CRITICAL, HIGH, MEDIUM, LOW ou SUGGESTION.
Para cada achado, mostre arquivo, evidência, impacto e correção recomendada.
Verifique aderência ao AGENTS.md, aos critérios de aceite do desafio e testes faltantes.
```

### 9. Decisão sobre o review
```text
Decisão do review: rejeito o achado MEDIUM — status vazio deve continuar sendo
tratado como filtro ausente, igual ao título em branco e à opção "Todos" do frontend.
Aceito as duas SUGGESTIONs (Skill testing, Arrange/Act/Assert):
1. TaskRepositoryTest: caso @DataJpaTest para findByStatus isolado.
2. TaskServiceTest: em um cenário de filtro, retornar uma Task simulada e
   verificar os campos da TaskResponse.
Execute mvn clean test.
```

## Plano proposto pelo Copilot

### Prioridade
O Copilot propôs um plano incremental, cobrindo:
1. Criar o enum `TaskPriority` (LOW, MEDIUM, HIGH).
2. Atualizar `Task` (campo `priority` com `@Enumerated(EnumType.STRING)` e `nullable = false`, construtor, `update` e getter), `TaskRequest` (`@NotNull`) e `TaskResponse`.
3. Compilar para encontrar as assinaturas que precisavam da prioridade.
4. Atualizar `TaskService` e os testes de unidade, e executar `mvn test`.
5. Ampliar o `GlobalExceptionHandler` com `HttpMessageNotReadableException`, para que enum inválido ou JSON malformado retornem 400 em JSON, sem stack trace.
6. Atualizar `index.html` (select com MEDIUM selecionado) e `app.js` (payload, edição e listagem).
7. Validar visualmente, rodar `mvn test` de novo e revisar o `git diff`.

Ele também apontou que `TaskController` e `TaskRepository` não precisariam mudar e que nenhuma migração seria necessária, porque o H2 é em memória com `create-drop`.

### Desafio: busca por título e filtro por status
Pela análise de impacto do Copilot, o `GET /api/tasks` não recebia parâmetros e o frontend não tinha filtros. O plano incremental foi:
1. Criar no `TaskRepository` consultas derivadas para título parcial sem diferenciar maiúsculas, para status e para os dois combinados.
2. Fazer o `TaskController` receber `title` e `status` opcionais e só repassá-los ao `TaskService`, que escolhe a consulta. Título vazio ou só com espaços conta como filtro não informado.
3. Tratar a `MethodArgumentTypeMismatchException`, que o Spring lança quando o status da URL não existe no enum, com 400 e `ApiError` apontando o campo `status`.
4. Adicionar no frontend o campo de busca e o seletor de status, enviando só os parâmetros preenchidos e mantendo os filtros ao atualizar a lista.
5. Cobrir os cenários em `TaskServiceTest` e `TaskControllerTest` e criar um `TaskRepositoryTest` para validar a consulta no H2 de verdade.
6. Atualizar o README, rodar `mvn test` e revisar o `git diff`.

## Alterações aceitas e rejeitadas

### Prioridade
**Aceitas**
- Enum `TaskPriority` e as alterações em `Task`, `TaskRequest`, `TaskResponse` e `TaskService`.
- Não alterar `TaskController` nem `TaskRepository`, o que preserva a arquitetura do `AGENTS.md`.
- O tratamento de `HttpMessageNotReadableException` no `GlobalExceptionHandler`. Antes, um enum inválido ou um JSON quebrado não voltava no formato `ApiError`, o que feria o item 4 da Definition of Done.
- MEDIUM como padrão apenas no frontend, pelo `selected` no HTML. Assim o `form.reset()` volta para MEDIUM sozinho, e o backend continua exigindo o campo.

**Rejeitadas**
- Testes de prioridade ausente ou inválida dentro do `TaskServiceTest`. Com Mockito, o Service é chamado direto e a Bean Validation não roda, então esses testes não provariam nada. Pedimos um `TaskControllerTest` com `@WebMvcTest` no lugar.
- Um teste para cada valor de prioridade (LOW, MEDIUM, HIGH). Era redundante: um teste de criação e um de troca de prioridade no update já cobrem o comportamento.
- A atualização do README, que não fazia parte do requisito.

**Corrigidas depois da revisão do diff**
- O teste de criação foi reforçado com `ArgumentCaptor<Task>` (detalhes em "Resultado do code review").
- `@MockBean` foi trocado por `@MockitoBean`.

### Desafio
**Aceitas**
- As três consultas derivadas (`findByTitleContainingIgnoreCase`, `findByStatus`, `findByTitleContainingIgnoreCaseAndStatus`), com a escolha feita no `TaskService`. O Controller só repassa os parâmetros, cumprindo a regra "nenhum Controller acessa Repository diretamente".
- Título em branco tratado como filtro ausente. Sem isso, `?title=` (vazio) retornaria uma lista vazia.
- O tratamento de `MethodArgumentTypeMismatchException` com `ApiError` 400.
- O `TaskRepositoryTest` com `@DataJpaTest`. Só ele prova que a busca ignora maiúsculas no banco, porque os testes com Mockito apenas verificam qual método foi chamado.

**Rejeitadas**
- A atualização do README, pelo mesmo motivo da etapa da prioridade.
- **O achado MEDIUM do code review** (tratar `?status=` vazio como inválido e retornar 400). Decidimos manter o status vazio como "sem filtro", porque é a mesma regra do título em branco e é o que significa a opção "Todos" no seletor do frontend. Retornar 400 nesse caso deixaria as regras dos dois filtros diferentes.

**Aceitas depois do review**
- As duas SUGGESTIONs: um novo teste de `findByStatus` sozinho no H2 e o cenário de filtro por título do Service ampliado para devolver uma `Task` simulada e conferir os campos da resposta. O total passou de 15 para 16 testes, porque a segunda sugestão reforçou um teste que já existia.

## Evidências de testes

| Momento | Comando | Resultado |
|---|---|---|
| Projeto original | `mvn test` | 4 testes, 0 falhas, 0 erros, BUILD SUCCESS |
| Após implementar a prioridade | `mvn test` | 6 testes, 0 falhas, 0 erros, BUILD SUCCESS |
| Após os ajustes do review (ArgumentCaptor e @MockitoBean) | `mvn clean test` | 6 testes, 0 falhas, 0 erros, BUILD SUCCESS |

| Após implementar o desafio | `mvn clean test` | 15 testes, 0 falhas, 0 erros, BUILD SUCCESS |
| Após aplicar as SUGGESTIONs do review | `mvn clean test` | 16 testes, 0 falhas, 0 erros, BUILD SUCCESS |

Na terceira execução o Copilot percebeu que o Maven tinha reaproveitado classes já compiladas e rodou `mvn clean test` por conta própria, para garantir que os arquivos alterados fossem recompilados.

Testes criados ou alterados para a prioridade:
- `TaskServiceTest.shouldCreateTaskWhenInputIsValid`: verifica a prioridade na resposta e, com `ArgumentCaptor`, a `Task` enviada ao `repository.save`.
- `TaskServiceTest.shouldUpdateExistingTask`: troca a prioridade de LOW para HIGH e confere a resposta.
- `TaskControllerTest.shouldReturn400WhenPriorityIsMissing`: sem `priority`, retorna 400 com `errors.priority`.
- `TaskControllerTest.shouldReturn400WhenPriorityIsInvalid`: com `"priority": "URGENT"`, retorna 400 com `ApiError`.

## Erro investigado e causa raiz

**Erro provocado:** na primeira linha de `app.js`, trocamos `const api='/api/tasks'` por `const api='/api/task'` e recarregamos a página. A listagem parou de funcionar.

**Diagnóstico do Copilot:** sem alterar nenhum arquivo, ele mostrou que o `TaskController` está mapeado em `@RequestMapping("/api/tasks")`, então a rota `/api/task` não existe no backend. Também confirmou que `TaskController`, `TaskService` e `TaskRepository` não tinham problema, e que o diff mostrava apenas a troca de `/api/tasks` por `/api/task`.

**Causa raiz:** o endpoint configurado no frontend estava errado. Como listar, criar, editar e excluir usam a mesma constante `api`, todas as operações quebraram de uma vez.

**Correção:** a menor possível, restaurar `'/api/tasks'` em `app.js`. O Copilot esperou a nossa autorização antes de editar, como o prompt pedia. O erro proposital não entrou em nenhum commit.

## Resultado do code review

### Review do diff da prioridade
Revisamos o `git diff --cached` da prioridade antes do commit:

| Severidade | Arquivo | Evidência | Impacto | Correção |
|---|---|---|---|---|
| MEDIUM | `TaskServiceTest.java` | `shouldCreateTaskWhenInputIsValid` fazia o mock devolver uma `Task` já com prioridade HIGH e só conferia a resposta | O teste passaria mesmo se o `TaskService` ignorasse `request.priority()` | Usar `ArgumentCaptor<Task>` para conferir título, status e prioridade da `Task` enviada ao `save` (corrigido) |
| LOW | `TaskControllerTest.java` | Uso de `@MockBean` | Anotação descontinuada no Spring Boot 3.4, que gera aviso | Trocar por `@MockitoBean` (corrigido) |

Arquitetura conferida: o Controller continua sem acessar o Repository, a entrada e a saída usam DTOs, a injeção é por construtor e nenhuma dependência foi adicionada.

Também vimos que, na resposta de contexto, o Copilot disse que a entidade recebe o ID "ao confirmar a transação". Com `GenerationType.IDENTITY`, o `INSERT` acontece já no `save` e o ID volta nesse momento. A diferença não afetou a implementação, mas mostra que é preciso conferir até as explicações do agente.

### Review do desafio (Skill code-review no Copilot)
Pedimos o review sobre o `git diff --cached`, sem edição. O Copilot não encontrou nenhum achado CRITICAL, HIGH ou LOW, e confirmou que a arquitetura Controller → Service → Repository foi mantida e que os critérios de aceite foram atendidos.

| Severidade | Arquivo | Evidência | Impacto | Decisão |
|---|---|---|---|---|
| MEDIUM | `TaskController.java` | `?status=` vazio é convertido em `null` pelo Spring e não lança `MethodArgumentTypeMismatchException` | A API ignora o filtro e lista tudo, em vez de retornar 400 | **Rejeitado**: é o comportamento que queremos, igual ao título em branco e à opção "Todos" |
| SUGGESTION | `TaskRepositoryTest.java` | `findByStatus` sozinho só era testado com Mockito | A consulta derivada não rodava no H2 | **Aceito**: teste `@DataJpaTest` adicionado |
| SUGGESTION | `TaskServiceTest.java` | Os testes de filtro usavam `List.of()` | Não garantiam a conversão para `TaskResponse` | **Aceito**: cenário com `Task` simulada e campos conferidos |

Antes do review do Copilot, nós também tínhamos lido o diff e chegado às mesmas duas SUGGESTIONs. O achado MEDIUM foi o único que só o Copilot levantou.

## Aprendizados

- **Pedir o plano antes do código foi o que mais ajudou.** Nas duas funcionalidades, o plano do Copilot já mostrou impactos que podiam passar despercebidos, como o `HttpMessageNotReadableException` para enum inválido no JSON e o `MethodArgumentTypeMismatchException` para enum inválido na URL. Assim conseguimos aceitar e rejeitar partes antes de qualquer arquivo ser alterado.
- **O `AGENTS.md` e as Skills mantiveram o Copilot dentro das regras.** Em nenhum momento ele colocou lógica no Controller nem acessou o Repository por fora do Service, e ele seguiu o padrão Arrange/Act/Assert e o nome dos testes pelo comportamento, como a Skill `testing` pede.
- **Teste que passa nem sempre prova alguma coisa.** O primeiro teste de criação com prioridade passaria mesmo com o Service ignorando o campo, porque o mock já devolvia a resposta pronta. Aprendemos a usar `ArgumentCaptor` e a separar o que um teste com Mockito prova (qual método foi chamado) do que só um `@DataJpaTest` ou um `@WebMvcTest` prova (consulta real, validação e códigos HTTP).
- **O agente também erra e precisa ser conferido.** Ele descreveu errado o momento em que o ID é gerado com `IDENTITY`, usou uma anotação descontinuada (`@MockBean`) e, no review, sugeriu uma mudança (400 para status vazio) que deixaria o comportamento inconsistente. A responsabilidade pela decisão continua sendo nossa.
- **Na depuração, pedir diagnóstico sem edição evitou mudanças desnecessárias.** O Copilot apontou a causa raiz com evidência e propôs a menor correção possível, de um caractere, e só aplicou depois da nossa autorização.
