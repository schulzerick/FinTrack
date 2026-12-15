# Cuaderno de apuntes — FinTrack

Cuaderno de estudio del proyecto final: una app de finanzas personales con Kotlin Multiplatform (Android + Desktop). Se actualiza al cerrar cada bloque. Cada apartado explica **qué** se hizo y, sobre todo, **por qué**.

Documentos relacionados: [planificacion.md](planificacion.md) · [tests/](tests/)

---

## Bloque 0 — Estructura de un proyecto KMP

**Idea central.** Kotlin Multiplatform permite escribir el código una vez y reutilizarlo en varias plataformas. Solo lo que es específico de cada sistema se escribe aparte.

**Los tres módulos del proyecto**

| Módulo | Qué contiene |
|---|---|
| `shared` | Casi todo: lógica, modelos, base de datos y la interfaz con Compose |
| `androidApp` | Un lanzador mínimo de Android (`MainActivity`) |
| `desktopApp` | Un lanzador mínimo de escritorio (`main.kt`) |

**Source sets dentro de `shared`:** `commonMain` (código compartido), `androidMain` (solo Android), `jvmMain` (Desktop; en KMP "Desktop" es el destino `jvm`) y sus equivalentes de test.

**Gradle y el catálogo de versiones.** `gradle/libs.versions.toml` guarda en un único sitio las versiones y librerías. Para añadir una dependencia se hacen dos cosas: declararla en el catálogo y usarla en el `build.gradle.kts` del módulo (`libs.kotlinx.datetime`; los guiones del catálogo pasan a ser puntos).

**Regla de las dependencias.** Una librería que usa el código de `commonMain` se declara en `commonMain.dependencies`. Lo que se declara en `androidMain` solo lo ve el código de Android. Declararla en el sitio equivocado compila al sincronizar, pero falla al usarla desde el código común.

---

## Bloque 1 — Capa de dominio

**Qué es.** Kotlin puro, sin Android, Compose ni base de datos. Contiene las "cosas" del negocio y las reglas para operar con ellas. Es la capa más estable y más fácil de testear.

**Modelos creados:** `MovementType` (enum), `Category`, `Transaction` y `MonthlySummary` (todas `data class`, salvo el enum).

**Decisiones y su porqué**

- **El dinero se guarda como `Long` de céntimos, nunca como `Double`.** La coma flotante arrastra errores (`0.1 + 0.2` no da exactamente `0.3`) y con dinero eso no es aceptable. 12,50 € se guarda como 1250.
- **Los modelos son inmutables (`val`).** Para cambiar algo se crea una copia con `copy()`. Evita muchos fallos.
- **El balance es una propiedad calculada**, no un campo guardado. Un dato que se puede derivar de otros no se almacena: se calcula, así no puede quedar desincronizado.
- **Un enum, no un `String`, para el tipo de movimiento.** El compilador solo admite los valores válidos.

**Casos de uso.** Un caso de uso encapsula una acción del negocio. `CalculateMonthlySummaryUseCase` recibe una lista de transacciones y devuelve un resumen. Usa `operator fun invoke` para poder llamarlo como una función.

**Tests: el patrón AAA.** Arrange (preparar), Act (ejecutar), Assert (comprobar).

- El valor esperado debe ser un número fijo calculado a mano, **nunca** calculado con la misma lógica que se prueba; si no, el test se compara consigo mismo y no prueba nada.
- Un test sin ninguna comprobación (`assert`) siempre pasa y da falsa seguridad.
- En `commonTest` se usa `kotlin.test` (multiplataforma), no JUnit, que solo existe en la JVM.

---

## Bloque 2 — Presentación

**Formatear dinero.** `formatCents` convierte 10470 en `"104,70 €"`. Es una función pura de la capa de presentación: el dominio sigue trabajando en céntimos y solo se formatea al mostrar. Trampa con negativos: `/` y `%` conservan el signo, así que se calcula con el valor absoluto y el signo se pone aparte.

