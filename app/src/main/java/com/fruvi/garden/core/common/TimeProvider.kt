package com.fruvi.garden.core.common

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter

/** Abstraction over the clock so time-dependent rules (missions, garden) are testable. */
interface TimeProvider {
    fun nowMillis(): Long
    fun zone(): ZoneId

    /** Local calendar day key, e.g. 2026-12-24. Computed fresh each call so time-zone changes apply safely. */
    fun todayKey(): String = dateKey(nowMillis(), zone())

    companion object {
        fun dateKey(millis: Long, zone: ZoneId): String =
            LocalDate.ofInstant(Instant.ofEpochMilli(millis), zone).format(DateTimeFormatter.ISO_LOCAL_DATE)
    }
}

object SystemTimeProvider : TimeProvider {
    override fun nowMillis(): Long = System.currentTimeMillis()
    override fun zone(): ZoneId = ZoneId.systemDefault()
}

class FakeTimeProvider(var now: Long = 1_700_000_000_000L, var zoneId: ZoneId = ZoneId.of("UTC")) : TimeProvider {
    override fun nowMillis(): Long = now
    override fun zone(): ZoneId = zoneId
    fun advanceMinutes(minutes: Long) { now += minutes * 60_000L }
}
