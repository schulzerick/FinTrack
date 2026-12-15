# FinTrack — Aplicativo multiplataforma de finanças pessoais

**Memória do projeto final**

| | |
|---|---|
| Autor | [Nome completo] |
| Instituição / curso | [Instituição] · [Curso] |
| Disciplina | [Disciplina] |
| Data | Dezembro de 2026 |
| Repositório | [URL ou caminho do repositório] |

> Rascunho para revisão. Os trechos entre colchetes devem ser preenchidos pelo autor, e as figuras (capturas de tela) devem ser inseridas nos locais marcados.

---

## Resumo

O FinTrack é um aplicativo de finanças pessoais que funciona em **Android** e em **computador (Windows)** a partir de **um único código-fonte**, desenvolvido com Kotlin Multiplatform e Compose Multiplatform. Permite registrar receitas e despesas, consultar um resumo mensal, acompanhar o gasto por categoria, definir orçamentos mensais com alertas e criar metas de poupança com aportes. Os dados ficam guardados localmente em SQLite, e a interface tem tema claro e escuro.

O projeto adota uma arquitetura em camadas (domínio, dados, apresentação e interface), valores monetários em centavos inteiros e uma suíte de 79 testes automatizados sobre a lógica de negócio. O resultado cobre o escopo planejado, com algumas funções deliberadamente deixadas fora (edição de transações, criação de categorias pela interface e injeção de dependências com Koin), descritas na seção de limitações.

**Palavras-chave:** Kotlin Multiplatform, Compose Multiplatform, SQLDelight, arquitetura em camadas, finanças pessoais.

---

## 1. Introdução

### 1.1 Motivação

Controlar o dinheiro do dia a dia exige registrar gastos, saber quanto resta de cada orçamento e acompanhar objetivos de poupança. Muitos aplicativos fazem isso, mas costumam ser pesados, depender de conta e de nuvem, ou existir só em uma plataforma. Este projeto propõe uma alternativa simples e local, e serve como exercício completo de desenvolvimento de software: do modelo de domínio até a interface.

Há também uma motivação técnica. Kotlin Multiplatform permite compartilhar lógica e interface entre plataformas, e este trabalho é uma oportunidade de avaliar até onde esse compartilhamento chega num caso real.

### 1.2 Objetivos

**Objetivo geral.** Construir um aplicativo de finanças pessoais funcional para Android e Desktop, com o máximo de código compartilhado.

**Objetivos específicos**

1. Registrar, listar e excluir transações (receitas e despesas) com categoria e nota.
2. Mostrar um resumo mensal (receitas, despesas e saldo) com navegação entre meses.
3. Mostrar a distribuição do gasto por categoria.
4. Permitir orçamentos mensais por categoria, com estado (bom, perto do limite, esgotado, excedido).
5. Permitir metas de poupança com aportes e acompanhamento do progresso.
6. Persistir os dados localmente.
7. Oferecer tema claro e escuro e uma interface coerente.
8. Garantir a qualidade da lógica de negócio com testes automatizados.

### 1.3 Escopo

| Incluído | Fora do escopo (decidido durante o projeto) |
|---|---|
| Android e Desktop (Windows) | iOS e Web |
| Transações: criar, listar, excluir | Editar transações |
| 7 categorias padrão | Criar, editar ou excluir categorias pela interface |
| Orçamentos do mês corrente, um por categoria | Orçamentos de meses arbitrários |
| Metas de poupança com aportes | Sincronização na nuvem, contas de usuário |
| Dados locais em SQLite | Injeção de dependências com framework (Koin) |

---

## 2. Tecnologias

| Tecnologia | Versão | Papel no projeto |
|---|---|---|
| Kotlin | 2.4.20 | Linguagem de todo o código |
| Kotlin Multiplatform | — | Compartilha código entre Android e Desktop (JVM) |
| Compose Multiplatform | 1.12.1 | Interface declarativa compartilhada |
| Material 3 | 1.12.0-alpha03 | Componentes e sistema de temas |
| SQLDelight | 2.4.1 | Banco SQLite com código Kotlin gerado a partir de SQL |
| kotlinx-coroutines | 1.11.0 | Programação assíncrona e `Flow` |
| kotlinx-datetime | 0.7.1 | Datas independentes de plataforma |
| AndroidX Lifecycle | 2.11.0 | `ViewModel` e coleta de estado com ciclo de vida |
| Gradle (catálogo de versões) | AGP 9.1.1 | Construção e dependências |
| kotlin.test | — | Testes multiplataforma |