**Compose.** La interfaz se describe con funciones `@Composable`. Se combinan como piezas (`Column`, `Text`, `Button`) y se ajustan con `Modifier`.

**ViewModel y estado.**

- `SummaryUiState` es lo que la pantalla necesita para dibujar, ya formateado.
- `SummaryViewModel` guarda el estado y lo expone como `StateFlow` de solo lectura.
- `App()` lo observa con `collectAsStateWithLifecycle()` y Compose redibuja solo cuando el valor cambia.
- La pantalla solo dibuja; la lógica vive fuera de ella.

---

## Bloque 3 — Persistencia

**Repositorio.** `TransactionRepository` es una **interfaz** del dominio: dice qué operaciones se necesitan (`observeAll`, `add`) sin decir cómo se guardan. Hay dos implementaciones: `InMemoryTransactionRepository` y `SqlDelightTransactionRepository`. El ViewModel solo conoce la interfaz, así que se puede cambiar una por otra sin tocarlo (inyección de dependencias por constructor).

**Flow y suspend.** `Flow` es un flujo de valores a lo largo del tiempo. `suspend` marca una función que puede pausarse sin bloquear la interfaz; se llama desde una corrutina (`viewModelScope.launch`).

**Flujo reactivo de datos.** La pantalla no recibe órdenes de refrescarse: observa un `Flow` (patrón observador). Al guardar, el código generado por SQLDelight avisa (`notifyQueries`) de que la tabla cambió; `selectAll().asFlow()` vuelve a leer y emite; cada capa transforma el valor (`toDomain`, `buildState`) y `collectAsStateWithLifecycle()` lo convierte en estado de Compose, que redibuja. Camino completo: Pantalla → ViewModel → Repositorio → SQLite (ida) y, por `Flow`, de vuelta hasta la pantalla.

**SQLDelight.** Se escribe SQL en un archivo `.sq` y se genera código Kotlin tipado. La ruta del archivo debe coincidir con el `packageName` configurado. Genera `FinTrackDatabase`, la fila `TransactionEntity` y las consultas.

**Driver por plataforma: `expect`/`actual`.** El código común declara `expect class DatabaseDriverFactory`; Android y Desktop dan cada uno su `actual`. Android necesita un `Context`; Desktop abre un archivo en la carpeta del usuario y crea las tablas solo si el archivo es nuevo.

**Mapper.** SQLDelight habla en `TransactionEntity` (textos y números) y el dominio habla en `Transaction` (enum y `LocalDate`). `toDomain()` traduce de uno a otro; al guardar se hace al revés (`.name` y `.toString()`). Es una función de extensión suelta, no una clase.

**Conexión a la app.** `App()` recibe un `DatabaseDriverFactory` como parámetro: cada lanzador (`MainActivity` en Android, `main.kt` en Desktop) crea el suyo, y `App()` solo lo usa sin saber de dónde viene. El repositorio se construye dentro de la lambda de `viewModel { ... }`, que solo se ejecuta al crear el ViewModel y devuelve el valor de su **última línea**. Las líneas anteriores solo preparan cosas.

**Estado actual (22 oct):** Bloque A completado. La app persiste los datos en SQLite (verificado en Desktop: los gastos añadidos siguen ahí al cerrar y reabrir; la base está en `~/.fintrack/fintrack.db`).

---

## Bloque 4 — Lista de movimientos, categorías y formulario de alta

**B1 completado: el modelo de una fila.** `TransactionItemUi` es lo que una fila de la lista necesita para dibujarse, con todo ya formateado (`title`, `amount`, `date` como texto e `isExpense`). `Transaction.toItemUi()` lo construye desde el dominio:

