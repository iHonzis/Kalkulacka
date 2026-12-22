package com.janhes.alcaf.data

import android.content.Context
import com.janhes.alcaf.R
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.text.DateFormat
import java.util.Calendar
import java.util.Date
import java.util.UUID
import kotlin.math.exp
import kotlin.math.ln
import kotlin.math.max
import kotlin.math.pow

class DrinkStore(private val context: Context) {
    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
    private val json = Json { ignoreUnknownKeys = true }

    private val _drinks = MutableStateFlow<List<Drink>>(emptyList())
    val drinks: StateFlow<List<Drink>> = _drinks.asStateFlow()

    private val _userProfile = MutableStateFlow(UserProfile())
    val userProfile: StateFlow<UserProfile> = _userProfile.asStateFlow()

    // Validation constants
    private val maxDrinkSizeML = 2500.0
    private val maxAlcoholPercentage = 100.0
    private val maxCaffeineContent = 250.0

    init {
        loadDrinks()
        loadUserProfile()
    }

    // MARK: - Validation

    fun validateDrinkSize(amount: Double, unit: String): String? {
        val amountInML = convertToML(amount, unit)
        if (amountInML > maxDrinkSizeML) {
            val maxInUnit = convertFromML(maxDrinkSizeML, unit)
            return context.getString(R.string.error_drink_size_max, maxInUnit.toInt(), unit)
        }
        if (amountInML <= 0) {
            return context.getString(R.string.error_drink_size_min)
        }
        return null
    }

    fun validateAlcoholPercentage(percentage: Double): String? {
        if (percentage > maxAlcoholPercentage) {
            return context.getString(R.string.error_alcohol_max, maxAlcoholPercentage.toInt())
        }
        if (percentage < 0) {
            return context.getString(R.string.error_alcohol_negative)
        }
        return null
    }

    fun validateCaffeineContent(caffeine: Double): String? {
        if (caffeine > maxCaffeineContent) {
            return context.getString(R.string.error_caffeine_max, maxCaffeineContent.toInt())
        }
        if (caffeine < 0) {
            return context.getString(R.string.error_caffeine_negative)
        }
        return null
    }

    private fun convertToML(amount: Double, unit: String): Double = when (unit.lowercase()) {
        "ml" -> amount
        "oz", "fl oz" -> amount * 29.5735
        "cl" -> amount * 10.0
        else -> amount
    }

    private fun convertFromML(amount: Double, unit: String): Double = when (unit.lowercase()) {
        "ml" -> amount
        "oz", "fl oz" -> amount / 29.5735
        "cl" -> amount / 10.0
        else -> amount
    }

    // MARK: - CRUD

    fun addDrink(drink: Drink): String? {
        validateDrinkSize(drink.amount, drink.unit)?.let { return it }

        if (drink.type == DrinkType.ALCOHOL) {
            drink.alcoholPercentage?.let { pct ->
                validateAlcoholPercentage(pct)?.let { return it }
            }
        }

        if (drink.type == DrinkType.CAFFEINE) {
            drink.caffeineContent?.let { mg ->
                validateCaffeineContent(mg)?.let { return it }
            }
        }

        _drinks.value = _drinks.value + drink
        saveDrinks()
        return null
    }

    fun removeDrink(drink: Drink) {
        _drinks.value = _drinks.value.filterNot { it.id == drink.id }
        saveDrinks()
    }

    fun duplicateDrink(drink: Drink) {
        val copy = drink.copy(
            id = UUID.randomUUID().toString(),
            timestampMillis = System.currentTimeMillis()
        )
        _drinks.value = _drinks.value + copy
        saveDrinks()
    }

    fun removeAllDrinks(type: DrinkType) {
        _drinks.value = _drinks.value.filterNot { it.type == type }
        saveDrinks()
    }

