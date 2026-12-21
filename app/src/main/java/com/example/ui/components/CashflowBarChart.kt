package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.DayChartPoint
import com.example.domain.CurrencyFormatter
import com.example.ui.theme.ExpenseRed
import com.example.ui.theme.MintContainerSoft

@Composable
fun CashflowBarChartCard(
    points: List<DayChartPoint>,
    hasActivity: Boolean,
    modifier: Modifier = Modifier
) {
    var selectedDateIso by remember { mutableStateOf<String?>(null) }
    val maxVal = remember(points) {
        points.maxOfOrNull { maxOf(it.income, it.expense) }?.coerceAtLeast(1.0) ?: 1.0
    }
    val selectedPoint = remember(selectedDateIso, points) {
        points.firstOrNull { it.dateIso == selectedDateIso }
    }

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("cashflow_chart_card"),
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Column {
                    Text(
                        text = stringResource(R.string.chart_title),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = stringResource(R.string.chart_subtitle),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                // Legend pills
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ChartLegendDot(
                        label = stringResource(R.string.chart_income_label),
                        color = MaterialTheme.colorScheme.primary
                    )
                    ChartLegendDot(
                        label = stringResource(R.string.chart_expense_label),
                        color = ExpenseRed
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Scale hint
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (hasActivity) "Peak: KSh ${CurrencyFormatter.formatCompact(maxVal)}" else "KSh 0",
                    style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (hasActivity) {
                    Text(
                        text = "Tap a day to inspect",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Pure Compose box-based grouped bar chart (no chart library)
            val chartHeight = 148.dp
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(chartHeight)
            ) {
                // Subtle horizontal reference gridlines
                Column(
                    modifier = Modifier.matchParentSize(),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    repeat(4) {
                        HorizontalDivider(
                            thickness = 1.dp,
                            color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.8f)
                        )
                    }
                }

                Row(
                    modifier = Modifier.matchParentSize(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    points.forEach { day ->
                        val isSelected = selectedDateIso == day.dateIso
                        val targetIncomeRatio = if (hasActivity) {
                            (day.income / maxVal).toFloat().coerceIn(0f, 1f)
                        } else {
                            0f
                        }
                        val targetExpenseRatio = if (hasActivity) {
                            (day.expense / maxVal).toFloat().coerceIn(0f, 1f)
                        } else {
                            0f
                        }

                        val animIncome by animateFloatAsState(
                            targetValue = targetIncomeRatio,
                            animationSpec = tween(durationMillis = 320),
                            label = "income_bar_${day.dateIso}"
                        )
                        val animExpense by animateFloatAsState(
                            targetValue = targetExpenseRatio,
                            animationSpec = tween(durationMillis = 320),
                            label = "expense_bar_${day.dateIso}"
                        )

                        val barBg = if (isSelected) {
                            MintContainerSoft
                        } else {
                            Color.Transparent
                        }

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(10.dp))
                                .background(barBg)
                                .clickable {
                                    selectedDateIso = if (isSelected) null else day.dateIso
                                }
                                .semantics {
                                    contentDescription =
                                        "${day.displayDate}: Income ${CurrencyFormatter.formatKsh(day.income)}, Expense ${CurrencyFormatter.formatKsh(day.expense)}"
                                }
                                .padding(horizontal = 3.dp, vertical = 2.dp),
                            contentAlignment = Alignment.BottomCenter
                        ) {
                            Row(
                                modifier = Modifier.fillMaxHeight(),
                                horizontalArrangement = Arrangement.spacedBy(3.dp),
                                verticalAlignment = Alignment.Bottom
                            ) {
                                // Income bar (Box/div equivalent)
                                Box(
                                    modifier = Modifier
                                        .width(10.dp)
                                        .fillMaxHeight(
                                            if (day.income > 0) animIncome.coerceAtLeast(0.06f) else 0.025f
                                        )
                                        .clip(RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp))
                                        .background(
                                            if (day.income > 0) {
                                                MaterialTheme.colorScheme.primary
                                            } else {
                                                MaterialTheme.colorScheme.outlineVariant
                                            }
                                        )
                                )

                                // Expense bar (Box/div equivalent)
                                Box(
                                    modifier = Modifier
                                        .width(10.dp)
                                        .fillMaxHeight(
                                            if (day.expense > 0) animExpense.coerceAtLeast(0.06f) else 0.025f
                                        )
                                        .clip(RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp))
                                        .background(
                                            if (day.expense > 0) {
                                                ExpenseRed
                                            } else {
                                                MaterialTheme.colorScheme.outlineVariant
                                            }
                                        )
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // X-axis day labels
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                points.forEach { day ->
                    val isSelected = selectedDateIso == day.dateIso
                    Text(
                        text = day.shortDayLabel,
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(6.dp))
                            .clickable {
                                selectedDateIso = if (isSelected) null else day.dateIso
                            }
                            .padding(vertical = 2.dp),
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        overflow = TextOverflow.Clip,
                        style = MaterialTheme.typography.labelSmall.copy(
                            fontWeight = if (day.isToday || isSelected) FontWeight.Bold else FontWeight.Medium
                        ),
                        color = when {
                            isSelected || day.isToday -> MaterialTheme.colorScheme.primary
                            else -> MaterialTheme.colorScheme.onSurfaceVariant
                        }
                    )
                }
            }

            // Selected day detail strip
            AnimatedVisibility(visible = selectedPoint != null) {
                selectedPoint?.let { day ->
                    val net = day.income - day.expense
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 12.dp),
                        shape = RoundedCornerShape(12.dp),
                        color = MintContainerSoft
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (day.isToday) "Today (${day.displayDate})" else day.displayDate,
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Text(
                                    text = "+${CurrencyFormatter.formatCompact(day.income)}",
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontFeatureSettings = "tnum"
                                    ),
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Text(
                                    text = "-${CurrencyFormatter.formatCompact(day.expense)}",
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        fontWeight = FontWeight.Bold,
                                        fontFeatureSettings = "tnum"
                                    ),
                                    color = ExpenseRed
                                )
                                Text(
                                    text = "Net ${CurrencyFormatter.formatCompact(net)}",
                                    style = MaterialTheme.typography.labelMedium.copy(fontFeatureSettings = "tnum"),
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            if (!hasActivity) {
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = stringResource(R.string.chart_empty_hint),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

@Composable
private fun ChartLegendDot(
    label: String,
    color: Color
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(modifier = Modifier.width(5.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
