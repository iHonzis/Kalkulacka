package com.janhes.alcaf.ui.screens

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.LocalCafe
import androidx.compose.material.icons.filled.WineBar
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.janhes.alcaf.R
import com.janhes.alcaf.data.Drink
import com.janhes.alcaf.data.DrinkStore
import com.janhes.alcaf.data.DrinkType
import com.janhes.alcaf.ui.theme.AlCafOrange
import com.janhes.alcaf.ui.theme.AlCafRed
import java.text.DateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun DrinkHistoryScreen(
    drinkStore: DrinkStore,
    drinkType: DrinkType,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val allDrinks by drinkStore.drinks.collectAsState()
    val drinks = remember(allDrinks, drinkType) {
        allDrinks.filter { it.type == drinkType }
    }

    var showDeleteAllDialog by remember { mutableStateOf(false) }

    val groupedByDay = remember(drinks) {
        drinks.groupBy { drink ->
            Calendar.getInstance().apply {
                timeInMillis = drink.timestampMillis
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }.timeInMillis
        }.toSortedMap(compareByDescending { it })
    }

    val dateFormatter = remember { DateFormat.getDateInstance(DateFormat.MEDIUM) }
    val timeFormatter = remember { DateFormat.getTimeInstance(DateFormat.SHORT) }

    fun openDateTimePicker(drink: Drink) {
        val cal = Calendar.getInstance().apply { timeInMillis = drink.timestampMillis }
        DatePickerDialog(
            context,
            { _, year, month, dayOfMonth ->
                TimePickerDialog(
                    context,
                    { _, hourOfDay, minute ->
                        val updated = Calendar.getInstance().apply {
                            set(year, month, dayOfMonth, hourOfDay, minute, 0)
                            set(Calendar.MILLISECOND, 0)
                        }
                        drinkStore.updateDrinkTimestamp(drink, updated.timeInMillis)
                    },
                    cal.get(Calendar.HOUR_OF_DAY),
                    cal.get(Calendar.MINUTE),
                    true
                ).show()
            },
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH),
            cal.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        stringResource(
                            if (drinkType == DrinkType.ALCOHOL) R.string.history_alcohol
                            else R.string.history_caffeine
                        )
                    )
                },
                navigationIcon = {
                    TextButton(onClick = onDismiss) {
                        Text(stringResource(R.string.cancel))
                    }
                }
            )
        }
    ) { innerPadding ->
        if (drinks.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = stringResource(
                        if (drinkType == DrinkType.ALCOHOL) R.string.no_drinks_alcohol
                        else R.string.no_drinks_caffeine
                    ),
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    fontStyle = FontStyle.Italic
                )
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                groupedByDay.forEach { (dayMillis, dayDrinks) ->
                    item(key = "header_$dayMillis") {
                        Text(
                            text = dateFormatter.format(Date(dayMillis)),
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 16.dp, vertical = 10.dp)
                        )
                    }

                    val sortedDrinks = dayDrinks.sortedByDescending { it.timestampMillis }
                    items(sortedDrinks, key = { it.id }) { drink ->
                        var expanded by remember { mutableStateOf(false) }
                        Box {
                            DrinkHistoryRow(
                                drink = drink,
                                timeText = timeFormatter.format(Date(drink.timestampMillis)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .combinedClickable(
                                        onClick = { expanded = true },
                                        onLongClick = { expanded = true }
                                    )
                            )
                            DropdownMenu(
                                expanded = expanded,
                                onDismissRequest = { expanded = false }
                            ) {
                                DropdownMenuItem(
                                    text = { Text(stringResource(R.string.duplicate)) },
                                    leadingIcon = { Icon(Icons.Default.ContentCopy, null) },
                                    onClick = {
                                        expanded = false
                                        drinkStore.duplicateDrink(drink)
                                    }
                                )
                                DropdownMenuItem(
                                    text = { Text(stringResource(R.string.edit_time)) },
                                    leadingIcon = { Icon(Icons.Default.AccessTime, null) },
                                    onClick = {
                                        expanded = false
                                        openDateTimePicker(drink)
                                    }
                                )
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            stringResource(R.string.delete),
                                            color = AlCafRed
                                        )
                                    },
                                    leadingIcon = {
                                        Icon(Icons.Default.Delete, null, tint = AlCafRed)
                                    },
                                    onClick = {
                                        expanded = false
                                        drinkStore.removeDrink(drink)
                                    }
                                )
                            }
                        }
                        HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp))
                    }
                }

                item(key = "delete_all") {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 20.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        TextButton(onClick = { showDeleteAllDialog = true }) {
                            Text(
                                text = stringResource(R.string.delete_all_drinks),
                                color = AlCafRed
                            )
                        }
                    }
                }
            }
        }
    }

    if (showDeleteAllDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteAllDialog = false },
            title = { Text(stringResource(R.string.are_you_sure)) },
            text = {
                Text(
                    stringResource(
                        R.string.delete_all_message,
                        drinks.size,
                        drinkType.rawValue.lowercase(Locale.getDefault())
                    )
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        drinkStore.removeAllDrinks(drinkType)
                        showDeleteAllDialog = false
                    }
                ) {
                    Text(stringResource(R.string.delete_all), color = AlCafRed)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteAllDialog = false }) {
                    Text(stringResource(R.string.cancel))
                }
            }
        )
    }
}

@Composable
private fun DrinkHistoryRow(
    drink: Drink,
    timeText: String,
    modifier: Modifier = Modifier
) {
    val accent = if (drink.type == DrinkType.ALCOHOL) AlCafRed else AlCafOrange
    Row(
        modifier = modifier.padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = if (drink.type == DrinkType.ALCOHOL) Icons.Default.WineBar else Icons.Default.LocalCafe,
            contentDescription = null,
            tint = accent
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
            Text(
                text = drink.name,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Medium
            )
            val details = buildString {
                append("${String.format(Locale.getDefault(), "%.1f", drink.amount)} ${drink.unit}")
                if (drink.type == DrinkType.ALCOHOL && drink.alcoholPercentage != null) {
                    append(" • ${String.format(Locale.getDefault(), "%.1f", drink.alcoholPercentage)}%")
                } else if (drink.type == DrinkType.CAFFEINE && drink.caffeineContent != null) {
                    append(" • ${String.format(Locale.getDefault(), "%.0f", drink.caffeineContent)}mg")
                }
            }
            Text(
                text = details,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Column(horizontalAlignment = Alignment.End, verticalArrangement = Arrangement.spacedBy(2.dp)) {
            val badge = if (drink.type == DrinkType.ALCOHOL) {
                "${String.format(Locale.getDefault(), "%.1f", drink.standardDrinks)} std"
            } else {
                "${String.format(Locale.getDefault(), "%.0f", drink.caffeineContent ?: 0.0)}mg"
            }
            Text(text = badge, style = MaterialTheme.typography.bodySmall, color = accent)
            Text(
                text = timeText,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

