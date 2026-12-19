package com.gatix.data.local.mock

import com.gatix.domain.model.AppNotification
import com.gatix.domain.model.ChartStatus
import com.gatix.domain.model.Coach
import com.gatix.domain.model.CoachType
import com.gatix.domain.model.DataSourceStatus
import com.gatix.domain.model.DayOfWeekShort
import com.gatix.domain.model.GeoPoint
import com.gatix.domain.model.NotificationCategory
import com.gatix.domain.model.PassengerPnrDetail
import com.gatix.domain.model.PnrStatus
import com.gatix.domain.model.PopularRoute
import com.gatix.domain.model.RailwayAnnouncement
import com.gatix.domain.model.Train
import com.gatix.domain.model.TrainComposition
import com.gatix.domain.model.TrainRoute
import com.gatix.domain.model.TrainRunningState
import com.gatix.domain.model.TrainStop
import com.gatix.domain.model.TrainType
import com.gatix.domain.model.TravelClassInfo

object MockTrainData {

    private val daily = DayOfWeekShort.entries.toSet()
    private val exceptSun = daily - DayOfWeekShort.SUN
    private val exceptThu = daily - DayOfWeekShort.THU
    private val exceptWed = daily - DayOfWeekShort.WED

    private fun s(code: String) = MockStationData.get(code)

