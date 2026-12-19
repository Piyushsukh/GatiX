package com.gatix.data.local.mock

import com.gatix.domain.model.RailwayStation
import com.gatix.domain.model.StationFacility
import com.gatix.domain.model.StationScheduleEntry

object MockStationData {

    private val majorFacilities = listOf(
        StationFacility.WAITING_ROOM,
        StationFacility.RETIRING_ROOM,
        StationFacility.FOOD_PLAZA,
        StationFacility.PARKING,
        StationFacility.ACCESSIBILITY,
        StationFacility.WASHROOMS,
        StationFacility.WIFI,
        StationFacility.LIFTS,
        StationFacility.ESCALATORS,
        StationFacility.CLOAK_ROOM,
        StationFacility.ATM,
        StationFacility.MEDICAL_AID
    )

    private val midFacilities = listOf(
        StationFacility.WAITING_ROOM,
        StationFacility.FOOD_PLAZA,
        StationFacility.PARKING,
        StationFacility.ACCESSIBILITY,
        StationFacility.WASHROOMS,
        StationFacility.WIFI,
        StationFacility.LIFTS
    )

    val stations: List<RailwayStation> = listOf(
        RailwayStation("New Delhi", "NDLS", "New Delhi", "Delhi", 28.6429, 77.2197, "Northern Railway (NR)", 16, majorFacilities),
        RailwayStation("Hazrat Nizamuddin", "NZM", "New Delhi", "Delhi", 28.5879, 77.2512, "Northern Railway (NR)", 9, majorFacilities),
        RailwayStation("Delhi Junction", "DLI", "Delhi", "Delhi", 28.6619, 77.2279, "Northern Railway (NR)", 16, majorFacilities),
        RailwayStation("Anand Vihar Terminal", "ANVT", "Delhi", "Delhi", 28.6469, 77.3160, "Northern Railway (NR)", 7, midFacilities),
        RailwayStation("Mumbai Central", "MMCT", "Mumbai", "Maharashtra", 18.9690, 72.8193, "Western Railway (WR)", 9, majorFacilities),
        RailwayStation("Chhatrapati Shivaji Maharaj Terminus", "CSMT", "Mumbai", "Maharashtra", 18.9398, 72.8355, "Central Railway (CR)", 18, majorFacilities),
        RailwayStation("Mumbai Dadar Central", "DR", "Mumbai", "Maharashtra", 19.0178, 72.8432, "Central Railway (CR)", 15, midFacilities),
        RailwayStation("Borivali", "BVI", "Mumbai", "Maharashtra", 19.2288, 72.8567, "Western Railway (WR)", 10, midFacilities),
        RailwayStation("Surat", "ST", "Surat", "Gujarat", 21.2049, 72.8411, "Western Railway (WR)", 4, midFacilities),
        RailwayStation("Vadodara Junction", "BRC", "Vadodara", "Gujarat", 22.3107, 73.1812, "Western Railway (WR)", 7, majorFacilities),
        RailwayStation("Ahmedabad Junction", "ADI", "Ahmedabad", "Gujarat", 23.0273, 72.6012, "Western Railway (WR)", 12, majorFacilities),
        RailwayStation("Kota Junction", "KOTA", "Kota", "Rajasthan", 25.2237, 75.8810, "West Central Railway (WCR)", 4, midFacilities),
        RailwayStation("Ratlam Junction", "RTM", "Ratlam", "Madhya Pradesh", 23.3376, 75.0471, "Western Railway (WR)", 7, midFacilities),
        RailwayStation("Agra Cantt", "AGC", "Agra", "Uttar Pradesh", 27.1578, 77.9896, "North Central Railway (NCR)", 6, majorFacilities),
        RailwayStation("Mathura Junction", "MTJ", "Mathura", "Uttar Pradesh", 27.4792, 77.6746, "North Central Railway (NCR)", 10, midFacilities),
        RailwayStation("Gwalior Junction", "GWL", "Gwalior", "Madhya Pradesh", 26.2156, 78.1820, "North Central Railway (NCR)", 4, midFacilities),
        RailwayStation("VGL Jhansi Junction", "VGLJ", "Jhansi", "Uttar Pradesh", 25.4484, 78.5582, "North Central Railway (NCR)", 8, midFacilities),
        RailwayStation("Bhopal Junction", "BPL", "Bhopal", "Madhya Pradesh", 23.2689, 77.4126, "West Central Railway (WCR)", 6, majorFacilities),
        RailwayStation("Kanpur Central", "CNB", "Kanpur", "Uttar Pradesh", 26.4539, 80.3510, "North Central Railway (NCR)", 10, majorFacilities),
        RailwayStation("Prayagraj Junction", "PRYJ", "Prayagraj", "Uttar Pradesh", 25.4452, 81.8295, "North Central Railway (NCR)", 10, majorFacilities),
        RailwayStation("Varanasi Junction", "BSB", "Varanasi", "Uttar Pradesh", 25.3266, 82.9866, "Northern Railway (NR)", 9, majorFacilities),
        RailwayStation("Pt DD Upadhyaya Jn", "DDU", "Mughalsarai", "Uttar Pradesh", 25.2768, 83.1205, "East Central Railway (ECR)", 8, midFacilities),
        RailwayStation("Dhanbad Junction", "DHN", "Dhanbad", "Jharkhand", 23.7905, 86.4293, "East Central Railway (ECR)", 7, midFacilities),
        RailwayStation("Howrah Junction", "HWH", "Howrah", "West Bengal", 22.5839, 88.3426, "Eastern Railway (ER)", 23, majorFacilities),
        RailwayStation("Sealdah", "SDAH", "Kolkata", "West Bengal", 22.5675, 88.3712, "Eastern Railway (ER)", 21, majorFacilities),
        RailwayStation("Jaipur Junction", "JP", "Jaipur", "Rajasthan", 26.9196, 75.7878, "North Western Railway (NWR)", 7, majorFacilities),
        RailwayStation("Ajmer Junction", "AII", "Ajmer", "Rajasthan", 26.4567, 74.6378, "North Western Railway (NWR)", 5, midFacilities),
        RailwayStation("Lucknow Charbagh", "LKO", "Lucknow", "Uttar Pradesh", 26.8318, 80.9191, "Northern Railway (NR)", 9, majorFacilities),
        RailwayStation("Nagpur Junction", "NGP", "Nagpur", "Maharashtra", 21.1520, 79.0886, "Central Railway (CR)", 8, majorFacilities),
        RailwayStation("Vijayawada Junction", "BZA", "Vijayawada", "Andhra Pradesh", 16.5186, 80.6200, "South Central Railway (SCR)", 10, majorFacilities),
        RailwayStation("Chennai Central", "MAS", "Chennai", "Tamil Nadu", 13.0827, 80.2757, "Southern Railway (SR)", 17, majorFacilities),
        RailwayStation("Bengaluru City", "SBC", "Bengaluru", "Karnataka", 12.9781, 77.5696, "South Western Railway (SWR)", 10, majorFacilities),
        RailwayStation("Gandhinagar Capital", "GNC", "Gandhinagar", "Gujarat", 23.2241, 72.6285, "Western Railway (WR)", 3, midFacilities),
        RailwayStation("Gurgaon", "GGN", "Gurugram", "Haryana", 28.4902, 77.0113, "Northern Railway (NR)", 3, midFacilities),
        RailwayStation("Alwar", "AWR", "Alwar", "Rajasthan", 27.5529, 76.6346, "North Western Railway (NWR)", 3, midFacilities),
        RailwayStation("Palanpur", "PNU", "Palanpur", "Gujarat", 24.1725, 72.4290, "Western Railway (WR)", 3, midFacilities),
        RailwayStation("Abu Road", "ABR", "Abu Road", "Rajasthan", 24.4774, 72.7850, "North Western Railway (NWR)", 3, midFacilities)
    )

    val byCode: Map<String, RailwayStation> = stations.associateBy { it.code }

    fun get(code: String): RailwayStation =
        byCode[code] ?: error("Unknown sample station code: $code")

    val popularStationCodes = listOf("NDLS", "MMCT", "CSMT", "HWH", "MAS", "SBC", "ADI", "JP", "BSB", "LKO")

    fun buildSampleScheduleFor(stationCode: String): List<StationScheduleEntry> {
        val relevant = MockTrainData.routes
            .mapNotNull { route ->
                val stop = route.stops.firstOrNull { it.station.code == stationCode } ?: return@mapNotNull null
                val train = MockTrainData.trains.firstOrNull { it.trainNumber == route.trainNumber } ?: return@mapNotNull null
                StationScheduleEntry(
                    trainNumber = train.trainNumber,
                    trainName = train.trainName,
                    originCode = train.source.code,
                    destinationCode = train.destination.code,
                    arrivalTime = stop.arrivalTime,
                    departureTime = stop.departureTime,
                    platform = stop.platform,
                    delayMinutes = train.delayMinutes,
                    isSampleData = true
                )
            }
        return relevant
    }
}