### 2.1 Estrutura multiplataforma

O repositório tem três módulos:

| Módulo | Conteúdo |
|---|---|
| `shared` | Quase tudo: domínio, dados, apresentação e interface |
| `androidApp` | Um lançador mínimo (`MainActivity`) |
| `desktopApp` | Um lançador mínimo (`main.kt`) |

Dentro de `shared`, o código se organiza em *source sets*: `commonMain` (compartilhado), `androidMain` e `jvmMain` (específicos de plataforma) e seus equivalentes de teste. O único ponto em que o código comum precisa de algo da plataforma é a criação do driver do banco, resolvido com o mecanismo `expect`/`actual` (seção 4.4).

---

## 3. Arquitetura

### 3.1 Camadas

O projeto segue uma arquitetura em camadas com dependências em um único sentido:

```
┌─────────────────────────────────────────────────────────┐
│  ui            Composables (telas, componentes, tema)   │
├─────────────────────────────────────────────────────────┤
│  presentation  ViewModels, estados de tela, formatação  │
├─────────────────────────────────────────────────────────┤
│  domain        Modelos, casos de uso, interfaces        │
│                de repositório (Kotlin puro)             │
├─────────────────────────────────────────────────────────┤
│  data          Repositórios SQLDelight, mapeadores,     │
│                driver por plataforma                    │
└─────────────────────────────────────────────────────────┘
        ui → presentation → domain ← data
```

- **`domain`** não depende de nenhuma outra camada, nem de Android, Compose ou banco de dados. É a camada mais estável e a mais fácil de testar.
- **`data`** e **`presentation`** dependem de `domain`, nunca o contrário. O ViewModel conhece a *interface* do repositório, não a implementação.
- **`ui`** só desenha: recebe estado já formatado e funções para cada ação.

### 3.2 Decisões de projeto

| Decisão | Motivo |
|---|---|
| **Dinheiro como `Long` em centavos** | Ponto flutuante acumula erros (`0.1 + 0.2 ≠ 0.3`). 12,50 € é guardado como 1250. Formata-se só ao mostrar. |
| **Modelos imutáveis (`data class` com `val`)** | Evita alterações acidentais; mudanças usam `copy()`. |
| **Valores derivados são calculados, não guardados** | O saldo é `receitas − despesas`, calculado quando necessário; assim nunca fica dessincronizado. |
| **Enum para o tipo de movimento** | O compilador só aceita valores válidos. |
| **Repositório como interface do domínio** | A origem dos dados pode mudar sem alterar o ViewModel. Em testes, usa-se uma implementação falsa. |
| **Estado da tela imutável e já formatado** | A tela não decide formatação nem regras: só desenha. |
| **Funções de extensão soltas para mapeamento** | `toDomain()` e `toItemUi()` não guardam estado, então não precisam de classe. |

### 3.3 Fluxo de dados reativo

A tela não recebe ordens de atualização: ela **observa** um fluxo (`Flow`). Quando os dados mudam, tudo se recalcula sozinho.

```
Usuário toca "Guardar"
      │
      ▼
Tela (Compose) ──► ViewModel.save() ──► Repositório.add() ──► SQLite (INSERT)
                                                                 │
                         SQLDelight notifica que a tabela mudou  │
                                                                 ▼
Tela ◄── StateFlow ◄── ViewModel (combine + mapeia) ◄── Flow<List<Transaction>>
(recompõe)
```

Os ViewModels combinam várias fontes com `combine`. Por exemplo, o resumo mensal combina a lista de transações com o mês selecionado; a lista de movimentos combina transações, categorias e mês; o gráfico combina transações, categorias e mês. Quando o usuário troca de mês, todas as telas se atualizam sem código extra.

### 3.4 Seleção de mês compartilhada

