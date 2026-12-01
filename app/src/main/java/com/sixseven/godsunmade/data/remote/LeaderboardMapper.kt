package com.sixseven.godsunmade.data.remote

import com.sixseven.godsunmade.data.model.Player

// Shared contract: positive integer milliseconds; lower is better, IDs break ties.
object LeaderboardMapper {
    fun map(documents: List<Pair<String, Map<String, Any?>>>): List<Player> = documents.mapNotNull { (id, fields) ->
        val playerId = fields["playerId"] as? String ?: return@mapNotNull null
        val name = fields["playerName"] as? String ?: return@mapNotNull null
        val time = fields["timeMs"] as? Long ?: return@mapNotNull null
        val completed = fields["completedAt"] as? String ?: return@mapNotNull null
        if (id != playerId || id.isBlank() || id.length > 128 || '/' in id ||
            name.isBlank() || name.length > 48 || time !in 1L..86_400_000L ||
            completed.isBlank() || completed.length > 40) return@mapNotNull null
        Player(posicion = 0, jugador = name, timeMs = time, playerId = id, completedAt = completed)
    }.groupBy { it.playerId }.map { (_, entries) -> entries.minBy { it.timeMs } }
        .sortedWith(compareBy<Player> { it.timeMs }.thenBy { it.playerId })
        .mapIndexed { index, player -> player.copy(posicion = index + 1) }
}
