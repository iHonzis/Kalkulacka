package com.janhes.alcaf

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.LocalCafe
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.WineBar
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.lifecycleScope
import com.janhes.alcaf.data.AppVersionManager
import com.janhes.alcaf.data.DrinkStore
import com.janhes.alcaf.data.DrinkType
import com.janhes.alcaf.data.PopularDrinksService
import com.janhes.alcaf.ui.screens.AboutScreen
import com.janhes.alcaf.ui.screens.AlcoholScreen
import com.janhes.alcaf.ui.screens.CaffeineScreen
import com.janhes.alcaf.ui.screens.DrinkEntryScreen
import com.janhes.alcaf.ui.screens.DrinkHistoryScreen
import com.janhes.alcaf.ui.screens.TutorialScreen
import com.janhes.alcaf.ui.screens.UserProfileScreen
import com.janhes.alcaf.ui.screens.WhatsNewScreen
import com.janhes.alcaf.ui.theme.AlCafRed
import com.janhes.alcaf.ui.theme.AlCafTheme
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    private lateinit var drinkStore: DrinkStore
    private lateinit var drinksService: PopularDrinksService
    private lateinit var versionManager: AppVersionManager

    private val pendingShortcut = mutableStateOf<String?>(null)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        drinkStore = DrinkStore(applicationContext)
        drinksService = PopularDrinksService(applicationContext)
        versionManager = AppVersionManager(applicationContext)

        pendingShortcut.value = intent?.getStringExtra(EXTRA_SHORTCUT)

        lifecycleScope.launch {
            drinksService.refreshIfNeeded()
        }

        setContent {
            AlCafTheme {
                AlCafRoot(
                    drinkStore = drinkStore,
                    drinksService = drinksService,
                    versionManager = versionManager,
                    shortcut = pendingShortcut.value,
                    onShortcutHandled = { pendingShortcut.value = null }
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        pendingShortcut.value = intent.getStringExtra(EXTRA_SHORTCUT)
    }

    companion object {
        const val EXTRA_SHORTCUT = "com.janhes.alcaf.SHORTCUT"
        const val SHORTCUT_LOG_ALCOHOL = "log-alcohol"
        const val SHORTCUT_LOG_CAFFEINE = "log-caffeine"
    }
}

@Composable
private fun AlCafRoot(
    drinkStore: DrinkStore,
    drinksService: PopularDrinksService,
    versionManager: AppVersionManager,
    shortcut: String?,
    onShortcutHandled: () -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }
    var nowMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }

    var showDrinkEntry by remember { mutableStateOf(false) }
    var entryDrinkType by remember { mutableStateOf(DrinkType.ALCOHOL) }
    var showHistory by remember { mutableStateOf(false) }
    var showProfile by remember { mutableStateOf(false) }
    var showTutorial by remember { mutableStateOf(false) }
    var showAbout by remember { mutableStateOf(false) }
    var showWhatsNew by remember { mutableStateOf(false) }

    val currentDrinkType = if (selectedTab == 1) DrinkType.CAFFEINE else DrinkType.ALCOHOL

    // Check What's New once on launch
    LaunchedEffect(Unit) {
        if (versionManager.shouldShowWhatsNew()) {
            showWhatsNew = true
            versionManager.markWhatsNewAsShown()
        }
    }

    // Refresh BAC / caffeine decay every 60 seconds
    LaunchedEffect(Unit) {
        while (true) {
            delay(60_000L)
            nowMillis = System.currentTimeMillis()
        }
    }

    // Handle Android launcher shortcuts
    LaunchedEffect(shortcut) {
        when (shortcut) {
            MainActivity.SHORTCUT_LOG_ALCOHOL -> {
                selectedTab = 0
                entryDrinkType = DrinkType.ALCOHOL
                showDrinkEntry = true
                onShortcutHandled()
            }
            MainActivity.SHORTCUT_LOG_CAFFEINE -> {
                selectedTab = 1
                entryDrinkType = DrinkType.CAFFEINE
                showDrinkEntry = true
                onShortcutHandled()
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            bottomBar = {
                NavigationBar {
                    NavigationBarItem(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        icon = { Icon(Icons.Default.WineBar, contentDescription = null) },
                        label = { Text(stringResource(R.string.alcohol)) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = AlCafRed,
                            selectedTextColor = AlCafRed
                        )
                    )
                    NavigationBarItem(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        icon = { Icon(Icons.Default.LocalCafe, contentDescription = null) },
                        label = { Text(stringResource(R.string.caffeine)) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = AlCafRed,
                            selectedTextColor = AlCafRed
                        )
                    )
                }
            }
        ) { innerPadding ->
            if (selectedTab == 0) {
                AlcoholScreen(
                    drinkStore = drinkStore,
                    nowMillis = nowMillis,
                    onAddDrink = {
                        entryDrinkType = DrinkType.ALCOHOL
                        showDrinkEntry = true
                    },
                    modifier = Modifier.padding(innerPadding)
                )
            } else {
                CaffeineScreen(
                    drinkStore = drinkStore,
                    nowMillis = nowMillis,
                    onAddDrink = {
                        entryDrinkType = DrinkType.CAFFEINE
                        showDrinkEntry = true
                    },
                    modifier = Modifier.padding(innerPadding)
                )
            }
        }

        // Floating History & Me buttons above the bottom navigation bar (mirrors iOS ContentView)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(start = 24.dp, end = 24.dp, bottom = 92.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Surface(
                onClick = { showHistory = true },
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 6.dp,
                modifier = Modifier.size(54.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.Menu,
                        contentDescription = stringResource(R.string.edit)
                    )
                }
            }

            Surface(
                onClick = { showProfile = true },
                shape = CircleShape,
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 6.dp,
                modifier = Modifier.size(54.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.AccountCircle,
                        contentDescription = stringResource(R.string.me)
                    )
                }
            }
        }
    }

    if (showDrinkEntry) {
        FullScreenModal(onDismiss = { showDrinkEntry = false }) {
            DrinkEntryScreen(
                drinkStore = drinkStore,
                drinksService = drinksService,
                drinkType = entryDrinkType,
                onDismiss = { showDrinkEntry = false }
            )
        }
    }

    if (showHistory) {
        FullScreenModal(onDismiss = { showHistory = false }) {
            DrinkHistoryScreen(
                drinkStore = drinkStore,
                drinkType = currentDrinkType,
                onDismiss = { showHistory = false }
            )
        }
    }

    if (showProfile) {
        FullScreenModal(onDismiss = { showProfile = false }) {
            UserProfileScreen(
                drinkStore = drinkStore,
                onDismiss = { showProfile = false },
                onOpenTutorial = { showTutorial = true },
                onOpenAbout = { showAbout = true }
            )
        }
    }

    if (showTutorial) {
        FullScreenModal(onDismiss = { showTutorial = false }) {
            TutorialScreen(onDismiss = { showTutorial = false })
        }
    }

    if (showAbout) {
        FullScreenModal(onDismiss = { showAbout = false }) {
            AboutScreen(onDismiss = { showAbout = false })
        }
    }

    if (showWhatsNew) {
        FullScreenModal(onDismiss = { showWhatsNew = false }) {
            WhatsNewScreen(onDismiss = { showWhatsNew = false })
        }
    }
}

@Composable
private fun FullScreenModal(
    onDismiss: () -> Unit,
    content: @Composable () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(modifier = Modifier.fillMaxSize()) {
            content()
        }
    }
}