Um objeto `MonthSelection` guarda o mês atual como `StateFlow<MonthKey>` e oferece `next()` e `previous()`. É criado uma só vez e compartilhado pelos ViewModels do resumo, da lista e do gráfico. `MonthKey(year, month)` é um tipo próprio, com a lógica de virada de ano (de dezembro avança para janeiro do ano seguinte e vice-versa), coberta por testes.

### 3.5 Camada de dados e plataforma

O banco é descrito em arquivos `.sq`, de onde o SQLDelight gera código Kotlin tipado. O código comum declara `expect class DatabaseDriverFactory`; cada plataforma fornece sua implementação `actual`:

| Plataforma | Driver |
|---|---|
| Android | Driver SQLite do Android (precisa de um `Context`) |
| Desktop | `JdbcSqliteDriver` sobre o arquivo `~/.fintrack/fintrack.db` |

O `App()` recebe a fábrica por parâmetro, de modo que cada lançador cria a sua e o código compartilhado não sabe de onde ela vem.

### 3.6 Modelo de dados

| Tabela | Colunas | Observações |
|---|---|---|
| `TransactionEntity` | `id`, `amountCents`, `type`, `categoryId`, `date`, `note` | Valor sempre positivo; o tipo (`INCOME`/`EXPENSE`) define o sinal |
| `CategoryEntity` | `id`, `name` | 7 categorias padrão criadas na primeira execução |
| `BudgetEntity` | `id`, `categoryId` (único), `limitCents` | Um orçamento por categoria |
| `SavingsGoalEntity` | `id`, `name`, `targetCents`, `savedCents` | `savedCents` começa em 0 |

Um **mapeador** (`toDomain()`) traduz as linhas do banco (textos e números) para os modelos do domínio (enum, `LocalDate`) e vice-versa.

---

## 4. Funcionalidades

A interface é organizada em quatro seções, acessadas por uma barra de navegação inferior, mais um botão flutuante `+` para criar itens.

*Figura 1 — Tela Resumo.* [inserir captura]
*Figura 2 — Tela Movimentos.* [inserir captura]
*Figura 3 — Tela Orçamentos.* [inserir captura]
*Figura 4 — Tela Metas.* [inserir captura]

### 4.1 Resumo

- Seletor de mês com botões anterior/próximo.
- Cartão de **saldo do mês**, em vermelho quando negativo.
- Cartões de **receitas** e **despesas**.
- **Distribuição do gasto** por categoria em uma barra única dividida em cores, com legenda de porcentagem e valor.

O caso de uso `CalculateMonthlySummaryUseCase` filtra as transações do mês (`Transaction.isIn(month)`) e soma receitas e despesas. `CalculateExpensesByCategoryUseCase` filtra as despesas do mês, agrupa por categoria, soma e ordena do maior para o menor.

### 4.2 Movimentos

- Lista do mês selecionado, em cartões. Cada linha mostra um círculo com a inicial da categoria (na cor dela), a categoria como título, a data e a nota, e o valor (despesas em branco com `-`, receitas em verde com `+`).
- Criação por diálogo: tipo (despesa/receita), valor, categoria e nota opcional.
- Exclusão com **diálogo de confirmação**.

O valor é digitado como texto. `parseCents` o converte em centavos **sem usar `Double`**, aceitando vírgula ou ponto, com no máximo duas casas decimais, e rejeitando entradas inválidas, zero e sinais. A conversão só acontece ao guardar, porque durante a digitação textos como `"12,"` são temporariamente inválidos mas devem poder aparecer.

### 4.3 Orçamentos

- Um orçamento por categoria, calculado sobre o **mês corrente**. O formulário só oferece categorias que ainda não têm orçamento.
- Cada cartão mostra o estado, quanto resta ("Restam 50,00 €") ou quanto foi excedido, uma barra com **marca de limite** e o detalhe ("50,00 € gastos de 100,00 €").
- Regras de estado, sobre o gasto em relação ao limite:

| Gasto / limite | Estado |
|---|---|
| menos de 80 % | Bom |
| de 80 % a 99 % | Perto do limite |
| exatamente 100 % | Esgotado |
| mais de 100 % | Excedido |

### 4.4 Metas de poupança