    val trains: List<Train> = listOf(
        Train(
            trainNumber = "12951",
            trainName = "Mumbai Tejas Rajdhani Express",
            trainType = TrainType.RAJDHANI,
            source = s("MMCT"),
            destination = s("NDLS"),
            departureTime = "17:00",
            arrivalTime = "08:32",
            durationMinutes = 932,
            distanceKm = 1384,
            runningDays = daily,
            availableClasses = listOf(
                TravelClassInfo(CoachType.A3, 2875, "Sample: Available"),
                TravelClassInfo(CoachType.A2, 4050, "Sample: RAC 12"),
                TravelClassInfo(CoachType.A1, 5120, "Sample: Available")
            ),
            runningState = TrainRunningState.LIVE,
            delayMinutes = 0,
            dataStatus = DataSourceStatus.SIMULATED,
            averageSpeedKmh = 89,
            maxPermittedSpeedKmh = 140,
            pantryAvailable = true,
            description = "Premium overnight Rajdhani connecting Mumbai Central and New Delhi along the Western trunk corridor."
        ),
        Train(
            trainNumber = "12952",
            trainName = "New Delhi – Mumbai Rajdhani Express",
            trainType = TrainType.RAJDHANI,
            source = s("NDLS"),
            destination = s("MMCT"),
            departureTime = "16:55",
            arrivalTime = "08:35",
            durationMinutes = 940,
            distanceKm = 1384,
            runningDays = daily,
            availableClasses = listOf(
                TravelClassInfo(CoachType.A3, 2875, "Sample: Available"),
                TravelClassInfo(CoachType.A2, 4050, "Sample: Available"),
                TravelClassInfo(CoachType.A1, 5120, "Sample: WL 4")
            ),
            runningState = TrainRunningState.LIVE,
            delayMinutes = 12,
            dataStatus = DataSourceStatus.SIMULATED,
            averageSpeedKmh = 88,
            maxPermittedSpeedKmh = 140,
            pantryAvailable = true,
            description = "Iconic southbound Rajdhani Express linking the national capital with Mumbai Central."
        ),
        Train(
            trainNumber = "22436",
            trainName = "Vande Bharat Express",
            trainType = TrainType.VANDE_BHARAT,
            source = s("NDLS"),
            destination = s("BSB"),
            departureTime = "06:00",
            arrivalTime = "14:00",
            durationMinutes = 480,
            distanceKm = 759,
            runningDays = exceptThu,
            availableClasses = listOf(
                TravelClassInfo(CoachType.CC, 1750, "Sample: Available"),
                TravelClassInfo(CoachType.EC, 3305, "Sample: Available")
            ),
            runningState = TrainRunningState.LIVE,
            delayMinutes = 0,
            dataStatus = DataSourceStatus.SIMULATED,
            averageSpeedKmh = 95,
            maxPermittedSpeedKmh = 160,
            pantryAvailable = true,
            description = "Semi-high-speed daytime EMU trainset running between New Delhi and Varanasi via Kanpur and Prayagraj."
        ),
        Train(
            trainNumber = "12002",
            trainName = "Bhopal Shatabdi Express",
            trainType = TrainType.SHATABDI,
            source = s("NDLS"),
            destination = s("BPL"),
            departureTime = "06:00",
            arrivalTime = "14:40",
            durationMinutes = 520,
            distanceKm = 707,
            runningDays = daily,
            availableClasses = listOf(
                TravelClassInfo(CoachType.CC, 1520, "Sample: Available"),
                TravelClassInfo(CoachType.EC, 2890, "Sample: Limited")
            ),
            runningState = TrainRunningState.ON_TIME,
            delayMinutes = 0,
            dataStatus = DataSourceStatus.SAMPLE_DATA,
            averageSpeedKmh = 82,
            maxPermittedSpeedKmh = 150,
            pantryAvailable = true,
            description = "Flagship high-speed Shatabdi corridor serving Agra, Gwalior, Jhansi, and Bhopal."
        ),
        Train(
            trainNumber = "12301",
            trainName = "Howrah Rajdhani Express",
            trainType = TrainType.RAJDHANI,
            source = s("HWH"),
            destination = s("NDLS"),
            departureTime = "16:50",
            arrivalTime = "10:05",
            durationMinutes = 1035,
            distanceKm = 1447,
            runningDays = exceptSun,
            availableClasses = listOf(
                TravelClassInfo(CoachType.A3, 2990, "Sample: WL 8"),
                TravelClassInfo(CoachType.A2, 4210, "Sample: Available"),
                TravelClassInfo(CoachType.A1, 5260, "Sample: Available")
            ),
            runningState = TrainRunningState.DELAYED,
            delayMinutes = 24,
            dataStatus = DataSourceStatus.SIMULATED,
            averageSpeedKmh = 84,
            maxPermittedSpeedKmh = 140,
            pantryAvailable = true,
            description = "Historic first Rajdhani corridor connecting Howrah (Kolkata) and New Delhi via Dhanbad and Kanpur."
        ),
        Train(
            trainNumber = "12622",
            trainName = "Tamil Nadu Express",
            trainType = TrainType.SUPERFAST,
            source = s("NDLS"),
            destination = s("MAS"),
            departureTime = "21:05",
            arrivalTime = "06:35",
            durationMinutes = 2010,
            distanceKm = 2182,
            runningDays = daily,
            availableClasses = listOf(
                TravelClassInfo(CoachType.SL, 815, "Sample: Available"),
                TravelClassInfo(CoachType.A3, 2110, "Sample: RAC 6"),
                TravelClassInfo(CoachType.A2, 3045, "Sample: Available"),
                TravelClassInfo(CoachType.A1, 5180, "Sample: Limited")
            ),
            runningState = TrainRunningState.LIVE,
            delayMinutes = 18,
            dataStatus = DataSourceStatus.SAMPLE_DATA,
            averageSpeedKmh = 65,
            maxPermittedSpeedKmh = 130,
            pantryAvailable = true,
            description = "Legendary north–south Grand Trunk superfast service linking New Delhi with Chennai Central."
        ),
        Train(
            trainNumber = "12260",
            trainName = "Bikaner – Sealdah Duronto",
            trainType = TrainType.DURONTO,
            source = s("NDLS"),
            destination = s("SDAH"),
            departureTime = "19:45",
            arrivalTime = "12:55",
            durationMinutes = 1030,
            distanceKm = 1453,
            runningDays = setOf(DayOfWeekShort.MON, DayOfWeekShort.TUE, DayOfWeekShort.THU, DayOfWeekShort.FRI),
            availableClasses = listOf(
                TravelClassInfo(CoachType.E3, 2580, "Sample: Available"),
                TravelClassInfo(CoachType.A3, 2790, "Sample: Available"),
                TravelClassInfo(CoachType.A2, 3890, "Sample: Available")
            ),
            runningState = TrainRunningState.ON_TIME,
            delayMinutes = 0,
            dataStatus = DataSourceStatus.SAMPLE_DATA,
            averageSpeedKmh = 85,
            maxPermittedSpeedKmh = 130,
            pantryAvailable = true,
            description = "Limited-stop overnight Duronto Express between the Delhi and Kolkata regions."
        ),
        Train(
            trainNumber = "20901",
            trainName = "Mumbai – Gandhinagar Vande Bharat",
            trainType = TrainType.VANDE_BHARAT,
            source = s("MMCT"),
            destination = s("GNC"),
            departureTime = "06:00",
            arrivalTime = "12:25",
            durationMinutes = 385,
            distanceKm = 522,
            runningDays = exceptWed,
            availableClasses = listOf(
                TravelClassInfo(CoachType.CC, 1420, "Sample: Available"),
                TravelClassInfo(CoachType.EC, 2630, "Sample: Available")
            ),
            runningState = TrainRunningState.ON_TIME,
            delayMinutes = 0,
            dataStatus = DataSourceStatus.SAMPLE_DATA,
            averageSpeedKmh = 81,
            maxPermittedSpeedKmh = 160,
            pantryAvailable = true,
            description = "Modern Western corridor Vande Bharat trainset serving Surat, Vadodara, Ahmedabad, and Gandhinagar."
        ),
        Train(
            trainNumber = "12957",
            trainName = "Swarna Jayanti Rajdhani",
            trainType = TrainType.RAJDHANI,
            source = s("ADI"),
            destination = s("NDLS"),
            departureTime = "19:05",
            arrivalTime = "07:30",
            durationMinutes = 745,
            distanceKm = 934,
            runningDays = daily,
            availableClasses = listOf(
                TravelClassInfo(CoachType.A3, 2195, "Sample: Available"),
                TravelClassInfo(CoachType.A2, 3140, "Sample: Available"),
                TravelClassInfo(CoachType.A1, 3980, "Sample: Limited")
            ),
            runningState = TrainRunningState.ON_TIME,
            delayMinutes = 0,
            dataStatus = DataSourceStatus.SAMPLE_DATA,
            averageSpeedKmh = 75,
            maxPermittedSpeedKmh = 130,
            pantryAvailable = true,
            description = "Overnight Rajdhani service linking Ahmedabad with New Delhi via Abu Road and Jaipur."
        ),
        Train(
            trainNumber = "12015",
            trainName = "Ajmer Shatabdi Express",
            trainType = TrainType.SHATABDI,
            source = s("NDLS"),
            destination = s("AII"),
            departureTime = "06:10",
            arrivalTime = "12:55",
            durationMinutes = 405,
            distanceKm = 442,
            runningDays = daily,
            availableClasses = listOf(
                TravelClassInfo(CoachType.CC, 1085, "Sample: Available"),
                TravelClassInfo(CoachType.EC, 2060, "Sample: Available")
            ),
            runningState = TrainRunningState.ESTIMATED,
            delayMinutes = 5,
            dataStatus = DataSourceStatus.SAMPLE_DATA,
            averageSpeedKmh = 66,
            maxPermittedSpeedKmh = 130,
            pantryAvailable = true,
            description = "Popular daytime Shatabdi service from New Delhi through Gurugram, Alwar, and Jaipur to Ajmer."
        )
    )

