package com.gatix.data.local.mock

import com.gatix.domain.model.Locomotive
import com.gatix.domain.model.TractionType

object MockLocomotiveData {

    val locomotiveClasses: List<Locomotive> = listOf(
        Locomotive(
            locoClass = "WAP-7",
            model = "3-Phase High-Speed Passenger Electric",
            manufacturer = "Chittaranjan Locomotive Works (CLW)",
            tractionType = TractionType.ELECTRIC,
            isElectric = true,
            horsepower = 6350,
            ratedPowerKw = 4740,
            maxPermittedSpeedKmh = 140,
            gauge = "Broad Gauge (1,676 mm)",
            axleConfiguration = "Co-Co",
            numberOfAxles = 6,
            tractiveEffort = "322 kN (max starting)",
            actualLocoNumber = null,
            homeShed = null,
            specificationSource = "Illustrative class-level sample specs (not a live loco link)",
            description = "India's flagship 3-phase electric passenger locomotive, commonly hauling Rajdhani, Shatabdi, and long-distance Superfast trains with regenerative braking.",
            isSampleData = true
        ),
        Locomotive(
            locoClass = "WAP-5",
            model = "High-Speed Bo-Bo Passenger Electric",
            manufacturer = "CLW / ABB",
            tractionType = TractionType.ELECTRIC,
            isElectric = true,
            horsepower = 5440,
            ratedPowerKw = 4060,
            maxPermittedSpeedKmh = 160,
            gauge = "Broad Gauge (1,676 mm)",
            axleConfiguration = "Bo-Bo",
            numberOfAxles = 4,
            tractiveEffort = "258 kN (max starting)",
            actualLocoNumber = null,
            homeShed = null,
            specificationSource = "Illustrative class-level sample specs (not a live loco link)",
            description = "Lightweight four-axle high-speed electric locomotive built for rapid acceleration on premium Shatabdi and Gatimaan corridors.",
            isSampleData = true
        ),
        Locomotive(
            locoClass = "WAP-4",
            model = "Tap-Changer Express Passenger Electric",
            manufacturer = "Chittaranjan Locomotive Works (CLW)",
            tractionType = TractionType.ELECTRIC,
            isElectric = true,
            horsepower = 5050,
            ratedPowerKw = 3765,
            maxPermittedSpeedKmh = 130,
            gauge = "Broad Gauge (1,676 mm)",
            axleConfiguration = "Co-Co",
            numberOfAxles = 6,
            tractiveEffort = "308 kN (max starting)",
            actualLocoNumber = null,
            homeShed = null,
            specificationSource = "Illustrative class-level sample specs (not a live loco link)",
            description = "Workhorse DC-traction-motor electric locomotive widely used on Mail and Express services across Indian Railways.",
            isSampleData = true
        ),
        Locomotive(
            locoClass = "WAG-9",
            model = "3-Phase Heavy Freight Electric",
            manufacturer = "CLW / BLW / PLW",
            tractionType = TractionType.ELECTRIC,
            isElectric = true,
            horsepower = 6120,
            ratedPowerKw = 4560,
            maxPermittedSpeedKmh = 100,
            gauge = "Broad Gauge (1,676 mm)",
            axleConfiguration = "Co-Co",
            numberOfAxles = 6,
            tractiveEffort = "460 kN (max starting)",
            actualLocoNumber = null,
            homeShed = null,
            specificationSource = "Illustrative class-level sample specs (not a live loco link)",
            description = "High-tractive-effort 3-phase freight locomotive engineered for heavy haulage and steep gradients across electrified trunk routes.",
            isSampleData = true
        ),
        Locomotive(
            locoClass = "WAG-7",
            model = "Heavy-Haul Tap-Changer Freight Electric",
            manufacturer = "CLW / BHEL",
            tractionType = TractionType.ELECTRIC,
            isElectric = true,
            horsepower = 5000,
            ratedPowerKw = 3730,
            maxPermittedSpeedKmh = 100,
            gauge = "Broad Gauge (1,676 mm)",
            axleConfiguration = "Co-Co",
            numberOfAxles = 6,
            tractiveEffort = "420 kN (max starting)",
            actualLocoNumber = null,
            homeShed = null,
            specificationSource = "Illustrative class-level sample specs (not a live loco link)",
            description = "Reliable heavy freight locomotive known for strong low-speed pulling power on mineral and container corridors.",
            isSampleData = true
        ),
        Locomotive(
            locoClass = "WDM-3A",
            model = "Mixed Traffic Diesel-Electric",
            manufacturer = "Banaras Locomotive Works (DLW/BLW)",
            tractionType = TractionType.DIESEL,
            isElectric = false,
            horsepower = 3100,
            ratedPowerKw = 2310,
            maxPermittedSpeedKmh = 120,
            gauge = "Broad Gauge (1,676 mm)",
            axleConfiguration = "Co-Co",
            numberOfAxles = 6,
            tractiveEffort = "298 kN (max starting)",
            actualLocoNumber = null,
            homeShed = null,
            specificationSource = "Illustrative class-level sample specs (not a live loco link)",
            description = "Versatile diesel-electric locomotive historically serving non-electrified passenger and freight branches nationwide.",
            isSampleData = true
        ),
        Locomotive(
            locoClass = "EMU (Vande Bharat)",
            model = "Self-Propelled Semi-High-Speed Trainset",
            manufacturer = "Integral Coach Factory (ICF), Chennai",
            tractionType = TractionType.EMU_TRAINSET,
            isElectric = true,
            horsepower = null,
            ratedPowerKw = null,
            maxPermittedSpeedKmh = 160,
            gauge = "Broad Gauge (1,676 mm)",
            axleConfiguration = "Distributed Traction (Bo-Bo motor cars)",
            numberOfAxles = 4,
            tractiveEffort = "Distributed under-frame propulsion",
            actualLocoNumber = null,
            homeShed = null,
            specificationSource = "Illustrative trainset-level sample overview (no separate locomotive hauled)",
            description = "No standalone locomotive is attached. Traction motors are distributed beneath alternating motor cars across the trainset for rapid acceleration.",
            isSampleData = true
        )
    )

    val byClass: Map<String, Locomotive> = locomotiveClasses.associateBy { it.locoClass }

    val trainToLocoClass: Map<String, String> = mapOf(
        "12951" to "WAP-7",
        "12952" to "WAP-7",
        "12002" to "WAP-5",
        "22436" to "EMU (Vande Bharat)",
        "12301" to "WAP-7",
        "12622" to "WAP-7",
        "12260" to "WAP-7",
        "20901" to "EMU (Vande Bharat)",
        "12957" to "WAP-7",
        "12015" to "WAP-5"
    )
}