- Criação de meta com nome e valor-alvo.
- **Aporte** pelo botão "Aportar": soma ao valor guardado.
- O progresso é `guardado × 100 / alvo`, limitado a 100 %, com estado de meta concluída.
- Exclusão com confirmação.

---

## 5. Design de interface

### 5.1 Processo

A primeira versão usava os componentes de Material 3 com as cores padrão. Depois de funcional, a interface passou por um processo de redesenho em duas rodadas, com o apoio de um assistente de design baseado em IA, que analisou capturas de tela do aplicativo e entregou especificações (paleta, tipografia, espaçamento e telas "antes e depois"). As propostas foram aplicadas parcialmente, priorizando o que mais melhorava a clareza e cabia no prazo. O objetivo estético foi um estilo **minimalista e moderno**, próximo ao de aplicativos financeiros contemporâneos.

### 5.2 Decisões principais

| Aspecto | Decisão |
|---|---|
| **Cor com significado** | Violeta = ação e metas; verde = receita ou "bom"; vermelho = despesa em excesso ou erro; âmbar = aviso. O vermelho é reservado para quando algo vai mal. |
| **Tema** | Esquema escuro como principal e claro como secundário, seguindo o sistema operacional (`isSystemInDarkTheme()`). |
| **Tipografia** | Escala de oito estilos, com o saldo em 40 sp e valores em semi-negrito. |
| **Espaçamento** | Margem de tela de 16 dp, espaços de 4/8/12/16/24 dp e largura máxima de 720 dp no Desktop (conteúdo centralizado). |
| **Camadas, não bordas** | Fundo quase preto e cartões um tom mais claros, sem sombras. |
| **Ações discretas** | "Excluir" em cinza e sempre com confirmação; ação principal destacada. |
| **Cores fixas por categoria** | Cada categoria tem sempre a mesma cor em todas as telas. |
| **Sem biblioteca de ícones** | Evitou-se uma dependência extra; usam-se formas desenhadas e texto. |

### 5.3 Três conceitos, três formas

Uma observação de uso levou a uma decisão relevante. Em um teste, três conceitos diferentes eram desenhados com a mesma barra horizontal, e o usuário os confundia:

| Conceito | Significado de "cheio" | Forma adotada |
|---|---|---|
| Distribuição do gasto | Neutro: é 100 % do gasto do mês | Uma barra única dividida em cores, com legenda |
| Orçamento | Ruim: o limite foi usado | Barra com **marca de limite** e texto "Restam X" |
| Meta de poupança | Bom: objetivo atingido | Barra em cor própria (violeta), texto "Faltam X"; verde e "Conseguida" ao concluir |

Corrigiu-se também um erro conceitual: a barra de cada categoria era medida em relação à maior categoria (a maior aparecia sempre a 100 %). Passou a ser medida em relação ao **total do mês**, e cada linha mostra a porcentagem.

---

## 6. Testes

### 6.1 Estratégia

Os testes se concentram onde há **lógica de negócio** e funções puras, que são rápidas e determinísticas. Estão em `commonTest`, com `kotlin.test` (multiplataforma, e não JUnit, que só existe na JVM). A interface não tem testes automatizados; foi verificada manualmente em Desktop e em Android.

Princípios seguidos:

- **Padrão AAA:** preparar (*Arrange*), executar (*Act*), verificar (*Assert*).
- **Valor esperado calculado à mão**, nunca com a mesma lógica que está sendo testada: caso contrário o teste se compara consigo mesmo.
- **Ciclo vermelho → verde:** cria-se a forma mínima do que se testa, escreve-se o teste, vê-se falhar e implementa-se até passar.
- **Repositório falso** (`FakeCategoryRepository`, com `MutableStateFlow`) para testar casos de uso sem banco de dados, e `runTest` para funções `suspend`.

### 6.2 Cobertura