    val routes: List<TrainRoute> = listOf(
        route("12951", listOf(
            stop("MMCT", null, "17:00", 0, 0, 1, "1", 0),
            stop("BVI", "17:22", "17:24", 2, 30, 1, "6", 1),
            stop("ST", "19:43", "19:48", 5, 263, 1, "1", 2),
            stop("BRC", "21:16", "21:26", 10, 393, 1, "2", 3),
            stop("RTM", "00:25", "00:28", 3, 653, 2, "4", 4),
            stop("KOTA", "03:15", "03:25", 10, 920, 2, "2", 5),
            stop("NDLS", "08:32", null, 0, 1384, 2, "3", 6)
        )),
        route("12952", listOf(
            stop("NDLS", null, "16:55", 0, 0, 1, "3", 0),
            stop("KOTA", "21:30", "21:40", 10, 464, 1, "1", 1),
            stop("RTM", "00:30", "00:33", 3, 731, 2, "5", 2),
            stop("BRC", "03:45", "03:55", 10, 991, 2, "1", 3),
            stop("ST", "05:13", "05:18", 5, 1121, 2, "2", 4),
            stop("BVI", "07:48", "07:50", 2, 1354, 2, "7", 5),
            stop("MMCT", "08:35", null, 0, 1384, 2, "2", 6)
        )),
        route("22436", listOf(
            stop("NDLS", null, "06:00", 0, 0, 1, "16", 0),
            stop("CNB", "10:08", "10:10", 2, 440, 1, "1", 1),
            stop("PRYJ", "12:08", "12:10", 2, 634, 1, "6", 2),
            stop("BSB", "14:00", null, 0, 759, 1, "4", 3)
        )),
        route("12002", listOf(
            stop("NDLS", null, "06:00", 0, 0, 1, "1", 0),
            stop("MTJ", "07:19", "07:20", 1, 141, 1, "2", 1),
            stop("AGC", "07:50", "07:55", 5, 195, 1, "1", 2),
            stop("GWL", "09:23", "09:28", 5, 313, 1, "1", 3),
            stop("VGLJ", "10:40", "10:48", 8, 411, 1, "2", 4),
            stop("BPL", "14:40", null, 0, 707, 1, "1", 5)
        )),
        route("12301", listOf(
            stop("HWH", null, "16:50", 0, 0, 1, "9", 0),
            stop("DHN", "19:55", "20:00", 5, 259, 1, "2", 1),
            stop("DDU", "00:55", "01:05", 10, 661, 2, "4", 2),
            stop("PRYJ", "02:43", "02:45", 2, 814, 2, "1", 3),
            stop("CNB", "04:50", "04:55", 5, 1007, 2, "3", 4),
            stop("NDLS", "10:05", null, 0, 1447, 2, "16", 5)
        )),
        route("12622", listOf(
            stop("NDLS", null, "21:05", 0, 0, 1, "2", 0),
            stop("AGC", "23:25", "23:27", 2, 195, 1, "2", 1),
            stop("GWL", "01:13", "01:15", 2, 313, 2, "1", 2),
            stop("VGLJ", "02:40", "02:48", 8, 411, 2, "3", 3),
            stop("BPL", "06:40", "06:50", 10, 707, 2, "2", 4),
            stop("NGP", "13:05", "13:15", 10, 1094, 2, "1", 5),
            stop("BZA", "23:05", "23:15", 10, 1751, 2, "6", 6),
            stop("MAS", "06:35", null, 0, 2182, 3, "5", 7)
        )),
        route("12260", listOf(
            stop("NDLS", null, "19:45", 0, 0, 1, "10", 0),
            stop("CNB", "00:25", "00:30", 5, 440, 2, "5", 1),
            stop("DDU", "04:05", "04:15", 10, 786, 2, "3", 2),
            stop("DHN", "08:50", "08:55", 5, 1188, 2, "1", 3),
            stop("SDAH", "12:55", null, 0, 1453, 2, "11", 4)
        )),
        route("20901", listOf(
            stop("MMCT", null, "06:00", 0, 0, 1, "2", 0),
            stop("BVI", "06:22", "06:24", 2, 30, 1, "7", 1),
            stop("ST", "08:40", "08:43", 3, 263, 1, "1", 2),
            stop("BRC", "10:13", "10:16", 3, 393, 1, "1", 3),
            stop("ADI", "11:25", "11:35", 10, 493, 1, "1", 4),
            stop("GNC", "12:25", null, 0, 522, 1, "2", 5)
        )),
        route("12957", listOf(
            stop("ADI", null, "19:05", 0, 0, 1, "1", 0),
            stop("PNU", "21:35", "21:37", 2, 133, 1, "1", 1),
            stop("ABR", "22:25", "22:35", 10, 186, 1, "2", 2),
            stop("JP", "02:40", "02:50", 10, 626, 2, "1", 3),
            stop("GGN", "06:40", "06:42", 2, 903, 2, "2", 4),
            stop("NDLS", "07:30", null, 0, 934, 2, "2", 5)
        )),
        route("12015", listOf(
            stop("NDLS", null, "06:10", 0, 0, 1, "1", 0),
            stop("GGN", "06:42", "06:44", 2, 31, 1, "1", 1),
            stop("AWR", "08:23", "08:26", 3, 157, 1, "1", 2),
            stop("JP", "10:35", "10:40", 5, 308, 1, "3", 3),
            stop("AII", "12:55", null, 0, 442, 1, "1", 4)
        ))
    )