    fun updateDrinkTimestamp(drink: Drink, newTimestampMillis: Long) {
        _drinks.value = _drinks.value.map {
            if (it.id == drink.id) it.copy(timestampMillis = newTimestampMillis) else it
        }
        saveDrinks()
    }

    fun updateUserProfile(profile: UserProfile) {
        _userProfile.value = profile
        saveUserProfile()
    }

    // MARK: - Queries

    fun getDrinks(type: DrinkType, fromMillis: Long? = null, toMillis: Long? = null): List<Drink> {
        return _drinks.value.filter { drink ->
            drink.type == type &&
                (fromMillis == null || drink.timestampMillis >= fromMillis) &&
                (toMillis == null || drink.timestampMillis < toMillis)
        }
    }

    fun getTodayDrinks(type: DrinkType): List<Drink> {
        val cal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val startOfDay = cal.timeInMillis
        cal.add(Calendar.DAY_OF_YEAR, 1)
        val startOfTomorrow = cal.timeInMillis
        return getDrinks(type, startOfDay, startOfTomorrow)
    }

    fun getTotalStandardDrinks(nowMillis: Long = System.currentTimeMillis()): Double {
        return activeAlcoholGrams(nowMillis) / 14.0
    }

    fun getTotalCaffeine(): Double {
        return getTodayDrinks(DrinkType.CAFFEINE).sumOf { it.caffeineContent ?: 0.0 }
    }

    // MARK: - Alcohol Calculations

    fun calculateCurrentBAC(nowMillis: Long = System.currentTimeMillis()): Double {
        val remaining = remainingAlcoholGrams(nowMillis)
        if (remaining <= 0.0) return 0.0
        val profile = _userProfile.value
        val bodyWeightInGrams = profile.weight * 1000.0
        val distributionFactor = profile.alcoholDistributionFactor
        if (bodyWeightInGrams <= 0 || distributionFactor <= 0) return 0.0
        val bac = (remaining / (bodyWeightInGrams * distributionFactor)) * 1000.0
        return max(0.0, bac)
    }

    fun calculateSoberTimeMillis(nowMillis: Long = System.currentTimeMillis()): Long? {
        val remaining = remainingAlcoholGrams(nowMillis)
        if (remaining <= 0.0) return null
        val profile = _userProfile.value
        val eliminationRate = profile.weight * profile.gender.alcoholEliminationRate
        if (eliminationRate <= 0.0) return null
        val hoursToSober = remaining / eliminationRate
        return nowMillis + (hoursToSober * 3_600_000.0).toLong()
    }

