package com.janhes.alcaf.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.janhes.alcaf.R
import com.janhes.alcaf.ui.theme.AlCafBlue

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AboutScreen(onDismiss: () -> Unit) {
    val context = LocalContext.current

    fun openUrl(url: String) {
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
        runCatching { context.startActivity(intent) }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.about)) },
                actions = {
                    TextButton(onClick = onDismiss) {
                        Text(stringResource(R.string.cancel))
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
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // Alcohol section
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceVariant
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = stringResource(R.string.alcohol),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(stringResource(R.string.about_alcohol_desc))
                    Text(
                        text = stringResource(R.string.calculation),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = stringResource(R.string.bac_formula),
                        style = MaterialTheme.typography.bodySmall,
                        fontStyle = FontStyle.Italic
                    )
                    Text(
                        text = stringResource(R.string.where),
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(stringResource(R.string.bac_where_volume), style = MaterialTheme.typography.bodySmall)
                    Text(stringResource(R.string.bac_where_percent), style = MaterialTheme.typography.bodySmall)
                    Text(stringResource(R.string.bac_where_density), style = MaterialTheme.typography.bodySmall)
                    Text(stringResource(R.string.bac_where_weight), style = MaterialTheme.typography.bodySmall)
                    Text(stringResource(R.string.bac_where_constant), style = MaterialTheme.typography.bodySmall)

                    Text(
                        text = stringResource(R.string.sources),
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold
                    )
                    SourceLinkRow(
                        label = "Kubička, J. 2011. Metody a principy měření alkoholu v těle. Theses.cz",
                        onClick = { openUrl("https://theses.cz/id/m0kmef/BP.pdf") }
                    )
                    SourceLinkRow(
                        label = "Searle, J. 2014. Alcohol calculations. Sagepub.com",
                        onClick = { openUrl("https://journals.sagepub.com/doi/10.1177/0025802414524385") }
                    )
                }
            }

            // Caffeine section
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceVariant
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = stringResource(R.string.caffeine),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(stringResource(R.string.about_caffeine_desc))
                    Text(
                        text = stringResource(R.string.calculation),
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = stringResource(R.string.caffeine_formula),
                        style = MaterialTheme.typography.bodySmall,
                        fontStyle = FontStyle.Italic
                    )
                    Text(
                        text = stringResource(R.string.where),
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(stringResource(R.string.caf_where_mt), style = MaterialTheme.typography.bodySmall)
                    Text(stringResource(R.string.caf_where_m0), style = MaterialTheme.typography.bodySmall)
                    Text(stringResource(R.string.caf_where_t), style = MaterialTheme.typography.bodySmall)
                    Text(stringResource(R.string.caf_where_half), style = MaterialTheme.typography.bodySmall)
                    Text(stringResource(R.string.caf_where_e), style = MaterialTheme.typography.bodySmall)

                    Text(
                        text = stringResource(R.string.sources),
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.SemiBold
                    )
                    SourceLinkRow(
                        label = "Lávičková, K. 2021. Metabolismus kofeinu. Jcu.cz",
                        onClick = { openUrl("https://dspace.jcu.cz/bitstream/handle/20.500.14390/44832/Lavickova_Katerina_2021_BP.pdf") }
                    )
                    SourceLinkRow(
                        label = "Ritter, F. E. & Yeh, M. 2011. Pharmacokinetics & Pharmacodynamics.",
                        onClick = { openUrl("https://acs.ist.psu.edu/papers/ritterY11.pdf") }
                    )
                    SourceLinkRow(
                        label = "McLean, A.J. & Le Couteur, D.G. 2004. Aging biology & pharmacology.",
                        onClick = { openUrl("https://www.sciencedirect.com/science/article/abs/pii/S0031699724016120") }
                    )
                }
            }
        }
    }
}

@Composable
private fun SourceLinkRow(label: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            modifier = Modifier.weight(1f)
        )
        Spacer(modifier = Modifier.padding(horizontal = 4.dp))
        TextButton(onClick = onClick) {
            Text(
                text = stringResource(R.string.more),
                style = MaterialTheme.typography.labelSmall,
                color = AlCafBlue
            )
        }
    }
}