    val routesByTrain: Map<String, TrainRoute> = routes.associateBy { it.trainNumber }

    val compositions: Map<String, TrainComposition> = mapOf(
        "12951" to rajdhaniComposition("12951"),
        "12952" to rajdhaniComposition("12952"),
        "12301" to rajdhaniComposition("12301"),
        "12957" to rajdhaniComposition("12957"),
        "22436" to vandeBharatComposition("22436"),
        "20901" to vandeBharatComposition("20901"),
        "12002" to shatabdiComposition("12002"),
        "12015" to shatabdiComposition("12015"),
        "12622" to expressComposition("12622"),
        "12260" to durontoComposition("12260")
    )

    val popularRoutes: List<PopularRoute> = listOf(
        PopularRoute(s("NDLS"), s("MMCT"), "2+ sample trains", "15h 32m", "Western Trunk Corridor"),
        PopularRoute(s("NDLS"), s("BSB"), "Vande Bharat", "8h 00m", "Heritage Express"),
        PopularRoute(s("NDLS"), s("HWH"), "Rajdhani & Duronto", "17h 10m", "Eastern Mainline"),
        PopularRoute(s("MMCT"), s("ADI"), "Vande Bharat", "5h 25m", "High-Speed West"),
        PopularRoute(s("NDLS"), s("BPL"), "Shatabdi & SF", "8h 40m", "Central Corridor")
    )

