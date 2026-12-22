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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
import com.janhes.alcaf.ui.theme.AlCafBlue
import com.janhes.alcaf.ui.theme.AlCafOrange
import java.util.Locale

private const val MAX_CAFFEINE_MG = 400.0

@Composable
fun CaffeineScreen(
    drinkStore: DrinkStore,
    nowMillis: Long,
    onAddDrink: () -> Unit,
    modifier: Modifier = Modifier
) {
    val drinks by drinkStore.drinks.collectAsState()
    val profile by drinkStore.userProfile.collectAsState()
    @Suppress("UNUSED_EXPRESSION") drinks; profile

    val totalCaffeine = drinkStore.getTotalCaffeine()
    val activeCaffeine = drinkStore.calculateCurrentCaffeine(nowMillis)
    val todayCount = drinkStore.getTodayDrinks(DrinkType.CAFFEINE).size
    val cleanTimeText = drinkStore.getCleanTimeString(nowMillis)

    val isLandscape = LocalConfiguration.current.orientation == Configuration.ORIENTATION_LANDSCAPE

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 16.dp, vertical = 16.dp)
    ) {
        Text(
            text = stringResource(R.string.caffeine_tracker),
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
                    CaffeineRingSection(totalCaffeine)
                    AddDrinkButton(onAddDrink)
                }
                Column(
                    modifier = Modifier.weight(0.55f),
                    verticalArrangement = Arrangement.spacedBy(24.dp)
                ) {
                    CleanTimeCard(cleanTimeText)
                    TodaySummaryCard(activeCaffeine, todayCount)
                }
            }
        } else {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(24.dp)
            ) {
                CaffeineRingSection(totalCaffeine)
                CleanTimeCard(cleanTimeText)
                AddDrinkButton(onAddDrink)
                TodaySummaryCard(activeCaffeine, todayCount)
            }
        }

        Spacer(modifier = Modifier.height(100.dp))
    }
}

@Composable
private fun CaffeineRingSection(totalCaffeine: Double) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(14.dp),
        modifier = Modifier.padding(top = 8.dp)
    ) {
        ActivityRingView(
            progress = totalCaffeine,
            maxValue = MAX_CAFFEINE_MG,
            color = AlCafOrange,
            size = 156.dp
        )
        Text(
            text = stringResource(R.string.caffeine_mg),
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
private fun CleanTimeCard(cleanTimeText: String) {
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
                text = stringResource(R.string.when_off_caffeine),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = cleanTimeText,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = AlCafBlue,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun TodaySummaryCard(activeCaffeine: Double, todayCount: Int) {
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
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = stringResource(R.string.summary_title),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = String.format(Locale.getDefault(), "%.0f", activeCaffeine),
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Bold,
                            color = AlCafOrange
                        )
                        Text(
                            text = stringResource(R.string.mg_active),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = todayCount.toString(),
                            fontSize = 28.sp,
                            fontWeight = FontWeight.Bold,
                            color = AlCafOrange
                        )
                        Text(
                            text = stringResource(R.string.drinks),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
        Text(
            text = stringResource(R.string.caffeine_disclaimer),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(top = 12.dp, start = 8.dp, end = 8.dp)
        )
    }
}