    fun getSoberTimeString(nowMillis: Long = System.currentTimeMillis()): String {
        val soberMillis = calculateSoberTimeMillis(nowMillis)
            ?: return context.getString(R.string.already_sober)
        return DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT)
            .format(Date(soberMillis))
    }

    private fun remainingAlcoholGrams(atMillis: Long): Double {
        val alcoholDrinks = _drinks.value
            .filter { it.type == DrinkType.ALCOHOL && it.timestampMillis <= atMillis }
            .sortedBy { it.timestampMillis }
        val profile = _userProfile.value
        val eliminationRate = profile.weight * profile.gender.alcoholEliminationRate

        var remaining = 0.0
        var prevMillis: Long? = null

        for (drink in alcoholDrinks) {
            if (prevMillis != null) {
                val hours = max(0.0, (drink.timestampMillis - prevMillis) / 3_600_000.0)
                remaining = max(0.0, remaining - eliminationRate * hours)
            }
            remaining += drink.alcoholGrams
            prevMillis = drink.timestampMillis
        }

        if (prevMillis != null) {
            val hours = max(0.0, (atMillis - prevMillis) / 3_600_000.0)
            remaining = max(0.0, remaining - eliminationRate * hours)
        }

        return remaining
    }

    private fun activeAlcoholGrams(atMillis: Long): Double {
        val alcoholDrinks = _drinks.value
            .filter { it.type == DrinkType.ALCOHOL && it.timestampMillis <= atMillis }
            .sortedBy { it.timestampMillis }
        val profile = _userProfile.value
        val eliminationRate = profile.weight * profile.gender.alcoholEliminationRate

        var remaining = 0.0
        var active = 0.0
        var prevMillis: Long? = null

        for (drink in alcoholDrinks) {
            if (prevMillis != null) {
                val hours = max(0.0, (drink.timestampMillis - prevMillis) / 3_600_000.0)
                remaining -= eliminationRate * hours
                if (remaining <= 0.0) {
                    active = 0.0
                }
                remaining = max(0.0, remaining)
            }
            remaining += drink.alcoholGrams
            active += drink.alcoholGrams
            prevMillis = drink.timestampMillis
        }

        if (prevMillis != null) {
            val hours = max(0.0, (atMillis - prevMillis) / 3_600_000.0)
            remaining -= eliminationRate * hours
            if (remaining <= 0.0) {
                return 0.0
            }
        }

        return active
    }

    // MARK: - Caffeine Calculations

    private fun caffeineHalfLife(age: Int): Double {
        return 5.0 * 1.008.pow((age - 20).toDouble())
    }

    fun calculateCurrentCaffeine(nowMillis: Long = System.currentTimeMillis()): Double {
        return caffeineLevel(nowMillis)
    }

    fun calculateCleanTimeMillis(nowMillis: Long = System.currentTimeMillis()): Long? {
        if (caffeineLevel(nowMillis) <= 5.0) return null

        var lower = nowMillis
        var upper = nowMillis + 24L * 3_600_000L
        while (caffeineLevel(upper) > 5.0 && (upper - nowMillis) < 14L * 24L * 3_600_000L) {
            upper += 24L * 3_600_000L
        }

        repeat(60) {
            val mid = lower + (upper - lower) / 2
            if (caffeineLevel(mid) > 5.0) {
                lower = mid
            } else {
                upper = mid
            }
        }
        return upper
    }

    fun getCleanTimeString(nowMillis: Long = System.currentTimeMillis()): String {
        val cleanMillis = calculateCleanTimeMillis(nowMillis)
            ?: return context.getString(R.string.empty_caffeine)
        return DateFormat.getDateTimeInstance(DateFormat.SHORT, DateFormat.SHORT)
            .format(Date(cleanMillis))
    }

    private fun caffeineLevel(atMillis: Long): Double {
        val halfLife = caffeineHalfLife(_userProfile.value.age)
        val decayConstant = ln(2.0) / halfLife

        val total = _drinks.value
            .filter { it.type == DrinkType.CAFFEINE && it.timestampMillis <= atMillis }
            .sumOf { drink ->
                val mg = drink.caffeineContent ?: return@sumOf 0.0
                val hoursElapsed = (atMillis - drink.timestampMillis) / 3_600_000.0
                mg * exp(-decayConstant * hoursElapsed)
            }
        return max(0.0, total)
    }

    // MARK: - Persistence

    private fun saveDrinks() {
        prefs.edit().putString(KEY_DRINKS, json.encodeToString(_drinks.value)).apply()
    }

    private fun loadDrinks() {
        val raw = prefs.getString(KEY_DRINKS, null) ?: return
        runCatching { json.decodeFromString<List<Drink>>(raw) }
            .onSuccess { _drinks.value = it }
    }

    private fun saveUserProfile() {
        prefs.edit().putString(KEY_PROFILE, json.encodeToString(_userProfile.value)).apply()
    }

    private fun loadUserProfile() {
        val raw = prefs.getString(KEY_PROFILE, null) ?: return
        runCatching { json.decodeFromString<UserProfile>(raw) }
            .onSuccess { _userProfile.value = it }
    }

    companion object {
        private const val PREFS_NAME = "alcaf_store"
        private const val KEY_DRINKS = "SavedDrinks"
        private const val KEY_PROFILE = "UserProfile"
    }
}