    val announcements: List<RailwayAnnouncement> = listOf(
        RailwayAnnouncement(
            id = "ann_1",
            title = "Sample Data Mode Active",
            message = "All schedules, live tracking positions, fares, and PNR results shown in this build use illustrative local sample data until the Spring Boot backend is connected.",
            tag = "DEMO",
            timestampLabel = "System notice"
        ),
        RailwayAnnouncement(
            id = "ann_2",
            title = "Simulated Tracking Notice",
            message = "Train movement on the Live Tracking map is smoothly animated along sample station coordinates and does not represent real-time GPS telemetry.",
            tag = "SIMULATED",
            timestampLabel = "Info"
        ),
        RailwayAnnouncement(
            id = "ann_3",
            title = "Official Booking Handoff",
            message = "GatiX does not scrape or automate IRCTC. Ticket booking inside this preview is a clearly labelled demo workflow.",
            tag = "POLICY",
            timestampLabel = "Advisory"
        )
    )

    val samplePnrs: Map<String, PnrStatus> = mapOf(
        "1234567890" to PnrStatus(
            pnrNumber = "1234567890",
            trainNumber = "12951",
            trainName = "Mumbai Tejas Rajdhani Express",
            journeyDate = "Sample: 24 Dec 2026",
            boardingStation = s("MMCT"),
            destinationStation = s("NDLS"),
            travelClass = CoachType.A3,
            chartStatus = ChartStatus.PREPARED,
            passengers = listOf(
                PassengerPnrDetail(1, "CNF / B4 / 32", "CNF", "B4", "32 (Side Upper)"),
                PassengerPnrDetail(2, "CNF / B4 / 31", "CNF", "B4", "31 (Side Lower)")
            ),
            dataStatus = DataSourceStatus.SAMPLE_DATA
        ),
        "9876543210" to PnrStatus(
            pnrNumber = "9876543210",
            trainNumber = "22436",
            trainName = "Vande Bharat Express",
            journeyDate = "Sample: 28 Dec 2026",
            boardingStation = s("NDLS"),
            destinationStation = s("BSB"),
            travelClass = CoachType.CC,
            chartStatus = ChartStatus.NOT_PREPARED,
            passengers = listOf(
                PassengerPnrDetail(1, "CNF / C5 / 44", "CNF", "C5", "44 (Window)"),
                PassengerPnrDetail(2, "RAC / 14", "RAC 6", null, null)
            ),
            dataStatus = DataSourceStatus.SAMPLE_DATA
        )
    )

