package com.janhes.alcaf.data

import android.content.Context
import android.util.Log
import com.janhes.alcaf.R
import dev.convex.android.ConvexClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.withContext
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.util.UUID

class PopularDrinksService(private val context: Context) {
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val json = Json { ignoreUnknownKeys = true }

    private val _drinks = MutableStateFlow<List<PopularDrinkData>>(emptyList())
    val drinks: StateFlow<List<PopularDrinkData>> = _drinks.asStateFlow()

    private val cacheExpirationMillis = 24L * 60L * 60L * 1000L

    init {
        val cached = loadCachedDrinks()
        if (!cached.isNullOrEmpty()) {
            _drinks.value = cached
        } else {
            val fallback = builtInDrinks()
            _drinks.value = fallback
            saveCachedDrinks(fallback)
        }
    }

    fun getPopularDrinks(type: DrinkType): List<PopularDrinkData> {
        return _drinks.value.filter { it.drinkType == type }
    }

    val isCacheExpired: Boolean
        get() {
            val lastUpdate = prefs.getLong(KEY_LAST_UPDATE, 0L)
            if (lastUpdate == 0L) return true
            return System.currentTimeMillis() - lastUpdate > cacheExpirationMillis
        }

    suspend fun refreshIfNeeded() {
        if (!ConvexConfig.IS_ENABLED) return
        if (isCacheExpired) {
            fetchDrinksFromConvex()
        }
    }

    suspend fun forceRefresh() {
        fetchDrinksFromConvex()
    }

    private suspend fun fetchDrinksFromConvex() = withContext(Dispatchers.IO) {
        if (!ConvexConfig.IS_ENABLED) return@withContext
        try {
            val client = ConvexClient(ConvexConfig.DEPLOYMENT_URL)
            val result = client
                .subscribe<List<ConvexDrink>>("popularDrinks:getAllDrinks")
                .firstOrNull()
                ?.getOrNull()

            if (!result.isNullOrEmpty()) {
                val converted = result.map { item ->
                    PopularDrinkData(
                        id = UUID.randomUUID().toString(),
                        name = item.name,
                        imageName = item.imageName,
                        volume = item.volume,
                        drinkType = if (item.drinkType == "alcohol") DrinkType.ALCOHOL else DrinkType.CAFFEINE,
                        alcoholPercentage = item.alcoholPercentage,
                        caffeineContent = item.caffeineContent
                    )
                }
                _drinks.value = converted
                saveCachedDrinks(converted)
            } else {
                fallbackToLocalData()
            }
        } catch (e: Exception) {
            Log.w(TAG, "Failed to fetch drinks from Convex: ${e.message}")
            fallbackToLocalData()
        }
    }

    private fun fallbackToLocalData() {
        val cached = loadCachedDrinks()
        if (!cached.isNullOrEmpty()) {
            _drinks.value = cached
        } else {
            val fallback = builtInDrinks()
            _drinks.value = fallback
            saveCachedDrinks(fallback)
        }
    }

    private fun loadCachedDrinks(): List<PopularDrinkData>? {
        val raw = prefs.getString(KEY_CACHED_DRINKS, null) ?: return null
        return runCatching { json.decodeFromString<List<PopularDrinkData>>(raw) }.getOrNull()
    }

    private fun saveCachedDrinks(list: List<PopularDrinkData>) {
        prefs.edit()
            .putString(KEY_CACHED_DRINKS, json.encodeToString(list))
            .putLong(KEY_LAST_UPDATE, System.currentTimeMillis())
            .apply()
    }

