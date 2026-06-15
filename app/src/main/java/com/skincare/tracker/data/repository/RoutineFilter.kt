package com.skincare.tracker.data.repository

import com.skincare.tracker.data.local.Product
import com.skincare.tracker.data.local.TimeOfDay

/** Returns the products to show on the Routine screen for [timeOfDay] (Morning or Evening). */
fun productsForTimeOfDay(products: List<Product>, timeOfDay: TimeOfDay): List<Product> =
    products.filter { it.timeOfDay == timeOfDay || it.timeOfDay == TimeOfDay.BOTH }