    val initialNotifications: List<AppNotification> = listOf(
        AppNotification(
            id = "n1",
            title = "Demo: 12952 Delayed by 12 min",
            body = "Simulated update — 12952 Rajdhani Express is shown as running 12 min behind schedule near Kota Jn.",
            category = NotificationCategory.DELAY,
            timestampLabel = "5m ago",
            isRead = false,
            relatedTrainNumber = "12952"
        ),
        AppNotification(
            id = "n2",
            title = "Demo: Journey Reminder",
            body = "Sample reminder for 22436 Vande Bharat Express departing New Delhi (NDLS) at 06:00.",
            category = NotificationCategory.REMINDER,
            timestampLabel = "1h ago",
            isRead = false,
            relatedTrainNumber = "22436"
        ),
        AppNotification(
            id = "n3",
            title = "Demo: Sample PNR Updated",
            body = "Sample PNR 1234567890 shows chart prepared status in the mock dataset.",
            category = NotificationCategory.PNR_UPDATE,
            timestampLabel = "3h ago",
            isRead = true,
            relatedTrainNumber = "12951"
        ),
        AppNotification(
            id = "n4",
            title = "Demo: Approaching Upcoming Station",
            body = "Simulated alert — 12951 approaching Vadodara Junction (BRC).",
            category = NotificationCategory.UPCOMING_STATION,
            timestampLabel = "Yesterday",
            isRead = true,
            relatedTrainNumber = "12951"
        )
    )

    private fun stop(
        code: String,
        arr: String?,
        dep: String?,
        halt: Int,
        dist: Int,
        day: Int,
        platform: String,
        seq: Int
    ) = TrainStop(
        station = s(code),
        arrivalTime = arr,
        departureTime = dep,
        haltMinutes = halt,
        distanceFromSourceKm = dist,
        journeyDay = day,
        platform = platform,
        stopSequence = seq
    )

    private fun route(trainNo: String, stops: List<TrainStop>) = TrainRoute(
        trainNumber = trainNo,
        stops = stops,
        polylinePoints = stops.map { GeoPoint(it.station.latitude, it.station.longitude) },
        isSampleData = true
    )

    private fun rajdhaniComposition(trainNo: String) = TrainComposition(
        trainNumber = trainNo,
        locomotivePosition = "Front (Position 1)",
        coaches = buildList {
            add(Coach("LOCO", CoachType.LOCO, 1, "WAP-7 class hauling engine (illustrative)", null, true))
            add(Coach("EOG1", CoachType.EOG, 2, "End-on generator power car", null, true))
            add(Coach("H1", CoachType.A1, 3, "First AC cabins & coupes", 24))
            add(Coach("A1", CoachType.A2, 4, "AC 2-Tier sleeper", 52))
            add(Coach("A2", CoachType.A2, 5, "AC 2-Tier sleeper", 52))
            add(Coach("A3", CoachType.A2, 6, "AC 2-Tier sleeper", 52))
            add(Coach("PC", CoachType.PC, 7, "Onboard pantry & kitchen car", null, true))
            (1..8).forEach { i ->
                add(Coach("B$i", CoachType.A3, 7 + i, "AC 3-Tier sleeper", 72))
            }
            add(Coach("EOG2", CoachType.EOG, 16, "Rear generator & guard car", null, true))
        }
    )

