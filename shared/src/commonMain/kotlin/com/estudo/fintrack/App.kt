package com.estudo.fintrack

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.estudo.fintrack.data.DatabaseDriverFactory
import com.estudo.fintrack.data.SqlDelightBudgetRepository
import com.estudo.fintrack.data.SqlDelightCategoryRepository
import com.estudo.fintrack.data.SqlDelightSavingsGoalRepository
import com.estudo.fintrack.data.SqlDelightTransactionRepository
import com.estudo.fintrack.db.FinTrackDatabase
import com.estudo.fintrack.domain.usecase.SeedDefaultCategoriesUseCase
import com.estudo.fintrack.presentation.SummaryViewModel
import com.estudo.fintrack.presentation.TransactionFormViewModel
import com.estudo.fintrack.presentation.TransactionViewModel
import com.estudo.fintrack.ui.TransactionFormDialog
import com.estudo.fintrack.ui.TransactionList
import com.estudo.fintrack.presentation.BudgetFormViewModel
import com.estudo.fintrack.presentation.BudgetViewModel
import com.estudo.fintrack.presentation.ExpensesChartViewModel
import com.estudo.fintrack.presentation.GoalContributeViewModel
import com.estudo.fintrack.presentation.GoalFormViewModel
import com.estudo.fintrack.presentation.MonthSelection
import com.estudo.fintrack.presentation.SavingsGoalViewModel
import com.estudo.fintrack.presentation.toLabel
import com.estudo.fintrack.ui.BudgetFormDialog
import com.estudo.fintrack.ui.BudgetList
import com.estudo.fintrack.ui.ConfirmDialog
import com.estudo.fintrack.ui.ContributeDialog
import com.estudo.fintrack.ui.ExpenseBars
import com.estudo.fintrack.ui.GoalFormDialog
import com.estudo.fintrack.ui.GoalList
import com.estudo.fintrack.ui.MonthSelector
import com.estudo.fintrack.ui.ScreenContainer
import com.estudo.fintrack.ui.SummaryScreen
import com.estudo.fintrack.ui.theme.FinTrackTheme


@Composable

