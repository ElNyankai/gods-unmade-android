package com.sixseven.godsunmade

import com.sixseven.godsunmade.data.remote.LeaderboardMapper
import org.junit.Assert.*
import org.junit.Test

class LeaderboardMapperTest {
    private fun entry(id: String, time: Any, name: String = id) = id to mapOf<String, Any?>(
        "playerId" to id, "playerName" to name, "timeMs" to time,
        "completedAt" to "2026-11-30T00:00:00Z")

    @Test fun timeWinsAndIdsBreakTies() {
        val rows = LeaderboardMapper.map(listOf(entry("b", 90_000L), entry("a", 90_000L), entry("c", 124_567L)))
        assertEquals(listOf("a", "b", "c"), rows.map { it.playerId })
        assertEquals(listOf(1, 2, 3), rows.map { it.posicion })
    }
    @Test fun ignoresInvalidValuesAndKeepsOneBestPerVisitor() {
        val rows = LeaderboardMapper.map(listOf(entry("a", 99_000L), entry("a", 98_000L), entry("negative", -1L),
            entry("float", 50.5), entry("empty", 30_000L, " "), entry("too-long", 90_000_000L)))
        assertEquals(1, rows.size)
        assertEquals(98_000L, rows.single().timeMs)
    }
}
