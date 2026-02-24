package com.ramppay.lite.ui.budget.detail

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.ramppay.lite.domain.model.BudgetWithTransactions
import com.ramppay.lite.ui.util.formatCurrency
import com.ramppay.lite.ui.util.formatDate

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BudgetDetailScreen(
    viewModel: BudgetDetailViewModel,
    onBack: () -> Unit,
    showMessage: (String) -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var showAddSheet by remember { mutableStateOf(false) }
    var showEditDialog by remember { mutableStateOf(false) }

    LaunchedEffect(viewModel) {
        viewModel.events.collect { event ->
            when (event) {
                is BudgetDetailUiEvent.ShowMessage -> showMessage(event.message)
            }
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Budget Detail") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                actions = {
                    IconButton(onClick = { showEditDialog = true }) {
                        Icon(Icons.Default.Edit, contentDescription = "Edit")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = { showAddSheet = true }) {
                Icon(Icons.Default.Add, contentDescription = "Add transaction")
            }
        }
    ) { padding ->
        when {
            state.isLoading -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                    verticalArrangement = Arrangement.Center
                ) {
                    Text("Loading...", modifier = Modifier.padding(16.dp))
                }
            }
            state.data == null -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(padding),
                    verticalArrangement = Arrangement.Center
                ) {
                    Text("Budget not found", modifier = Modifier.padding(16.dp))
                }
            }
            else -> {
                DetailContent(
                    data = state.data!!,
                    modifier = Modifier.padding(padding)
                )
            }
        }
    }

    if (showAddSheet) {
        AddTransactionSheet(
            onDismiss = { showAddSheet = false },
            onAdd = { amount, merchant, category, date, note ->
                showAddSheet = false
                viewModel.addTransaction(amount, merchant, category, date, note)
            }
        )
    }

    if (showEditDialog && state.data != null) {
        EditBudgetDialog(
            initialName = state.data!!.budget.name,
            initialLimit = state.data!!.budget.totalLimit,
            onDismiss = { showEditDialog = false },
            onSave = { name, limit ->
                showEditDialog = false
                viewModel.updateBudget(name, limit)
            }
        )
    }
}

@Composable
private fun DetailContent(data: BudgetWithTransactions, modifier: Modifier = Modifier) {
    val budget = data.budget
    val progress = if (budget.totalLimit <= 0) 1f else (budget.spentAmount / budget.totalLimit).coerceIn(0.0, 1.0).toFloat()

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(12.dp)
    ) {
        item {
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Limit: ${formatCurrency(budget.totalLimit)}")
                    Text("Spent: ${formatCurrency(budget.spentAmount)}")
                    Text("Remaining: ${formatCurrency(budget.remainingAmount)}")
                    Text("Status: ${budget.status.name}")
                    LinearProgressIndicator(
                        progress = { progress },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 12.dp)
                    )
                }
            }
            Text(
                text = "Recent transactions",
                modifier = Modifier.padding(top = 16.dp, bottom = 8.dp)
            )
        }
        items(data.transactions, key = { it.id }) { tx ->
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 8.dp)
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text("${tx.merchant} - ${formatCurrency(tx.amount)}")
                    Text("Category: ${tx.category}")
                    Text("Date: ${formatDate(tx.createdAt)}")
                    tx.note?.let { Text("Note: $it") }
                }
            }
        }
    }
}

@Composable
private fun EditBudgetDialog(
    initialName: String,
    initialLimit: Double,
    onDismiss: () -> Unit,
    onSave: (String, Double) -> Unit
) {
    var name by remember { mutableStateOf(initialName) }
    var limitText by remember { mutableStateOf(initialLimit.toString()) }

    androidx.compose.material3.AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Edit Budget") },
        text = {
            Column {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Name") })
                OutlinedTextField(
                    value = limitText,
                    onValueChange = { limitText = it },
                    label = { Text("Total limit") },
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
        },
        confirmButton = {
            TextButton(onClick = { onSave(name, limitText.toDoubleOrNull() ?: -1.0) }) {
                Text("Save")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
