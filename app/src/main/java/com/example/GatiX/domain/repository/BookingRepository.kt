package com.gatix.domain.repository

import com.gatix.domain.model.DemoBooking
import kotlinx.coroutines.flow.Flow

interface BookingRepository {
    fun observeBookings(): Flow<List<DemoBooking>>
    suspend fun saveDemoBooking(booking: DemoBooking)
}
