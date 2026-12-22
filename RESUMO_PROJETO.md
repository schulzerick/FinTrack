# FinTrack: Resumo do projeto


## 1. Objetivo

Construir um exemplo completo de aplicativo de finanças pessoais com Kotlin Multiplatform, que roda em Android e em Desktop (Windows) a partir de um único código-fonte, com armazenamento persistente, arquitetura em camadas e testes automatizados da lógica.

## 2. Escopo

| Registrar, listar e excluir movimentos (receitas e despesas) com categoria e nota
| Resumo mensal com navegação entre meses
| Distribuição do gasto por categoria
| Orçamentos mensais por categoria, com estado (bom, perto do limite, esgotado, superado)
| Metas de poupança com aportes e acompanhamento do progresso
| Persistência local em SQLite
| Tema claro e escuro

## 3. Arquitetura

O código compartilhado fica no módulo `shared`, e `androidApp` e `desktopApp` são só lançadores mínimos. Dentro de `shared`, as camadas dependem em um único sentido:

- **domain**: modelos, casos de uso e interfaces de repositório. Kotlin puro, sem Android, Compose nem banco de dados.
- **data**: repositórios SQLDelight, mapeadores e o driver do banco de cada plataforma (`expect/actual`).
- **presentation**: ViewModels, estados de tela e formatação de valores e textos.
- **ui**: telas e componentes Compose Multiplatform, tema e cores.

## 4. Etapas do desenvolvimento

| Etapa | Trabalho | Principal aprendizado |
|---|---|---|
| 1. Estrutura e banco | Projeto KMP com módulos `shared`, `androidApp` e `desktopApp`; banco com SQLDelight | O que é cada *source set* e que a plataforma só entra pelo `expect/actual` |
| 2. Domínio e testes | Modelos imutáveis, dinheiro em centavos, casos de uso de resumo mensal, orçamentos, metas e gasto por categoria | Ciclo de teste vermelho → verde, valor esperado calculado à mão, repositório falso |
| 3. Movimentos e formulário | Categorias padrão, `parseCents` sem `Double`, ViewModel do formulário, lista de transações | UI reativa (`StateFlow`, `combine`) e função de extensão solta, não dentro de classe |
| 4. Orçamentos, metas e navegação | Telas de orçamento e meta, aportes, exclusão com confirmação, filtro por mês, abas | Valor criado e não usado compila mas não faz nada |
| 5. Tema e gráfico | `FinTrackTheme` claro/escuro, cores com significado, gráfico de gasto por categoria | A barra deve medir a parte do total, não a maior categoria |
| 6. Redesenho | Barra empilhada no reparto, cartão de orçamento com marca de limite, cartão de meta, barra de progresso própria, container com largura máxima | Cada significado merece sua forma visual; a UI só desenha texto já pronto |
| 7. Encerramento | Limpeza de imports e código morto, prova final em Android, documentação | Revisar o conjunto antes de entregar |

## 5. O que aprendi

- **Kotlin Multiplatform.** Quase toda a lógica e toda a interface rodam sem alterações em Android e Desktop; só o driver do banco precisou de código por plataforma.
- **Camadas.** Separar domínio, dados e apresentação permitiu testar a lógica sem banco nem tela, e trocar implementações sem mexer nos ViewModels.
- **Dinheiro e funções puras.** Guardar centavos inteiros e deixar as regras em funções puras reduz erros e facilita os testes.
- **Erros de ferramenta.** Versões de bibliotecas incompatíveis, código gerado desatualizado e importações automáticas erradas custaram mais tempo que a própria linguagem.

## 6. Autoria e uso de IA

Este projeto foi desenvolvido com a ajuda de um assistente de IA (Claude, da Anthropic), usado como tutor: explicou conceitos, propôs a ordem do trabalho, deu esqueletos e revisou o código do autor a cada passo.

- **Gerado pelo assistente, por falta de tempo:** os testes das etapas finais (textos de orçamentos e metas, item de transação) e a lógica de apresentação do redesenho que esses testes cobrem (`BudgetTexts`, `GoalTexts`, categoria como título do movimento e percentual do reparto do gasto).
- **Propostas de design:** as especificações visuais do redesenho (paleta, tipografia e formas de cada conceito) vieram de um assistente de design baseado em IA, a partir de capturas de tela do aplicativo. O autor decidiu o que adotar.
- **Escrito pelo autor:** o domínio e os casos de uso, a interpretação de valores, os repositórios, os ViewModels de formulário, o tema e toda a interface Compose, além dos testes iniciais do domínio, feitos passo a passo com revisão do assistente.
