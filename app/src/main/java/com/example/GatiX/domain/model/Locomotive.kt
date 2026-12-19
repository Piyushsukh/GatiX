package com.gatix.domain.model

enum class TractionType(val label: String) {
    ELECTRIC("Electric (AC)"),
    DIESEL("Diesel"),
    EMU_TRAINSET("Distributed EMU Trainset")
}

data class Locomotive(
    val locoClass: String,
    val model: String,
    val manufacturer: String,
    val tractionType: TractionType,
    val isElectric: Boolean,
    val horsepower: Int?,
    val ratedPowerKw: Int?,
    val maxPermittedSpeedKmh: Int,
    val gauge: String,
    val axleConfiguration: String,
    val numberOfAxles: Int,
    val tractiveEffort: String,
    val actualLocoNumber: String? = null,
    val homeShed: String? = null,
    val specificationSource: String,
    val description: String,
    val isSampleData: Boolean = true
)
