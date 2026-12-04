package com.example.finanseapp.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.finanseapp.util.CategorySum
import com.example.finanseapp.util.DateUtils
import com.example.finanseapp.util.Formatters
import com.example.finanseapp.util.MonthSummary

@Composable
fun PieChart(data: List<CategorySum>, modifier: Modifier = Modifier) {
    val total = data.sumOf { it.amount }
    val description = "Wykres kołowy wydatków. " +
        data.joinToString(", ") { it.name + " " + Formatters.money(it.amount) }

    Canvas(modifier = modifier.semantics { contentDescription = description }) {
        if (total > 0) {
            val diameter = size.minDimension
            val topLeft = Offset((size.width - diameter) / 2f, (size.height - diameter) / 2f)
            var startAngle = -90f
            data.forEach { item ->
                val sweep = (item.amount / total * 360.0).toFloat()
                drawArc(
                    color = Color(item.color),
                    startAngle = startAngle,
                    sweepAngle = sweep,
                    useCenter = true,
                    topLeft = topLeft,
                    size = Size(diameter, diameter)
                )
                startAngle += sweep
            }
        }
    }
}

@Composable
fun BarChart(data: List<MonthSummary>, modifier: Modifier = Modifier) {
    val incomeColor = MaterialTheme.colorScheme.primary
    val expenseColor = MaterialTheme.colorScheme.error
    val maxValue = data.maxOfOrNull { maxOf(it.income, it.expense) } ?: 0.0
    val description = "Wykres słupkowy przychodów i wydatków. " +
        data.joinToString(", ") {
            DateUtils.monthLabel(it.month) + ": przychody " + Formatters.money(it.income) +
                ", wydatki " + Formatters.money(it.expense)
        }

    Column(modifier = modifier) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(160.dp)
                .semantics { contentDescription = description }
        ) {
            if (maxValue > 0 && data.isNotEmpty()) {
                val groupWidth = size.width / data.size
                val barWidth = groupWidth * 0.3f
                data.forEachIndexed { index, item ->
                    val groupStart = index * groupWidth
                    val incomeHeight = (item.income / maxValue).toFloat() * size.height
                    val expenseHeight = (item.expense / maxValue).toFloat() * size.height
                    drawRect(
                        color = incomeColor,
                        topLeft = Offset(groupStart + groupWidth * 0.15f, size.height - incomeHeight),
                        size = Size(barWidth, incomeHeight)
                    )
                    drawRect(
                        color = expenseColor,
                        topLeft = Offset(groupStart + groupWidth * 0.55f, size.height - expenseHeight),
                        size = Size(barWidth, expenseHeight)
                    )
                }
            }
        }
        Row(modifier = Modifier.fillMaxWidth()) {
            data.forEach { item ->
                Text(
                    text = DateUtils.shortMonthLabel(item.month),
                    style = MaterialTheme.typography.labelSmall,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}