| Área | Arquivo de teste | Testes |
|---|---|---|
| Interpretação de valores (`parseCents`) | `ParseCentsTest` | 11 |
| Formatação de valores (`formatCents`) | `FormatCentsTest` | 4 |
| Resumo mensal | `CalculateMonthlySummaryUseCaseTest` | 4 |
| Estado de orçamentos | `CalculateBudgetStatusUseCaseTest` | 9 |
| Textos e barra de orçamento | `BudgetTextsTest` | 11 |
| Progresso de metas | `CalculateGoalProgressUseCaseTest` | 7 |
| Textos de metas | `GoalTextsTest` | 5 |
| Gasto por categoria | `CalculateExpensesByCategoryUseCaseTest` | 6 |
| Mês (`MonthKey`) | `MonthKeyTest` | 7 |
| Rótulo do mês | `MonthKeyFormatTest` | 5 |
| Categorias padrão | `SeedDefaultCategoriesUseCaseTest` | 4 |
| Item de transação para a interface | `TransactionItemUiTest` | 3 |
| Mapeador de transações | `TransactionMapperTest` | 2 |
| Teste de exemplo da plataforma | `SharedCommonTest` | 1 |
| **Total em `commonTest`** | | **79** |

Casos de borda cobertos incluem: virada de ano em `MonthKey`, mês sem transações, transações de outros meses, valores com zero ou sinais, limites exatos de 80 % e 100 % em orçamentos, e metas com alvo zero.

### 6.3 O que os testes detectaram

Os testes tornam visíveis erros que passariam despercebidos, tanto no código quanto nos próprios testes: um valor esperado com um dígito trocado, uma data com o ano errado, e testes de "não pertence ao mês" escritos com `assertTrue` em vez de `assertFalse`.

---

## 7. Processo de desenvolvimento

### 7.1 Planejamento e cronograma

O planejamento inicial estimava 4 horas de trabalho por semana e dividia o trabalho em blocos: conexão do banco, lista e formulário de movimentos, orçamentos e metas, navegação, tema e, opcionalmente, injeção de dependências. O núcleo (movimentos, orçamentos e metas) foi priorizado e o polimento deixado para o fim, para poder recortar do final se houvesse atraso.

Cronologia real, segundo o histórico do Git (26 commits):

| Data | Marco |
|---|---|
| 22 out | Projeto inicial; repositório com SQLDelight |
| 29 out | Banco ligado ao restante do aplicativo; lista de transações |
| 3 nov | Categorias padrão e personalizadas |
| 13 nov | Interpretação de valores em centavos; estado e ViewModel do formulário |
| 17 nov | Formulário de transações; tabelas de orçamentos e metas |
| 19 nov | Formulário de orçamento; metas |
| 26 nov | Navegação por abas entre transações, orçamentos e metas |
| 4–5 dez | Aportes, exclusão com confirmação, filtro por mês |
| 10 dez | Gráfico por categoria; tema; layout em cartões |
| 11 dez | Redesenho: cores, barra de progresso, seletor de mês, container, linhas, distribuição |

### 7.2 Método de trabalho

O desenvolvimento foi feito com o apoio de um assistente de IA em modo de **tutor**: o assistente indicava *o que* fazer, *em qual arquivo* e *por quê*, em passos pequenos, e revisava o código real do autor, que escrevia o código. Esse método está documentado em `docs/metodo-de-ensenanza.md`. Nas etapas finais, por limitação de prazo, combinou-se que o assistente escreveria diretamente parte da lógica de apresentação nova (por exemplo, a seleção de mês, o estado do resumo e os textos dos orçamentos) e **todos os testes** de lógica nova, que o autor revisou. A IA também produziu as propostas de redesenho descritas na seção 5, e as decisões de adotar ou não cada proposta foram do autor.

Acompanhamento de estudo: o caderno `docs/apuntes.md` registra o que foi aprendido em cada bloco e um registro de erros, e `docs/tests/` contém avaliações de conhecimento feitas durante o projeto.

### 7.3 Dificuldades e lições