    private fun vandeBharatComposition(trainNo: String) = TrainComposition(
        trainNumber = trainNo,
        locomotivePosition = "Distributed EMU (Nose cabs at both ends)",
        coaches = buildList {
            add(Coach("C1", CoachType.CC, 1, "Driving Trailer AC Chair Car", 44))
            (2..7).forEach { i -> add(Coach("C$i", CoachType.CC, i, "AC Chair Car", 78)) }
            add(Coach("E1", CoachType.EC, 8, "Executive Chair Car (rotating seats)", 52))
            add(Coach("E2", CoachType.EC, 9, "Executive Chair Car (rotating seats)", 52))
            (8..13).forEachIndexed { idx, c -> add(Coach("C$c", CoachType.CC, 10 + idx, "AC Chair Car", 78)) }
            add(Coach("C14", CoachType.CC, 16, "Rear Driving Trailer AC Chair Car", 44))
        },
        note = "Illustrative 16-car Vande Bharat trainset formation (no standalone locomotive)."
    )

    private fun shatabdiComposition(trainNo: String) = TrainComposition(
        trainNumber = trainNo,
        locomotivePosition = "Front (Position 1)",
        coaches = buildList {
            add(Coach("LOCO", CoachType.LOCO, 1, "WAP-5 class hauling engine (illustrative)", null, true))
            add(Coach("EOG1", CoachType.EOG, 2, "Generator car", null, true))
            add(Coach("E1", CoachType.EC, 3, "Executive Chair Car", 56))
            (1..9).forEach { i -> add(Coach("C$i", CoachType.CC, 3 + i, "AC Chair Car", 78)) }
            add(Coach("EOG2", CoachType.EOG, 13, "Rear generator car", null, true))
        }
    )

    private fun durontoComposition(trainNo: String) = TrainComposition(
        trainNumber = trainNo,
        locomotivePosition = "Front (Position 1)",
        coaches = buildList {
            add(Coach("LOCO", CoachType.LOCO, 1, "WAP-7 class hauling engine (illustrative)", null, true))
            add(Coach("EOG1", CoachType.EOG, 2, "Generator car", null, true))
            add(Coach("A1", CoachType.A2, 3, "AC 2-Tier", 52))
            add(Coach("A2", CoachType.A2, 4, "AC 2-Tier", 52))
            add(Coach("PC", CoachType.PC, 5, "Pantry Car", null, true))
            add(Coach("M1", CoachType.E3, 6, "AC 3-Tier Economy", 83))
            (1..6).forEach { i -> add(Coach("B$i", CoachType.A3, 6 + i, "AC 3-Tier", 72)) }
            add(Coach("EOG2", CoachType.EOG, 13, "Rear generator car", null, true))
        }
    )

    private fun expressComposition(trainNo: String) = TrainComposition(
        trainNumber = trainNo,
        locomotivePosition = "Front (Position 1)",
        coaches = listOf(
            Coach("LOCO", CoachType.LOCO, 1, "WAP-7 class hauling engine (illustrative)", null, true),
            Coach("SLR1", CoachType.SLR, 2, "Guard & Luggage Brake Van", null, true),
            Coach("GEN1", CoachType.GEN, 3, "Unreserved General seating", 90),
            Coach("GEN2", CoachType.GEN, 4, "Unreserved General seating", 90),
            Coach("H1", CoachType.A1, 5, "First AC", 24),
            Coach("A1", CoachType.A2, 6, "AC 2-Tier", 52),
            Coach("B1", CoachType.A3, 7, "AC 3-Tier", 72),
            Coach("B2", CoachType.A3, 8, "AC 3-Tier", 72),
            Coach("PC", CoachType.PC, 9, "Pantry Car", null, true),
            Coach("S1", CoachType.SL, 10, "Sleeper", 80),
            Coach("S2", CoachType.SL, 11, "Sleeper", 80),
            Coach("S3", CoachType.SL, 12, "Sleeper", 80),
            Coach("S4", CoachType.SL, 13, "Sleeper", 80),
            Coach("GEN3", CoachType.GEN, 14, "Unreserved General seating", 90),
            Coach("SLR2", CoachType.SLR, 15, "Rear Guard & Luggage Van", null, true)
        )
    )
}