    private fun builtInDrinks(): List<PopularDrinkData> = listOf(
        // Alcohol
        PopularDrinkData(name = context.getString(R.string.drink_beer_10), imageName = "gambrinus", volume = 500.0, drinkType = DrinkType.ALCOHOL, alcoholPercentage = 4.1),
        PopularDrinkData(name = context.getString(R.string.drink_beer_11), imageName = "kozel", volume = 500.0, drinkType = DrinkType.ALCOHOL, alcoholPercentage = 4.6),
        PopularDrinkData(name = context.getString(R.string.drink_beer_12), imageName = "radegast", volume = 500.0, drinkType = DrinkType.ALCOHOL, alcoholPercentage = 5.1),
        PopularDrinkData(name = context.getString(R.string.drink_wine_glass), imageName = "wine_glass", volume = 200.0, drinkType = DrinkType.ALCOHOL, alcoholPercentage = 14.0),
        PopularDrinkData(name = context.getString(R.string.drink_wine_bottle), imageName = "wine_bottle", volume = 750.0, drinkType = DrinkType.ALCOHOL, alcoholPercentage = 14.0),
        PopularDrinkData(name = context.getString(R.string.drink_vodka), imageName = "vodka", volume = 40.0, drinkType = DrinkType.ALCOHOL, alcoholPercentage = 40.0),
        PopularDrinkData(name = context.getString(R.string.drink_champagne), imageName = "champagne", volume = 150.0, drinkType = DrinkType.ALCOHOL, alcoholPercentage = 11.0),
        PopularDrinkData(name = context.getString(R.string.drink_cider), imageName = "cider", volume = 400.0, drinkType = DrinkType.ALCOHOL, alcoholPercentage = 4.5),
        PopularDrinkData(name = context.getString(R.string.drink_absinth), imageName = "absinth", volume = 40.0, drinkType = DrinkType.ALCOHOL, alcoholPercentage = 70.0),
        PopularDrinkData(name = context.getString(R.string.drink_gin_tonic), imageName = "gin_tonic", volume = 250.0, drinkType = DrinkType.ALCOHOL, alcoholPercentage = 11.0),
        PopularDrinkData(name = context.getString(R.string.drink_moscow_mule), imageName = "moscow_mule", volume = 200.0, drinkType = DrinkType.ALCOHOL, alcoholPercentage = 10.0),
        PopularDrinkData(name = context.getString(R.string.drink_cuba_libre), imageName = "cuba_libre", volume = 200.0, drinkType = DrinkType.ALCOHOL, alcoholPercentage = 11.0),
        PopularDrinkData(name = context.getString(R.string.drink_mojito), imageName = "mojito", volume = 250.0, drinkType = DrinkType.ALCOHOL, alcoholPercentage = 9.0),
        PopularDrinkData(name = context.getString(R.string.drink_whiskey), imageName = "whiskey", volume = 40.0, drinkType = DrinkType.ALCOHOL, alcoholPercentage = 45.0),
        PopularDrinkData(name = context.getString(R.string.drink_rum), imageName = "rum", volume = 40.0, drinkType = DrinkType.ALCOHOL, alcoholPercentage = 40.0),
        PopularDrinkData(name = context.getString(R.string.drink_green), imageName = "green", volume = 40.0, drinkType = DrinkType.ALCOHOL, alcoholPercentage = 20.0),
        PopularDrinkData(name = context.getString(R.string.drink_jager), imageName = "jager", volume = 40.0, drinkType = DrinkType.ALCOHOL, alcoholPercentage = 35.0),
        PopularDrinkData(name = context.getString(R.string.drink_lemond), imageName = "lemond", volume = 40.0, drinkType = DrinkType.ALCOHOL, alcoholPercentage = 20.0),

        // Caffeine
        PopularDrinkData(name = context.getString(R.string.drink_red_bull), imageName = "red_bull", volume = 250.0, drinkType = DrinkType.CAFFEINE, caffeineContent = 80.0),
        PopularDrinkData(name = context.getString(R.string.drink_monster), imageName = "monster", volume = 500.0, drinkType = DrinkType.CAFFEINE, caffeineContent = 160.0),
        PopularDrinkData(name = context.getString(R.string.drink_monster_ultra), imageName = "monster_ultra", volume = 500.0, drinkType = DrinkType.CAFFEINE, caffeineContent = 150.0),
        PopularDrinkData(name = context.getString(R.string.drink_crazy_wolf), imageName = "crazy_wolf", volume = 500.0, drinkType = DrinkType.CAFFEINE, caffeineContent = 150.0),
        PopularDrinkData(name = context.getString(R.string.drink_tiger), imageName = "tiger", volume = 250.0, drinkType = DrinkType.CAFFEINE, caffeineContent = 80.0),
        PopularDrinkData(name = context.getString(R.string.drink_rockstar), imageName = "rockstar", volume = 500.0, drinkType = DrinkType.CAFFEINE, caffeineContent = 160.0),
        PopularDrinkData(name = context.getString(R.string.drink_big_shock), imageName = "big_shock", volume = 500.0, drinkType = DrinkType.CAFFEINE, caffeineContent = 160.0),
        PopularDrinkData(name = context.getString(R.string.drink_espresso), imageName = "espresso", volume = 30.0, drinkType = DrinkType.CAFFEINE, caffeineContent = 70.0),
        PopularDrinkData(name = context.getString(R.string.drink_double_espresso), imageName = "double_espresso", volume = 60.0, drinkType = DrinkType.CAFFEINE, caffeineContent = 140.0),
        PopularDrinkData(name = context.getString(R.string.drink_cappuccino), imageName = "cappuccino", volume = 170.0, drinkType = DrinkType.CAFFEINE, caffeineContent = 70.0),
        PopularDrinkData(name = context.getString(R.string.drink_latte), imageName = "latte", volume = 220.0, drinkType = DrinkType.CAFFEINE, caffeineContent = 70.0),
        PopularDrinkData(name = context.getString(R.string.drink_flat_white), imageName = "flat_white", volume = 170.0, drinkType = DrinkType.CAFFEINE, caffeineContent = 100.0),
        PopularDrinkData(name = context.getString(R.string.drink_green_tea), imageName = "greeen", volume = 300.0, drinkType = DrinkType.CAFFEINE, caffeineContent = 40.0),
        PopularDrinkData(name = context.getString(R.string.drink_black_tea), imageName = "black", volume = 300.0, drinkType = DrinkType.CAFFEINE, caffeineContent = 70.0),
        PopularDrinkData(name = context.getString(R.string.drink_americano), imageName = "kafe", volume = 200.0, drinkType = DrinkType.CAFFEINE, caffeineContent = 70.0),
        PopularDrinkData(name = context.getString(R.string.drink_coca_cola), imageName = "coca_cola", volume = 500.0, drinkType = DrinkType.CAFFEINE, caffeineContent = 40.0),
        PopularDrinkData(name = context.getString(R.string.drink_pepsi), imageName = "pepsi", volume = 500.0, drinkType = DrinkType.CAFFEINE, caffeineContent = 64.0),
        PopularDrinkData(name = context.getString(R.string.drink_kofola), imageName = "kofola", volume = 500.0, drinkType = DrinkType.CAFFEINE, caffeineContent = 75.0)
    )

    companion object {
        private const val TAG = "PopularDrinksService"
        private const val PREFS_NAME = "alcaf_popular_drinks"
        private const val KEY_CACHED_DRINKS = "CachedPopularDrinks"
        private const val KEY_LAST_UPDATE = "LastDrinksUpdate"
    }
}