| Problema | Causa | Lição |
|---|---|---|
| Aplicativo falhava ao abrir com `NoClassDefFoundError: kotlinx/datetime/Clock$System` | O catálogo declarava `kotlinx-datetime` 0.6.2, mas o Material 3 trazia a 0.7.1 em tempo de execução; as versões incompatíveis só se manifestavam ao executar, não ao compilar | Alinhar versões transitivas; reproduzido com um teste temporário na JVM e corrigido com a versão 0.7.1 e `kotlin.time.Clock` |
| Categorias e orçamentos não apareciam | Código gerado do SQLDelight desatualizado e arquivo `fintrack.db` criado antes de as tabelas existirem (as tabelas só são criadas se o arquivo é novo) | Regenerar o código; em um app real, usar migrações |
| Importações automáticas erradas (`java.*`, `javafx.*`, `jdk.internal.*`) | O IDE sugeriu a primeira opção | Em `commonMain`, qualquer `import` de `java`, `javafx` ou `jdk` é um erro |
| Funções de extensão colocadas dentro de classes (quatro vezes) | Confusão entre método e extensão | Extensões reutilizáveis vão soltas no arquivo |
| Valores criados mas nunca usados (repositório sem passar ao ViewModel, `onClick = { showForm }`) | Compila, mas não faz nada | Perguntar sempre: *para onde vai este valor?* |
| `mutableStateOf<Long>(0)` em vez de `<Long?>(null)` para o "id pendente" | O diálogo de exclusão aparecia ao abrir | Usar `null` como "nenhum selecionado" |
| Barra de progresso do Material 3 parecia duas barras | Indicador com lacuna e ponto final | Implementar uma barra própria com dois retângulos |
| Três conceitos com a mesma barra | Reuso excessivo do mesmo componente | Cada significado merece uma forma própria |

---

## 8. Resultados

O aplicativo cumpre os objetivos 1 a 8 da seção 1.2:

| Objetivo | Estado |
|---|---|
| Transações: criar, listar, excluir | ✔ |
| Resumo mensal com navegação entre meses | ✔ |
| Distribuição do gasto por categoria | ✔ |
| Orçamentos com estados | ✔ |
| Metas com aportes | ✔ |
| Persistência local | ✔ (SQLite, verificada fechando e reabrindo) |
| Tema claro/escuro | ✔ |
| Testes de lógica | ✔ (79 testes) |

Foi verificado em Desktop (Windows) e em Android (emulador), em tema claro e escuro, e os dados persistem entre execuções. A quase totalidade do código está em `commonMain`; os arquivos específicos de plataforma se limitam ao driver do banco, ao lançador e a um identificador de plataforma de exemplo.

---

## 9. Limitações

- **Não é possível editar transações**, apenas criá-las e excluí-las.
- **As categorias são fixas** (as 7 padrão): não há criação, edição ou exclusão pela interface.
- **Novas transações usam sempre a data de hoje**; não há seletor de data.
- **Orçamentos referem-se sempre ao mês corrente** e há um por categoria.
- **Textos da interface em espanhol e escritos diretamente no código.** Não há internacionalização; em um aplicativo real iriam em arquivos de recursos.
- **Sem injeção de dependências com framework.** A ligação entre repositórios e ViewModels é manual em `App()`.
- **Sem migrações de banco.** Se o esquema mudar, o arquivo local do Desktop deve ser apagado.
- **Sem testes automatizados de interface**, só de lógica.
- **Navegação simples**: seleção de aba por estado, sem biblioteca de navegação, suficiente para quatro telas sem hierarquia.

---

## 10. Conclusões e trabalho futuro

### 10.1 Conclusões

1. **Compartilhar código é viável e vale a pena.** Quase toda a lógica e toda a interface rodam sem alterações em Android e Desktop; só o driver do banco precisou de código por plataforma.
2. **A arquitetura em camadas compensou.** Separar domínio, dados e apresentação permitiu testar a lógica sem banco nem interface e trocar implementações (um repositório em memória por um com SQLite) sem alterar os ViewModels.
3. **Dinheiro em centavos inteiros e funções puras para as regras** reduzem erros e facilitam testar.
4. **A qualidade visual exige método.** O redesenho mostrou que cor, tipografia e espaçamento precisam de regras explícitas, e que um mesmo componente não deve representar significados diferentes.
5. **Muitos erros vieram de detalhes de ferramenta** (versões transitivas, código gerado desatualizado, importações automáticas) mais do que da linguagem, e aprender a diagnosticá-los foi parte importante do ganho.

### 10.2 Trabalho futuro

- Editar transações e gerenciar categorias.
- Seletor de data ao criar uma transação.
- Orçamentos por mês e gráfico de receitas e despesas dos últimos meses.
- Anel de progresso nas metas e ícones desenhados na navegação.
- Internacionalização com recursos de Compose Multiplatform.
- Injeção de dependências com Koin.
- Migrações de banco e testes de interface.
- Exportação e importação de dados.

