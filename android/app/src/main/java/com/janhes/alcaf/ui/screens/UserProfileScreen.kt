package com.janhes.alcaf.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.janhes.alcaf.R
import com.janhes.alcaf.data.DrinkStore
import com.janhes.alcaf.data.Gender
import com.janhes.alcaf.data.UserProfile
import com.janhes.alcaf.ui.theme.AlCafBlue
import com.janhes.alcaf.ui.theme.AlCafGreen
import com.janhes.alcaf.ui.theme.AlCafOrange
import com.janhes.alcaf.ui.theme.AlCafRed
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UserProfileScreen(
    drinkStore: DrinkStore,
    onDismiss: () -> Unit,
    onOpenTutorial: () -> Unit,
    onOpenAbout: () -> Unit
) {
    val context = LocalContext.current
    val currentProfile by drinkStore.userProfile.collectAsState()

    var age by remember(currentProfile) { mutableIntStateOf(currentProfile.age) }
    var gender by remember(currentProfile) { mutableStateOf(currentProfile.gender) }
    var weight by remember(currentProfile) {
        mutableStateOf(String.format(Locale.US, "%.1f", currentProfile.weight))
    }
    var height by remember(currentProfile) {
        mutableStateOf(String.format(Locale.US, "%.1f", currentProfile.height))
    }

    var ageExpanded by remember { mutableStateOf(false) }
    var genderExpanded by remember { mutableStateOf(false) }

    val parsedWeight = weight.replace(",", ".").toDoubleOrNull()
    val parsedHeight = height.replace(",", ".").toDoubleOrNull()
    val bmi = if (parsedWeight != null && parsedHeight != null && parsedHeight > 0) {
        val hm = parsedHeight / 100.0
        parsedWeight / (hm * hm)
    } else null

    val canSave = parsedHeight != null && parsedHeight > 0 && parsedHeight < 300 &&
        (parsedWeight ?: 0.0) > 0

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.my_profile)) },
                navigationIcon = {
                    TextButton(onClick = onDismiss) {
                        Text(stringResource(R.string.cancel))
                    }
                },
                actions = {
                    TextButton(
                        enabled = canSave,
                        onClick = {
                            val finalHeight = parsedHeight ?: return@TextButton
                            val finalWeight = if (parsedWeight != null && parsedWeight > 0 && parsedWeight < 500) {
                                parsedWeight
                            } else 70.0
                            drinkStore.updateUserProfile(
                                UserProfile(
                                    age = age.coerceIn(16, 122),
                                    gender = gender,
                                    weight = finalWeight,
                                    height = finalHeight
                                )
                            )
                            onDismiss()
                        }
                    ) {
                        Text(stringResource(R.string.save))
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = stringResource(R.string.personal_information),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )

            ExposedDropdownMenuBox(
                expanded = ageExpanded,
                onExpandedChange = { ageExpanded = !ageExpanded }
            ) {
                OutlinedTextField(
                    value = "$age ${stringResource(R.string.years)}",
                    onValueChange = {},
                    readOnly = true,
                    label = { Text(stringResource(R.string.age)) },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = ageExpanded) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor()
                )
                ExposedDropdownMenu(
                    expanded = ageExpanded,
                    onDismissRequest = { ageExpanded = false }
                ) {
                    (16..122).forEach { ageValue ->
                        DropdownMenuItem(
                            text = { Text("$ageValue ${stringResource(R.string.years)}") },
                            onClick = {
                                age = ageValue
                                ageExpanded = false
                            }
                        )
                    }
                }
            }

            ExposedDropdownMenuBox(
                expanded = genderExpanded,
                onExpandedChange = { genderExpanded = !genderExpanded }
            ) {
                OutlinedTextField(
                    value = stringResource(
                        if (gender == Gender.MALE) R.string.male else R.string.female
                    ),
                    onValueChange = {},
                    readOnly = true,
                    label = { Text(stringResource(R.string.gender)) },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = genderExpanded) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor()
                )
                ExposedDropdownMenu(
                    expanded = genderExpanded,
                    onDismissRequest = { genderExpanded = false }
                ) {
                    Gender.entries.forEach { g ->
                        DropdownMenuItem(
                            text = {
                                Text(stringResource(if (g == Gender.MALE) R.string.male else R.string.female))
                            },
                            onClick = {
                                gender = g
                                genderExpanded = false
                            }
                        )
                    }
                }
            }

            Text(
                text = stringResource(R.string.physical_measurements),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )

            OutlinedTextField(
                value = weight,
                onValueChange = { weight = it },
                label = { Text(stringResource(R.string.weight)) },
                suffix = { Text("kg") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = height,
                onValueChange = { height = it },
                label = { Text(stringResource(R.string.height)) },
                suffix = { Text("cm") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            if (bmi != null && bmi.isFinite()) {
                val (categoryRes, color) = when {
                    bmi < 18.5 -> R.string.underweight to AlCafOrange
                    bmi < 25.0 -> R.string.normal to AlCafGreen
                    bmi < 30.0 -> R.string.overweight to AlCafOrange
                    else -> R.string.obese to AlCafRed
                }

                Text(
                    text = stringResource(R.string.health_information),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(stringResource(R.string.bmi))
                    Text(
                        text = String.format(Locale.getDefault(), "%.1f", bmi),
                        color = color,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(stringResource(R.string.bmi_category))
                    Text(
                        text = stringResource(categoryRes),
                        color = color,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            HorizontalDivider()

            Column(modifier = Modifier.fillMaxWidth()) {
                TextButton(
                    onClick = {
                        val intent = Intent(Intent.ACTION_SENDTO).apply {
                            data = Uri.parse("mailto:hesja1@uhk.cz?subject=${Uri.encode("AlCaf feedback")}")
                        }
                        runCatching { context.startActivity(intent) }
                    }
                ) {
                    Text(stringResource(R.string.report_feedback), color = AlCafBlue)
                }
                TextButton(onClick = onOpenTutorial) {
                    Text(stringResource(R.string.tutorial), color = AlCafBlue)
                }
                TextButton(onClick = onOpenAbout) {
                    Text(stringResource(R.string.about), color = AlCafBlue)
                }
            }
        }
    }
}