- El importe se guarda siempre positivo; el tipo decide el signo (`+` ingreso, `-` gasto).
- La fecha se formatea como `dd/MM/yyyy` convirtiendo día y mes a texto y rellenando con `padStart(2, '0')`. En una plantilla de string, las expresiones con punto se escriben con llaves: `${date.year}`.
- Sin nota, el título es `"Sin nota"` (`note.ifBlank { ... }`).
- `isExpense` es la comparación `type == MovementType.EXPENSE`, que ya es un `Boolean`.

**Flujo de trabajo con tests (rojo → verde).** 1) Crear la forma mínima de lo que se prueba (modelo y función con `TODO()`); 2) escribir el test y verlo fallar; 3) implementar hasta que pase. Un test en rojo lleva siempre a una pregunta: ¿se equivoca el código o el valor esperado? Se decide contrastando con la regla, y el esperado se **deduce campo a campo desde la entrada**, nunca de memoria ni copiando el resultado real.

**Herramienta útil:** en el panel de resultados, al pulsar un test fallido aparece "Click to see difference", una comparación lado a lado del esperado y el obtenido.

**Texto de usuario.** Los textos como `"Sin nota"` están escritos en el código. En una app real irían en archivos de recursos para poder traducirlos (Compose Multiplatform tiene un sistema para ello). Queda como mejora futura.

**B2 y B3: la lista en pantalla.**

- `TransactionRow` dibuja una fila: una `Row` con `Arrangement.SpaceBetween` (título y fecha a la izquierda en una `Column`, importe a la derecha). El color del importe sale del tema (`colorScheme.error` para gastos, `primary` para ingresos) con un `if` como expresión, así se adapta solo al cambiar el tema.
- `TransactionList` usa `LazyColumn` con `items(..., key = { it.id })`. Solo dibuja las filas visibles, y la `key` permite a Compose reconocer qué fila es cuál cuando la lista cambia. Recibe un `modifier` para que quien la use decida su tamaño (`Modifier.weight(1f)` en `App()`).
- **Dos ViewModels, un repositorio.** `SummaryViewModel` y `TransactionViewModel` comparten el mismo repositorio, que se crea una sola vez con `remember { }`. Sin `remember` se crearía uno nuevo en cada recomposición; sin compartirlo, cada ViewModel tendría su propia conexión y no se enterarían de los cambios del otro. Este cableado manual es la motivación de Koin.

**B4: categorías.** Misma receta que las transacciones: `CategoryEntity.sq` (tabla, `selectAll ORDER BY name`, `insert`), interfaz `CategoryRepository`, mapper `CategoryEntity.toDomain()` y `SqlDelightCategoryRepository`. Dos funciones de extensión con el mismo nombre (`toDomain`) no chocan: Kotlin elige por el tipo sobre el que se llama.

- **Categorías por defecto.** `SeedDefaultCategoriesUseCase` crea las 7 por defecto solo si la tabla está vacía (guard clause con `return`). Se ejecuta al arrancar con `LaunchedEffect(Unit)`. Es *idempotente*: llamarlo varias veces no duplica nada, y eso es lo que permite ejecutarlo en cada arranque. Se eligió código común frente a sembrar en el driver (sería duplicar la lista en Android y Desktop).
- **Tests con un repositorio falso.** `FakeCategoryRepository` (en `commonTest`) cumple el contrato con un `MutableStateFlow`, así el caso de uso se prueba sin base de datos. Como `invoke()` es `suspend`, los tests usan `runTest` (de `kotlinx-coroutines-test`).
- **Limitación conocida:** no se pueden editar ni borrar categorías (borrar plantea qué hacer con los movimientos que la usan).
- **Si se añade una tabla con una base de datos de Desktop ya existente**, hay que borrar el archivo `~/.fintrack/fintrack.db`: las tablas solo se crean si el archivo es nuevo. En una app real se resolvería con migraciones.

**B5: el formulario de alta.**

