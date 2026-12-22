package com.janhes.alcaf.data

import kotlinx.serialization.Serializable
import java.util.UUID

@Serializable
enum class DrinkType(val rawValue: String) {
    ALCOHOL("Alcohol"),
    CAFFEINE("Caffeine")
}

@Serializable
enum class Gender(val rawValue: String) {
    MALE("Male"),
    FEMALE("Female");

    val distributionFactor: Double
        get() = when (this) {
            MALE -> 0.68
            FEMALE -> 0.55
        }

    // Alcohol elimination rate in g/kg/hr
    val alcoholEliminationRate: Double
        get() = when (this) {
            MALE -> 0.1
            FEMALE -> 0.085
        }
}

@Serializable
data class UserProfile(
    val age: Int = 25,
    val gender: Gender = Gender.MALE,
    val weight: Double = 70.0, // in kg
    val height: Double = 170.0 // in cm
) {
    val bmi: Double
        get() {
            val heightInMeters = height / 100.0
            return if (heightInMeters > 0) weight / (heightInMeters * heightInMeters) else 0.0
        }

    // Alcohol distribution factor (Widmark r) using BMI, per Searle (2014)
    val alcoholDistributionFactor: Double
        get() = when (gender) {
            Gender.MALE -> 1.0181 - 0.01213 * bmi
            Gender.FEMALE -> 0.9367 - 0.01240 * bmi
        }
}

@Serializable
data class Drink(
    val id: String = UUID.randomUUID().toString(),
    val type: DrinkType,
    val name: String,
    val amount: Double,
    val unit: String,
    val timestampMillis: Long = System.currentTimeMillis(),
    val alcoholPercentage: Double? = null,
    val caffeineContent: Double? = null // in mg
) {
    val alcoholGrams: Double
        get() {
            val pct = alcoholPercentage ?: return 0.0
            val amountInML = when (unit.lowercase()) {
                "oz", "fl oz" -> amount * 29.5735
                "cl" -> amount * 10.0
                else -> amount
            }
            return amountInML * (pct / 100.0) * 0.789
        }

    val standardDrinks: Double
        get() = alcoholGrams / 14.0
}

@Serializable
data class ConvexDrink(
    val _id: String,
    val name: String,
    val imageName: String,
    val volume: Double,
    val drinkType: String,
    val alcoholPercentage: Double? = null,
    val caffeineContent: Double? = null
)

@Serializable
data class PopularDrinkData(
    val id: String = UUID.randomUUID().toString(),
    val name: String,
    val imageName: String,
    val volume: Double, // in ml
    val drinkType: DrinkType,
    val alcoholPercentage: Double? = null, // in %
    val caffeineContent: Double? = null // in mg
) {
    val selectableVolumeOptions: List<Double>
        get() = when (drinkType) {
            DrinkType.ALCOHOL -> when (imageName) {
                "gambrinus", "kozel", "radegast" -> listOf(333.0, 500.0, 1000.0)
                "wine_glass" -> listOf(100.0, 200.0, 250.0)
                "wine_bottle" -> listOf(700.0, 750.0, 1000.0)
                "vodka", "absinth", "whiskey", "rum", "green", "jager", "lemond" -> listOf(20.0, 40.0, 100.0)
                "champagne" -> listOf(100.0, 150.0, 200.0)
                "cider" -> listOf(400.0, 450.0, 500.0)
                "gin_tonic", "mojito", "moscow_mule", "cuba_libre" -> listOf(150.0, 200.0, 250.0)
                else -> listOf(volume)
            }
            DrinkType.CAFFEINE -> when (imageName) {
                "coca_cola", "pepsi", "kofola" -> listOf(333.0, 500.0, 1000.0)
                "red_bull", "tiger" -> listOf(250.0, 300.0, 350.0)
                "monster", "monster_ultra", "crazy_wolf", "rockstar", "big_shock" -> listOf(333.0, 400.0, 500.0)
                else -> listOf(volume)
            }
        }

    val selectableCaffeineOptions: List<Double>
        get() = if (drinkType == DrinkType.CAFFEINE) {
            when (imageName) {
                "espresso", "cappuccino", "latte", "kafe" -> listOf(60.0, 70.0, 100.0)
                "double_espresso" -> listOf(140.0, 150.0, 160.0)
                "flat_white" -> listOf(80.0, 100.0, 120.0)
                "greeen" -> listOf(30.0, 40.0, 50.0)
                "black" -> listOf(60.0, 70.0, 80.0)
                else -> caffeineContent?.let { listOf(it) } ?: emptyList()
            }
        } else {
            emptyList()
        }

    val isSizeSelectable: Boolean
        get() = selectableVolumeOptions.size > 1

    val isCaffeineSelectable: Boolean
        get() = selectableCaffeineOptions.size > 1

    fun adjustedDrink(selectedVolume: Double): PopularDrinkData {
        if (selectedVolume <= 0) return this
        val scale = selectedVolume / maxOf(volume, 1.0)
        return copy(
            volume = selectedVolume,
            caffeineContent = caffeineContent?.let { it * scale }
        )
    }

    fun adjustedDrinkForCaffeine(selectedCaffeine: Double): PopularDrinkData {
        return copy(caffeineContent = selectedCaffeine)
    }
}