---

## Anexo A — Estrutura do código-fonte

```
shared/src/
├── commonMain/
│   ├── kotlin/com/estudo/fintrack/
│   │   ├── App.kt                      composição da aplicação
│   │   ├── domain/
│   │   │   ├── model/                  Transaction, Category, Budget, SavingsGoal, MonthKey, ...
│   │   │   ├── repository/             interfaces dos repositórios
│   │   │   └── usecase/                CalculateMonthlySummary, CalculateBudgetStatus, ...
│   │   ├── data/                       repositórios SQLDelight, mapeadores, driver (expect)
│   │   ├── presentation/               ViewModels, estados, formatação, parse de valores
│   │   │   ├── budget/ goal/ transaction/
│   │   └── ui/                         telas e componentes Compose
│   │       ├── budget/ goals/ transaction/ theme/
│   └── sqldelight/.../db/              TransactionEntity.sq, CategoryEntity.sq, ...
├── commonTest/                         79 testes de lógica
├── androidMain/                        driver Android (actual)
└── jvmMain/                            driver Desktop (actual)
```

## Anexo B — Histórico de commits

| Data | Mensagem |
|---|---|
| 2026-10-22 | Projeto inicial |
| 2026-10-22 | Repositório com SQLDelight |
| 2026-10-29 | Conectar base de dados ao resto do app |
| 2026-10-29 | Criando caderno de notas (IA) |
| 2026-10-29 | Adicionando lista de transações |
| 2026-11-03 | Adicionando categorias default e categorias personalizadas |
| 2026-11-13 | Criando parser de texto a centavos |
| 2026-11-13 | Adicionando TransactionFormState e ViewModel |
| 2026-11-17 | Criando TransactionForm |
| 2026-11-17 | Adicionando SQL para orçamentos e metas de poupança |
| 2026-11-19 | Criando formulário de criação de Budget |
| 2026-11-19 | Adicionando metas e organizando arquivos |
| 2026-11-26 | Criando tabs para navegar entre transações, orçamentos e metas |
| 2026-12-04 | Adicionando aportes, exclusão com confirmação e filtro por mês |
| 2026-12-05 | Adicionando exclusão de transações com confirmação |
| 2026-12-10 | Adicionando gráfico de gastos por categoria |
| 2026-12-10 | Criando themes |
| 2026-12-10 | Modificando layout para cards |
| 2026-12-11 | Mostrando orcamento e metas em card |
| 2026-12-11 | Mudando cores e mostrando saldo negativo em vermelho |
| 2026-12-11 | Criando barra de progreso propria |
| 2026-12-11 | Aumentando seletor de mes e adicionando titulos |
| 2026-12-11 | Criando container de tela com largura maxima |
| 2026-12-11 | Mostrando categoria como titulo dos movimentos |
| 2026-12-11 | Simplificando linha de movimento e botao de apagar |
| 2026-12-11 | Mostrando reparto do gasto em barra empilhada |

> Nota: as mensagens de commit foram escritas pelo autor em português, na forma original em que constam no repositório (algumas, de 29 de outubro, com ortografia de rascunho).

## Anexo C — Como executar o projeto

| Plataforma | Como |
|---|---|
| Desktop | Tarefa Gradle `:desktopApp:run`, ou o botão ▶ ao lado de `main()` |
| Android | Executar a configuração `androidApp` em um emulador ou dispositivo |
| Testes | `./gradlew :shared:jvmTest` |

Os dados do Desktop ficam em `~/.fintrack/fintrack.db`. Para reiniciar o banco, basta apagar esse arquivo.

## Referências

- Documentação do Kotlin Multiplatform — kotlinlang.org
- Documentação do Compose Multiplatform — jetbrains.com/compose-multiplatform
- Documentação do Material Design 3 — m3.material.io
- Documentação do SQLDelight — sqldelight.github.io/sqldelight
- Documentação de kotlinx.coroutines e kotlinx-datetime — github.com/Kotlin
- Documentação do Android Developers (arquitetura e ViewModel) — developer.android.com
