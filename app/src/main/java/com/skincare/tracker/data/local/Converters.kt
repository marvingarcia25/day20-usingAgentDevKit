package com.skincare.tracker.data.local

import androidx.room.TypeConverter
import java.time.LocalDate

/** Room type converters for fields that aren't natively supported. */
class Converters {

    @TypeConverter
    fun fromIngredientList(ingredients: List<String>): String = ingredients.joinToString(INGREDIENT_DELIMITER)

    @TypeConverter
    fun toIngredientList(value: String): List<String> =
        if (value.isEmpty()) emptyList() else value.split(INGREDIENT_DELIMITER)

    @TypeConverter
    fun fromLocalDate(date: LocalDate): String = date.toString()

    @TypeConverter
    fun toLocalDate(value: String): LocalDate = LocalDate.parse(value)

    @TypeConverter
    fun fromProductType(type: ProductType): String = type.name

    @TypeConverter
    fun toProductType(value: String): ProductType = ProductType.valueOf(value)

    @TypeConverter
    fun fromTimeOfDay(timeOfDay: TimeOfDay): String = timeOfDay.name

    @TypeConverter
    fun toTimeOfDay(value: String): TimeOfDay = TimeOfDay.valueOf(value)

    private companion object {
        const val INGREDIENT_DELIMITER = "|"
    }
}