- **`parseCents(text): Long?`** convierte el texto del importe en céntimos, o `null` si no es válido. Reglas: coma o punto, máximo dos decimales, sin signo ni cero. Se implementa con texto y enteros, **sin `toDouble()`** (el error de coma flotante). Una cadena de filtros con `?: return null` y `all { it.isDigit() }`; `padEnd(2, '0')` completa `"5"` en `"50"`.
- **`TransactionFormState`** es todo lo que guarda el formulario mientras se escribe. El importe es un `String` (no un `Long`) porque mientras se teclea `"12,"` no es válido pero debe poder mostrarse. La conversión se hace solo al guardar.
- **`TransactionFormViewModel`**: un `MutableStateFlow` privado, expuesto de solo lectura con `asStateFlow()`; cuatro funciones `onXChange` de una línea (`_state.update { it.copy(campo = valor) }`); un `init` que observa las categorías con `collect`; y `save()`, que valida **primero** (importe y categoría, con mensaje de error y `return`) y guarda **después**.
- **Smart cast.** Tras `if (x == null) return`, Kotlin ya trata `x` como no nulo.
- **`TransactionFormDialog` y *state hoisting*.** El diálogo no guarda estado: recibe el estado y **una función por cada acción** (tipos función como `(String) -> Unit`). `FilterChip` recibe `selected` calculado desde el estado (`state.type == MovementType.EXPENSE`), nunca lo recuerda. `FlowRow` pasa a la línea siguiente cuando no caben las categorías. Se conecta con referencias a función (`formViewModel::onAmountChange`).
- **`var showForm by remember { mutableStateOf(false) }`**: estado de interfaz (si el diálogo se ve) que vive en el composable, no en el ViewModel.

---

## Bloque 5 — Presupuestos, metas y borrado con confirmación

- **Presupuesto** = límite mensual de una categoría (`BudgetEntity`, `categoryId` único). Siempre se calcula sobre el **mes actual**; por eso Presupuestos y Metas no llevan selector de mes (decisión deliberada).
- **Estado de presupuesto** (`CalculateBudgetStatusUseCase`): menos del 80 % → bien; de 80 % a 99 % → cerca; 100 % exacto → agotado; más → superado. Se compara con enteros (`gastado * 100 >= limite * 80`) para no usar decimales.
- **Meta de ahorro** (`SavingsGoalEntity`): `savedCents` empieza en 0; un **aporte** suma a lo guardado. El progreso es `guardado * 100 / objetivo`, tope 100 %.
- **Borrar con confirmación:** una variable `deletingId: Long?` en `App.kt`; `null` = ningún diálogo; con valor = se muestra `ConfirmDialog`. Un `Long` con valor 0 por defecto abría el diálogo al arrancar: se usa `null` como "nada seleccionado".
- **Filtro por mes:** `MonthKey(year, month)` + `MonthSelection` (un `StateFlow` compartido por los ViewModels). `combine(transacciones, mes)` recalcula todo al cambiar de mes.

## Bloque 6 — Gráfico de gasto y tema

- **Gasto por categoría** (`CalculateExpensesByCategoryUseCase`): filtra gastos del mes, agrupa por categoría, suma y ordena de mayor a menor.
- **Error de concepto corregido:** las barras se medían contra la categoría mayor (la mayor siempre al 100 %). Ahora cada barra mide su parte del **total del mes** y se muestra el porcentaje.
- **Tema:** `FinTrackTheme` con `DarkColors`/`LightColors` y `isSystemInDarkTheme()`. Colores con significado propio como funciones (`incomeColor()`, `expenseColor()`, `warningColor()`). Tipografía en `FinTypography`.
- **Colores por categoría** fijos (`categoryColor(name)`): la misma categoría tiene el mismo color en todas las pantallas.

## Bloque 7 — Rediseño visual

