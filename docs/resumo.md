# FinTrack — Resumo do projeto

App de finanças pessoais em Kotlin Multiplatform (Android + Desktop), feito entre 22/10 e dezembro de 2026. Código compartilhado em `shared/`, 79 testes em `commonTest`.

## Etapas

**1. Estrutura e banco**
Projeto KMP com módulos `shared`, `androidApp` e `desktopApp`. Banco com SQLDelight e `expect/actual` para o driver de cada plataforma.
*Aprendi:* o que é cada *source set* e que a plataforma só entra pelo `expect/actual`.

**2. Domínio e testes **
Modelos imutáveis, dinheiro em centavos (`Long`), casos de uso de resumo mensal, orçamentos, metas e gasto por categoria.
*Aprendi:* ciclo teste vermelho → verde, esperado calculado à mão, AAA e repositório falso.

**3. Movimentos e formulário**
Categorias padrão, `parseCents` sem `Double`, ViewModel do formulário e lista de transações com `Flow`.
*Aprendi:* UI reativa (`StateFlow`, `combine`) e função de extensão solta, não dentro de classe.

**4. Orçamentos, metas e navegação**
Telas de orçamento e meta, aportes, exclusão com confirmação (`id: Long?` nulo = sem diálogo), filtro por mês e abas.
*Aprendi:* valor criado e não usado compila mas não faz nada; sempre perguntar "para onde vai este valor?".

**5. Tema e gráfico**
`FinTrackTheme` claro/escuro, cores com significado, gráfico de gasto por categoria.
*Aprendi:* a barra deve medir a parte do total, não a maior categoria.

**6. Redesenho**
Barra empilhada no reparto, cartão de orçamento com marca de limite, cartão de meta, barra de progresso própria, container com largura máxima, textos de apresentação com testes.
*Aprendi:* cada significado merece sua forma visual; a UI só desenha texto já pronto.

**7. Encerramento**
Memória do projeto, limpeza de imports e código morto, prova final em Android.

