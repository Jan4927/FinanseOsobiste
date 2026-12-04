package com.example.finanseapp.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.example.finanseapp.ui.components.BarChart
import com.example.finanseapp.ui.components.ColorDot
import com.example.finanseapp.ui.components.EmptyState
import com.example.finanseapp.ui.components.MonthSelector
import com.example.finanseapp.ui.components.PieChart
import com.example.finanseapp.ui.components.SummaryRow
import com.example.finanseapp.util.Formatters
import com.example.finanseapp.viewmodel.ReportsViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportsScreen(viewModel: ReportsViewModel) {
    val state by viewModel.state.collectAsState()
    val totalExpense = state.categorySums.sumOf { it.amount }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Raporty") }) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(start = 16.dp, end = 16.dp, bottom = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            MonthSelector(
                monthKey = state.month,
                onPrevious = { viewModel.previousMonth() },
                onNext = { viewModel.nextMonth() }
            )

            Card(modifier = Modifier.fillMaxWidth()) {
                SummaryRow(
                    income = state.income,
                    expense = state.expense,
                    modifier = Modifier.padding(16.dp)
                )
            }

            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Wydatki według kategorii", style = MaterialTheme.typography.titleMedium)
                    if (state.categorySums.isEmpty()) {
                        EmptyState("Brak wydatków w tym miesiącu")
                    } else {
                        PieChart(
                            data = state.categorySums,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(200.dp)
                                .padding(vertical = 12.dp)
                        )
                        state.categorySums.forEach { item ->
                            val percent = if (totalExpense > 0) (item.amount / totalExpense * 100).toInt() else 0
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                ColorDot(color = item.color)
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(item.name, modifier = Modifier.weight(1f))
                                Text(Formatters.money(item.amount) + " ($percent%)")
                            }
                        }
                    }
                }
            }

            Card(modifier = Modifier.fillMaxWidth()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("Ostatnie 6 miesięcy", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(12.dp))
                    BarChart(data = state.monthSummaries, modifier = Modifier.fillMaxWidth())
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        LegendSquare(MaterialTheme.colorScheme.primary)
                        Text(" Przychody   ")
                        LegendSquare(MaterialTheme.colorScheme.error)
                        Text(" Wydatki")
                    }
                }
            }
        }
    }
}

@Composable
private fun LegendSquare(color: Color) {
    Surface(color = color, modifier = Modifier.size(12.dp)) { }
}
