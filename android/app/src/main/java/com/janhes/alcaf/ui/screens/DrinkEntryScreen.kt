package com.janhes.alcaf.ui.screens

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.LocalBar
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.janhes.alcaf.R
import com.janhes.alcaf.data.Drink
import com.janhes.alcaf.data.DrinkStore
import com.janhes.alcaf.data.DrinkType
import com.janhes.alcaf.data.PopularDrinkData
import com.janhes.alcaf.data.PopularDrinksService
import kotlinx.coroutines.launch
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DrinkEntryScreen(
    drinkStore: DrinkStore,
    drinksService: PopularDrinksService,
    drinkType: DrinkType,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val allPopularDrinks by drinksService.drinks.collectAsState()
    val popularDrinks = remember(allPopularDrinks, drinkType) {
        allPopularDrinks.filter { it.drinkType == drinkType }
    }

    var selectedTab by remember { mutableIntStateOf(0) }
    var drinkName by remember { mutableStateOf("") }
    var amount by remember { mutableStateOf("") }
    var unit by remember { mutableStateOf("ml") }
    var alcoholPercentage by remember { mutableStateOf("") }
    var caffeineContent by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var unitMenuExpanded by remember { mutableStateOf(false) }

    val units = listOf("ml", "oz", "cl", "fl oz")
    val tabs = listOf(stringResource(R.string.popular), stringResource(R.string.custom))
    val titleType = stringResource(
        if (drinkType == DrinkType.ALCOHOL) R.string.alcohol else R.string.caffeine
    )

    LaunchedEffect(Unit) {
        drinksService.refreshIfNeeded()
    }

    fun addPopularDrink(popularDrink: PopularDrinkData) {
        val drink = Drink(
            type = popularDrink.drinkType,
            name = popularDrink.name,
            amount = popularDrink.volume,
            unit = "ml",
            alcoholPercentage = popularDrink.alcoholPercentage,
            caffeineContent = popularDrink.caffeineContent
        )
        val err = drinkStore.addDrink(drink)
        if (err != null) {
            errorMessage = err
        } else {
            onDismiss()
        }
    }

    fun addCustomDrink() {
        val amountValue = amount.replace(",", ".").toDoubleOrNull()
        if (amountValue == null) {
            errorMessage = context.getString(R.string.please_enter_valid_amount)
            return
        }
        val drink = if (drinkType == DrinkType.ALCOHOL) {
            Drink(
                type = DrinkType.ALCOHOL,
                name = drinkName.trim(),
                amount = amountValue,
                unit = unit,
                alcoholPercentage = alcoholPercentage.replace(",", ".").toDoubleOrNull() ?: 0.0
            )
        } else {
            Drink(
                type = DrinkType.CAFFEINE,
                name = drinkName.trim(),
                amount = amountValue,
                unit = unit,
                caffeineContent = caffeineContent.replace(",", ".").toDoubleOrNull() ?: 0.0
            )
        }
        val err = drinkStore.addDrink(drink)
        if (err != null) {
            errorMessage = err
        } else {
            onDismiss()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("${stringResource(R.string.add)} $titleType") },
                navigationIcon = {
                    TextButton(onClick = onDismiss) {
                        Text(stringResource(R.string.cancel))
                    }
                },
                actions = {
                    if (selectedTab == 0 && popularDrinks.isNotEmpty()) {
                        IconButton(onClick = { scope.launch { drinksService.forceRefresh() } }) {
                            Icon(Icons.Default.Refresh, contentDescription = "Refresh")
                        }
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (popularDrinks.isNotEmpty()) {
                SingleChoiceSegmentedButtonRow(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 10.dp)
                ) {
                    tabs.forEachIndexed { index, label ->
                        SegmentedButton(
                            shape = SegmentedButtonDefaults.itemShape(index, tabs.size),
                            onClick = { selectedTab = index },
                            selected = selectedTab == index
                        ) {
                            Text(label)
                        }
                    }
                }
            }

            if (selectedTab == 1 || popularDrinks.isEmpty()) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        text = stringResource(R.string.drink_details),
                        style = MaterialTheme.typography.titleMedium
                    )
                    OutlinedTextField(
                        value = drinkName,
                        onValueChange = { drinkName = it },
                        label = { Text(stringResource(R.string.drink_name)) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedTextField(
                            value = amount,
                            onValueChange = { amount = it },
                            label = { Text(stringResource(R.string.amount)) },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        ExposedDropdownMenuBox(
                            expanded = unitMenuExpanded,
                            onExpandedChange = { unitMenuExpanded = !unitMenuExpanded },
                            modifier = Modifier.weight(0.6f)
                        ) {
                            OutlinedTextField(
                                value = unit,
                                onValueChange = {},
                                readOnly = true,
                                label = { Text(stringResource(R.string.unit)) },
                                trailingIcon = {
                                    ExposedDropdownMenuDefaults.TrailingIcon(expanded = unitMenuExpanded)
                                },
                                modifier = Modifier.menuAnchor()
                            )
                            ExposedDropdownMenu(
                                expanded = unitMenuExpanded,
                                onDismissRequest = { unitMenuExpanded = false }
                            ) {
                                units.forEach { option ->
                                    DropdownMenuItem(
                                        text = { Text(option) },
                                        onClick = {
                                            unit = option
                                            unitMenuExpanded = false
                                        }
                                    )
                                }
                            }
                        }
                    }

                    if (drinkType == DrinkType.ALCOHOL) {
                        Text(
                            text = stringResource(R.string.alcohol_content),
                            style = MaterialTheme.typography.titleMedium
                        )
                        OutlinedTextField(
                            value = alcoholPercentage,
                            onValueChange = { alcoholPercentage = it },
                            label = { Text(stringResource(R.string.alcohol_percent)) },
                            suffix = { Text("%") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        val sliderVal = (alcoholPercentage.replace(",", ".").toFloatOrNull() ?: 0f)
                            .coerceIn(0f, 100f)
                        Column {
                            Text(
                                text = stringResource(R.string.total_drink_strength),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Slider(
                                value = sliderVal,
                                onValueChange = { newVal ->
                                    val rounded = (newVal * 10f).roundToInt() / 10f
                                    alcoholPercentage = if (rounded == 0f) ""
                                    else if (rounded % 1f == 0f) rounded.toInt().toString()
                                    else String.format(Locale.US, "%.1f", rounded)
                                },
                                valueRange = 0f..100f
                            )
                        }
                    } else {
                        Text(
                            text = stringResource(R.string.caffeine_content),
                            style = MaterialTheme.typography.titleMedium
                        )
                        OutlinedTextField(
                            value = caffeineContent,
                            onValueChange = { caffeineContent = it },
                            label = { Text(stringResource(R.string.caffeine)) },
                            suffix = { Text("mg") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            modifier = Modifier.fillMaxWidth()
                        )
                        val coffeeGrams = ((caffeineContent.replace(",", ".").toFloatOrNull() ?: 0f) / 8f)
                            .coerceIn(0f, 50f)
                        Column {
                            Text(
                                text = "${stringResource(R.string.coffee_in_grams)}: ${String.format(Locale.getDefault(), "%.1f", coffeeGrams)}g",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Slider(
                                value = coffeeGrams,
                                onValueChange = { newGrams ->
                                    val g = newGrams.roundToInt()
                                    caffeineContent = if (g == 0) "" else (g * 8).toString()
                                },
                                valueRange = 0f..50f
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Button(
                        onClick = { addCustomDrink() },
                        enabled = drinkName.isNotBlank() && amount.isNotBlank(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp),
                        shape = RoundedCornerShape(16.dp)
                    ) {
                        Text(stringResource(R.string.add_drink))
                    }
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(3),
                    contentPadding = PaddingValues(12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(popularDrinks, key = { it.id }) { drinkData ->
                        PopularDrinkTile(
                            drink = drinkData,
                            onSelect = { addPopularDrink(it) }
                        )
                    }
                }
            }
        }
    }

    errorMessage?.let { msg ->
        AlertDialog(
            onDismissRequest = { errorMessage = null },
            title = { Text(stringResource(R.string.validation_error)) },
            text = { Text(msg) },
            confirmButton = {
                TextButton(onClick = { errorMessage = null }) {
                    Text(stringResource(R.string.ok))
                }
            }
        )
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun PopularDrinkTile(
    drink: PopularDrinkData,
    onSelect: (PopularDrinkData) -> Unit
) {
    val context = LocalContext.current
    val defaultText = stringResource(R.string.default_label)
    var showMenu by remember { mutableStateOf(false) }

    val drawableId = remember(drink.imageName) {
        val cleanName = drink.imageName.lowercase(Locale.ROOT)
        context.resources.getIdentifier(cleanName, "drawable", context.packageName)
    }

    Box {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .height(142.dp)
                .clip(RoundedCornerShape(12.dp))
                .combinedClickable(
                    onClick = { onSelect(drink) },
                    onLongClick = {
                        if (drink.isCaffeineSelectable || drink.isSizeSelectable) {
                            showMenu = true
                        }
                    }
                ),
            color = MaterialTheme.colorScheme.surfaceVariant,
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(6.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                if (drawableId != 0) {
                    Image(
                        painter = painterResource(drawableId),
                        contentDescription = drink.name,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(76.dp)
                            .clip(RoundedCornerShape(8.dp))
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .size(76.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(MaterialTheme.colorScheme.surface),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.LocalBar,
                            contentDescription = drink.name
                        )
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = drink.name,
                    style = MaterialTheme.typography.bodySmall,
                    textAlign = TextAlign.Center,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        DropdownMenu(
            expanded = showMenu,
            onDismissRequest = { showMenu = false }
        ) {
            if (drink.isCaffeineSelectable) {
                val defaultCaf = drink.caffeineContent ?: 0.0
                drink.selectableCaffeineOptions.forEach { mg ->
                    val label = if (abs(mg - defaultCaf) < 0.001) {
                        "${mg.roundToInt()} mg $defaultText"
                    } else {
                        "${mg.roundToInt()} mg"
                    }
                    DropdownMenuItem(
                        text = { Text(label) },
                        onClick = {
                            showMenu = false
                            onSelect(drink.adjustedDrinkForCaffeine(mg))
                        }
                    )
                }
            } else if (drink.isSizeSelectable) {
                drink.selectableVolumeOptions.forEach { vol ->
                    val label = if (abs(vol - drink.volume) < 0.001) {
                        "${vol.roundToInt()} ml $defaultText"
                    } else {
                        "${vol.roundToInt()} ml"
                    }
                    DropdownMenuItem(
                        text = { Text(label) },
                        onClick = {
                            showMenu = false
                            onSelect(drink.adjustedDrink(vol))
                        }
                    )
                }
            }
        }
    }
}