fun App(driverFactory: DatabaseDriverFactory) {

    FinTrackTheme {

        Surface(modifier = Modifier.fillMaxSize()){


            val database = remember {
                val driver = driverFactory.createDriver()
                FinTrackDatabase(driver)
            }

            val transactionRepository = remember {
                SqlDelightTransactionRepository(database)
            }

            val categoryRepository = remember {
                SqlDelightCategoryRepository(database)
            }

            val budgetRepository = remember {
                SqlDelightBudgetRepository(database)
            }

            val savingsGoalRepository = remember {
                SqlDelightSavingsGoalRepository(database)
            }

            LaunchedEffect(Unit) {
                SeedDefaultCategoriesUseCase(categoryRepository)()
            }

            val monthSelection = remember { MonthSelection() }

            val summaryViewModel = viewModel { SummaryViewModel(transactionRepository, monthSelection) }
            val transactionViewModel = viewModel { TransactionViewModel(transactionRepository, categoryRepository, monthSelection) }

            val summaryState by summaryViewModel.uiState.collectAsStateWithLifecycle()
            val transactionState by transactionViewModel.uiState.collectAsStateWithLifecycle()

            val formViewModel = viewModel { TransactionFormViewModel(transactionRepository, categoryRepository) }
            val formState by formViewModel.state.collectAsStateWithLifecycle()

            val budgetViewModel = viewModel {
                BudgetViewModel(budgetRepository, transactionRepository, categoryRepository)
            }
            val budgetState by budgetViewModel.uiState.collectAsStateWithLifecycle()

            val budgetFormViewModel = viewModel {
                BudgetFormViewModel(budgetRepository, categoryRepository)
            }
            val budgetFormState by budgetFormViewModel.state.collectAsStateWithLifecycle()

            var showBudgetForm by remember { mutableStateOf(false) }

            var showForm by remember { mutableStateOf(false) }

            val goalViewModel = viewModel { SavingsGoalViewModel(savingsGoalRepository) }

            val goalFormViewModel = viewModel { GoalFormViewModel(savingsGoalRepository) }

            val goalFormState by goalFormViewModel.state.collectAsStateWithLifecycle()

            val goalState by goalViewModel.uiState.collectAsStateWithLifecycle()

            var showGoalForm by remember { mutableStateOf(false) }

            var selectedTab by remember { mutableIntStateOf(0) }

            var deletingBudgetId by remember {mutableStateOf<Long?>(null)}
            var deletingGoalId by remember {mutableStateOf<Long?>(null)}
            var deletingTransactionId by remember { mutableStateOf<Long?>(null) }


            val contributeViewModel = viewModel { GoalContributeViewModel(savingsGoalRepository) }
            val contributeState by contributeViewModel.state.collectAsStateWithLifecycle()
            var contributingGoalId by remember { mutableStateOf<Long?>(null) }

            val chartViewModel = viewModel {
                ExpensesChartViewModel(transactionRepository, categoryRepository, monthSelection)
            }
            val chartState by chartViewModel.uiState.collectAsStateWithLifecycle()

            val month by monthSelection.month.collectAsStateWithLifecycle()

            Scaffold(
                bottomBar = {
                    NavigationBar {
                        NavigationBarItem(
                            selected = selectedTab == 0,
                            onClick = {selectedTab = 0},
                            icon = {Text("▤")},
                            label = {Text("Resumen")}
                        )
                        NavigationBarItem(
                            selected = selectedTab == 1,
                            onClick = {selectedTab = 1},
                            icon = {Text("▤")},
                            label = {Text("Movimientos")}
                        )
                        NavigationBarItem(
                            selected = selectedTab == 2,
                            onClick = {selectedTab = 2},
                            icon = {Text("▤")},
                            label = {Text("Presupuestos")}
                        )
                        NavigationBarItem(
                            selected = selectedTab == 3,
                            onClick = {selectedTab = 3},
                            icon = {Text("▤")},
                            label = {Text("Metas")}
                        )
                    }

                },
                floatingActionButton = {
                    if(selectedTab != 0){
                        FloatingActionButton(
                            onClick ={
                                when(selectedTab){
                                    1 -> showForm = true
                                    2 -> showBudgetForm = true
                                    3 -> showGoalForm = true
                                }
                            }
                        ){
                            Text("+",
                                style = MaterialTheme.typography.headlineMedium)
                        }
                    }
                },
            ){innerPadding ->
                ScreenContainer(modifier = Modifier.padding(innerPadding)) {
                    when (selectedTab) {

                        0 ->{
                            SummaryScreen(
                                monthLabel = month.toLabel(),
                                summary = summaryState,
                                categoryBars = chartState.items,
                                onPreviousMonth = monthSelection::previous,
                                onNextMonth = monthSelection::next
                            )
                        }

                        1 -> {
                            MonthSelector(
                                label = month.toLabel(),
                                onPrevious = monthSelection::previous,
                                onNext = monthSelection::next,
                            )

                            TransactionList(transactionState.items, modifier = Modifier.weight(1f), onDelete = {id -> deletingTransactionId = id})
                        }
                        2 -> {

                            Text(
                                "Presupuestos",
                                style = MaterialTheme.typography.titleLarge,
                                modifier = Modifier.padding(vertical = 16.dp)
                            )
                            BudgetList(budgetState.items, onDelete = { id -> deletingBudgetId  = id},modifier = Modifier.weight(1f))

                        }
                        3 -> {
                            Text(
                                "Metas",
                                style = MaterialTheme.typography.titleLarge,
                                modifier = Modifier.padding(vertical = 16.dp)
                            )
                            GoalList(goalState.items, onContribute = { id -> contributingGoalId = id },onDelete = {id -> deletingGoalId = id},modifier = Modifier.weight(1f))

                        }

                    }
                }


            }

            if(showForm){
                TransactionFormDialog(
                    state = formState,
                    onAmountChange = formViewModel::onAmountChange,
                    onTypeChange = formViewModel::onTypeChange,
                    onCategoryChange = formViewModel::onCategoryChange,
                    onNoteChange = formViewModel::onNoteChange,
                    onSave = { formViewModel.save {showForm = false} },
                    onDismiss = { showForm = false},
                )
            }

            val goalId = contributingGoalId
            if (goalId != null) {
                val goalName = goalState.items.find { it.id == goalId }?.name ?: ""
                ContributeDialog(
                    goalName = goalName,
                    state = contributeState,
                    onAmountChange = contributeViewModel::onAmountChange,
                    onSave = { contributeViewModel.save(goalId) { contributingGoalId = null } },
                    onDismiss = { contributingGoalId = null },
                )
            }

            if (showBudgetForm) {
                BudgetFormDialog(
                    state = budgetFormState,
                    onLimitChange = budgetFormViewModel::onLimitChange,
                    onCategoryChange = budgetFormViewModel::onCategoryChange,
                    onSave = { budgetFormViewModel.save { showBudgetForm = false } },
                    onDismiss = { showBudgetForm = false },
                )
            }

            if (showGoalForm) {
                GoalFormDialog(
                    state = goalFormState,
                    onNameChange = goalFormViewModel::onNameChange,
                    onTargetChange = goalFormViewModel::onTargetChange,
                    onSave = { goalFormViewModel.save { showGoalForm = false } },
                    onDismiss = { showGoalForm = false },
                )
            }

            val budgetToDelete = deletingBudgetId
            if (budgetToDelete != null) {
                val name = budgetState.items.find { it.id == budgetToDelete }?.categoryName ?: ""
                ConfirmDialog(
                    title = "Borrar presupuesto",
                    message =  "¿Borrar el presupuesto de $name?",
                    onConfirm = {
                        budgetViewModel.delete(budgetToDelete)
                        deletingBudgetId = null
                    },
                    onDismiss = { deletingBudgetId = null },

                    )
            }

            val goalToDelete = deletingGoalId
            if (goalToDelete != null) {
                val name = goalState.items.find { it.id == goalToDelete }?.name ?: ""
                ConfirmDialog(
                    title = "Borrar meta",
                    message = "¿Borrar la meta $name? Se perderá lo ahorrado.",
                    onConfirm = {
                        goalViewModel.delete(goalToDelete)
                        deletingGoalId = null
                    },
                    onDismiss = { deletingGoalId = null },
                )
            }

            val transactionToDelete = deletingTransactionId
            if(transactionToDelete != null){
                val item = transactionState.items.find {
                    it.id == transactionToDelete }
                ConfirmDialog(
                    title = "Borrar movimiento",
                    message = "¿Borrar el movimiento ${item?.title} de ${item?.amount}?",
                    onConfirm = {
                        transactionViewModel.delete(transactionToDelete)
                        deletingTransactionId = null
                    },
                    onDismiss = {deletingTransactionId = null},

                    )
            }
        }
    }
}
