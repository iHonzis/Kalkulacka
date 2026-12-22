package com.janhes.alcaf.ui.screens

import android.content.res.Configuration
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.janhes.alcaf.R
import com.janhes.alcaf.data.DrinkStore
import com.janhes.alcaf.data.DrinkType
import com.janhes.alcaf.ui.components.ActivityRingView
import com.janhes.alcaf.ui.theme.AlCafGreen
import com.janhes.alcaf.ui.theme.AlCafOrange
import com.janhes.alcaf.ui.theme.AlCafRed
import com.janhes.alcaf.ui.theme.AlCafYellow
import java.util.Locale

private const val MAX_STANDARD_DRINKS = 4.0

@Composable
fun AlcoholScreen(
    drinkStore: DrinkStore,
    nowMillis: Long,
    onAddDrink: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Subscribe to state flows so UI recomputes on changes
    val drinks by drinkStore.drinks.collectAsState()
    val profile by drinkStore.userProfile.collectAsState()
    @Suppress("UNUSED_EXPRESSION") drinks; profile

    val totalStandardDrinks = drinkStore.getTotalStandardDrinks(nowMillis)
    val currentBac = drinkStore.calculateCurrentBAC(nowMillis)
    val todayCount = drinkStore.getTodayDrinks(DrinkType.ALCOHOL).size
    val soberTimeText = drinkStore.getSoberTimeString(nowMillis)

    val isLandscape = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 16.dp)
    ) {
        Text(
            text = stringResource(R.string.alcohol_tracker),
            style = MaterialTheme.typography.headlineLarge,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(top = 8.dp, bottom = 20.dp)
        )

        if (isLandscape) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(24.dp),
                verticalAlignment = Alignment.Top
            ) {
                Column(
                    modifier = Modifier.weight(0.45f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(24.dp)
                ) {
                    AlcoholRingSection(totalStandardDrinks)
                    AddDrinkButton(onAddDrink)
                }
                Column(
                    modifier = Modifier.weight(0.55f),
                    verticalArrangement = Arrangement.spacedBy(24.dp)
                ) {
                    BacDisplayCard(currentBac, todayCount)
                    SoberTimeCard(soberTimeText)
                }
            }
        } else {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                AlcoholRingSection(totalStandardDrinks)
                BacDisplayCard(currentBac, todayCount)
                AddDrinkButton(onAddDrink)
                SoberTimeCard(soberTimeText)
            }
        }

        Spacer(modifier = Modifier.height(100.dp))
    }
}

@Composable
private fun AlcoholRingSection(totalStandardDrinks: Double) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier.padding(top = 8.dp)
    ) {
        ActivityRingView(
            progress = totalStandardDrinks,
            maxValue = MAX_STANDARD_DRINKS,
            color = ringColor(totalStandardDrinks),
            size = 156.dp
        )
        Text(
            text = stringResource(R.string.standard_drinks),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
private fun BacDisplayCard(bac: Double, todayCount: Int) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(28.dp),
        color = MaterialTheme.colorScheme.surfaceVariant,
        tonalElevation = 2.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 20.dp, horizontal = 16.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = stringResource(R.string.bac),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = String.format(Locale.getDefault(), "%.2f", bac),
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold,
                    color = bacColor(bac)
                )
                Text(
                    text = "‰",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = stringResource(R.string.drinks),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = todayCount.toString(),
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold,
                    color = AlCafRed
                )
                Text(
                    text = stringResource(R.string.today),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
fun AddDrinkButton(onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(58.dp),
        shape = RoundedCornerShape(28.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = AlCafRed,
            contentColor = Color.White
        )
    ) {
        Icon(
            imageVector = Icons.Default.AddCircle,
            contentDescription = null,
            modifier = Modifier.size(22.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = stringResource(R.string.add_drink),
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
private fun SoberTimeCard(soberTimeText: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(28.dp),
            color = MaterialTheme.colorScheme.surfaceVariant,
            tonalElevation = 2.dp
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 18.dp, horizontal = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = stringResource(R.string.when_off_alcohol),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = soberTimeText,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color = AlCafGreen,
                    textAlign = TextAlign.Center
                )
            }
        }
        Text(
            text = stringResource(R.string.alc_disclaimer),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 12.dp, start = 8.dp, end = 8.dp)
        )
    }
}

private fun ringColor(drinks: Double): Color {
    val pct = drinks / MAX_STANDARD_DRINKS
    return when {
        pct < 0.5 -> AlCafGreen
        pct < 0.8 -> AlCafYellow
        else -> AlCafRed
    }
}

private fun bacColor(bac: Double): Color = when {
    bac < 0.2 -> AlCafGreen
    bac < 0.5 -> AlCafYellow
    bac < 0.8 -> AlCafOrange
    else -> AlCafRed
}