- Se pidió un rediseño a un asistente de diseño con capturas de la app. Dos rondas: la primera pulió paleta y tipografía; la segunda detectó que **tres conceptos distintos usaban la misma barra** y confundían.
- Regla resultante: *cada significado tiene su forma*. Reparto del gasto → barra apilada con leyenda; presupuesto → barra con marca de límite + "Quedan X" + etiqueta de estado; meta → barra violeta con "Faltan X".
- Piezas: `ScreenContainer` (ancho máximo 720 dp, centrado), `ScreenHeader` (título + subtítulo gris), `ProgressBar` propia (la de Material 3 dibuja un hueco y un punto final que parecían dos barras), `DeleteButton` discreto en gris, `NavigationBar` inferior con `FloatingActionButton`.
- **Lógica de textos separada de la UI y con tests** (`BudgetTexts`, `GoalTexts`): la pantalla solo pinta cadenas ya formadas.
- Calendario real del rediseño: 10-11 dic.

## Criterios de diseño

**¿Clase o función suelta?** Una clase aporta algo cuando (1) guarda estado entre llamadas, (2) cumple un contrato o debe ser sustituible, o (3) recibe dependencias por constructor que usa en varias funciones. Si ninguna se cumple, una función suelta es suficiente.

**¿Dónde va cada cosa?** `domain` no depende de nadie. `data` y `presentation` dependen de `domain`, nunca al revés.

---

## Bitácora de errores y aprendizajes

