package com.boulderingapp.domain.repository

import com.boulderingapp.domain.model.HomeCalendarData
import kotlinx.coroutines.flow.Flow

// Repozytorium danych ekranu Home (kalendarz treningów oraz seria tygodni)
interface HomeRepository {
    fun getCalendarData(): Flow<HomeCalendarData>
}
