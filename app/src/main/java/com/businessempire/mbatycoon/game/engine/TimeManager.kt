package com.businessempire.mbatycoon.game.engine

import com.businessempire.mbatycoon.core.domain.models.GameSpeed
import com.businessempire.mbatycoon.core.domain.models.Season
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.datetime.*
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TimeManager @Inject constructor() {
    private val _currentDate = MutableStateFlow(
        LocalDateTime(2024, 1, 1, 0, 0, 0)
    )
    val currentDate: StateFlow<LocalDateTime> = _currentDate.asStateFlow()

    private val _gameSpeed = MutableStateFlow(GameSpeed.NORMAL)
    val gameSpeed: StateFlow<GameSpeed> = _gameSpeed.asStateFlow()

    private val _isPaused = MutableStateFlow(false)
    val isPaused: StateFlow<Boolean> = _isPaused.asStateFlow()

    fun advance(hours: Int = 24) {
        if (!_isPaused.value) {
            _currentDate.value = _currentDate.value.toInstant(TimeZone.UTC)
                .plus(hours, DateTimeUnit.HOUR, TimeZone.UTC)
                .toLocalDateTime(TimeZone.UTC)
        }
    }

    fun setCurrentDate(date: LocalDateTime) {
        _currentDate.value = date
    }

    fun setGameSpeed(speed: GameSpeed) {
        _gameSpeed.value = speed
    }

    fun pause() {
        _isPaused.value = true
    }

    fun resume() {
        _isPaused.value = false
    }

    fun getCurrentSeason(): Season {
        return when (_currentDate.value.monthNumber) {
            in 3..5 -> Season.SPRING
            in 6..8 -> Season.SUMMER
            in 9..11 -> Season.FALL
            else -> Season.WINTER
        }
    }

    fun isEndOfMonth(): Boolean {
        val tomorrow = _currentDate.value.toInstant(TimeZone.UTC)
            .plus(1, DateTimeUnit.DAY, TimeZone.UTC)
            .toLocalDateTime(TimeZone.UTC)
        return tomorrow.dayOfMonth == 1
    }

    fun isEndOfQuarter(): Boolean {
        return _currentDate.value.dayOfMonth == 1 &&
               _currentDate.value.monthNumber % 3 == 1
    }
}