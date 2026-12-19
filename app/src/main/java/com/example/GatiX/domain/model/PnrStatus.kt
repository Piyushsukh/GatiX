package com.gatix.domain.model

enum class ChartStatus(val label: String) {
    NOT_PREPARED("Chart Not Prepared"),
    PARTIAL("Partial Chart Prepared"),
    PREPARED("Chart Prepared")
}

data class PassengerPnrDetail(
    val index: Int,
    val bookingStatus: String,
    val currentStatus: String,
    val coach: String?,
    val berth: String?
)

data class PnrStatus(
    val pnrNumber: String,
    val trainNumber: String,
    val trainName: String,
    val journeyDate: String,
    val boardingStation: RailwayStation,
    val destinationStation: RailwayStation,
    val travelClass: CoachType,
    val chartStatus: ChartStatus,
    val passengers: List<PassengerPnrDetail>,
    val dataStatus: DataSourceStatus = DataSourceStatus.SAMPLE_DATA
)