| Qué pasó | Qué enseñó |
|---|---|
| `kotlinx-datetime` declarada en `androidMain` | Las dependencias del código común van en `commonMain` |
| Valor esperado de un test calculado con el mismo código que se probaba | El valor esperado se calcula a mano |
| Una suma mal hecha en el test (11130 en vez de 11030) | El test detectó el error de quien lo escribió |
| Tests sin `@Test` o con `assert` fuera de una función | Un test es una función anotada con `@Test` |
| `import org.junit.Test` en `commonTest` | El código común solo usa librerías multiplataforma |
| Funciones de extensión dentro de una `class` (ocurrió tres veces: `formatCents`, `toDomain`, `toItemUi`) | Las extensiones reutilizables van sueltas en el archivo. Truco visual: una función suelta empieza en el margen izquierdo, sin sangría |
| Firma mal escrita: `fun X.f: Tipo(){` | Estructura de una función: `fun` nombre `(` parámetros `)` `:` tipo `{`. Los paréntesis van siempre tras el nombre |
| Crear primero un test sin que existan las clases que usa | Flujo correcto: forma mínima, test en rojo, implementar hasta verde |
| Valores esperados de un test que contradecían su propia entrada (un `EXPENSE` con esperado de ingreso: `+` e `isExpense = false`) | El tipo de la entrada decide el signo y `isExpense`. Antes de escribir el esperado, leer la entrada y deducir cada campo con su regla |
| Una fecha esperada con el año mal tecleado (`2006` en vez de `2026`) | Es el tipo de despiste que los tests existen para cazar; hay que ejecutarlos siempre |
| Una función `suspend` llamada sin `launch` | Las funciones `suspend` se llaman desde una corrutina |
| `insert(...)` sin indicar de qué objeto es | Toda función pertenece a un objeto: `database.transactionEntityQueries.insert(...)` |
| Un test que fallaba por el nombre antiguo de otro test | El IDE guarda configuraciones de ejecución; se vuelve a lanzar desde la clase |
| Un repositorio de SQLDelight creado pero no pasado al ViewModel (se descartaba) | Crear un valor no basta: hay que guardarlo en una variable y usarlo. La app compilaba pero no persistía |
| `@Preview` en una función con parámetros | Las funciones de previsualización no pueden tener parámetros |
| No aparecía la opción de ejecutar Desktop | La configuración se crea la primera vez desde el ▶ de `main()` o con la tarea Gradle `:desktopApp:run` |
| Función de extensión dentro de una `interface` (`CategoryMapper`) | Cuarta vez con el mismo patrón. Además, la `interface CategoryEntity` ocultaba la clase generada y `id`/`name` "no existían" |
| `assertEquals("12,50", parseCents("12,50"))`: el esperado era la entrada | El esperado es lo que **debe salir** (céntimos o `null`), no lo que entra |
| Tests de `parseCents` con valores esperados erróneos (12 en vez de 1200; `0` en vez de `null`) | Antes de escribir el esperado: ¿es válido? Si sí, euros × 100 + céntimos; si no, `null` |
| `implement` en vez de `:` | Kotlin usa `:` para extender y para implementar |
| Estado guardado en una variable local dentro de una función | El estado compartido entre funciones es una propiedad de la clase |
| Valores creados y no usados: repositorio no pasado, `collect` con `categoryRepository` suelto, `Transaction(...)` sin `add`, `onClick = { showForm }` | Cuatro veces: compila, pero no hace nada. Pregunta para cazarlo: *¿a dónde va este valor?* |
| `val db = ...` como última línea de un `remember { }` | La lambda devuelve su última línea; una declaración no es un valor |
| `it.copy(list)` sin nombre de campo | `copy` recibe los parámetros por nombre: `copy(campo = valor)` |
| Un `=` donde va `==` (`selected = a = b`) | `=` asigna, `==` compara |
| Dos campos en lambdas separadas por una coma dentro de `text = { }` | Los hijos de un contenedor se separan con saltos de línea, no con comas |
| `onClick` con `->` | La flecha solo se usa si la lambda recibe parámetros |
| Variable declarada después de usarla (`showForm`) | Kotlin lee de arriba abajo: se declara antes |
| Versión de `kotlinx-datetime` (0.6.2) distinta de la que trae Material 3 (0.7.1): `NoClassDefFoundError: Clock$System` al ejecutar | Compila pero falla en ejecución. Se alinea la versión y se usa `kotlin.time.Clock` |
| Código generado de SQLDelight obsoleto y `fintrack.db` creado antes de las tablas | Regenerar; la BD de Desktop solo crea tablas si el archivo es nuevo (en una app real, migraciones) |
| Auto-imports erróneos: `java.awt.Color`, `java.lang.reflect.Modifier`, `androidx.annotation.ArrayRes` | En `commonMain`, cualquier import de `java`, `javafx`, `jdk` o `androidx.annotation` es un error |
| Colores con sintaxis HTML (`Color(#F5B841)`) | En Compose: `Color(0xFFF5B841)` (`0x` + alfa `FF` + RGB) |
| Contenido del `Scaffold` fuera de su lambda y falta de `innerPadding` | El contenido va dentro de `{ innerPadding -> ... }` y se aplica ese padding |
| Una `when` sin asignaciones en el `onClick` del botón flotante | Nombrar una variable no hace nada; hay que asignarla (`showForm = true`) |
| Una barra al 100 % de "Hogar" con 50 € gastados | No era un fallo de datos, era un diseño que medía contra la mayor categoría |

---

## Glosario

- **Source set:** carpeta de código para un destino (`commonMain`, `androidMain`, `jvmMain`).
- **`expect`/`actual`:** el código común declara lo que espera; cada plataforma lo implementa.
- **Composable:** función `@Composable` que dibuja una parte de la interfaz.
- **ViewModel:** objeto que guarda el estado de una pantalla y sobrevive a los redibujados.
- **StateFlow / Flow:** contenedores de valores que cambian con el tiempo; Compose se suscribe y redibuja.
- **Corrutina:** código que puede pausarse sin bloquear el hilo.
- **Repositorio:** capa que oculta de dónde vienen los datos.
- **Caso de uso:** una acción del negocio encapsulada en una clase pequeña.
- **`combine`:** une varios `Flow` y emite un resultado nuevo cuando cualquiera cambia.
- **`innerPadding`:** margen que el `Scaffold` reserva para barras y botones; el contenido debe aplicarlo.
- **Marca de límite:** línea en la barra de un presupuesto que señala el punto a partir del cual se está "cerca".
