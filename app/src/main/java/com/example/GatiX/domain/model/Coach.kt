package com.gatix.domain.model

enum class CoachType(
    val code: String,
    val displayName: String,
    val description: String,
    val isPassengerClass: Boolean = true,
    val isSpecial: Boolean = false
) {
    LOCO("LOCO", "Locomotive", "Hauling engine at front of train", false, true),
    EOG("EOG", "End-On Generator", "Power generation car for lighting & AC", false, true),
    SLR("SLR", "Luggage / Brake Van", "Seating cum Luggage Rake & Guard cabin", false, true),
    PC("PC", "Pantry Car", "Onboard catering and kitchen car", false, true),
    GEN("GEN", "General", "Unreserved second-class seating coach", true, false),
    S2("2S", "Second Sitting", "Reserved bench/chair seating", true, false),
    SL("SL", "Sleeper", "Non-AC three-tier sleeper berths", true, false),
    CC("CC", "AC Chair Car", "AC seating for daytime intercity trains", true, false),
    EC("EC", "Executive Chair Car", "Premium wide-seat AC chair car", true, false),
    E3("3E", "AC 3-Tier Economy", "AC 3-tier berths with higher capacity", true, false),
    A3("3A", "AC 3-Tier", "Air-conditioned three-tier sleeper berths", true, false),
    A2("2A", "AC 2-Tier", "Air-conditioned two-tier sleeper with curtains", true, false),
    A1("1A", "First AC", "Lockable AC cabins and coupes", true, false)
}

data class Coach(
    val coachId: String,
    val coachType: CoachType,
    val sequencePosition: Int,
    val description: String,
    val seatCapacity: Int? = null,
    val isSpecialPurpose: Boolean = coachType.isSpecial
)

data class TrainComposition(
    val trainNumber: String,
    val locomotivePosition: String,
    val coaches: List<Coach>,
    val isSampleData: Boolean = true,
    val note: String = "Illustrative sample coach formation — actual rake composition may vary."
)
