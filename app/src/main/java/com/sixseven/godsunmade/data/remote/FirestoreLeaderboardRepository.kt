package com.sixseven.godsunmade.data.remote

import android.content.Context
import com.google.firebase.FirebaseApp
import com.google.firebase.FirebaseOptions
import com.google.firebase.firestore.FieldPath
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.MetadataChanges
import com.google.firebase.firestore.Query
import com.sixseven.godsunmade.R
import com.sixseven.godsunmade.data.model.Player
import com.sixseven.godsunmade.data.repository.LeaderboardRepository
import com.sixseven.godsunmade.data.repository.LeaderboardSnapshot
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.first
import java.io.IOException

class FirestoreLeaderboardRepository(context: Context) : LeaderboardRepository {
    private val appContext = context.applicationContext
    private val database: FirebaseFirestore by lazy {
        // Explicit options avoid coupling this app to the game's Unity packages.
        val appId = appContext.getString(R.string.firebase_ranking_app_id)
        check(appId.contains(":android:")) { "Falta registrar esta aplicación Android en Firebase." }
        val app = FirebaseApp.getApps(appContext).firstOrNull { it.name == "ranking" }
            ?: FirebaseApp.initializeApp(appContext, FirebaseOptions.Builder()
                .setProjectId("gods-unmade")
                .setApplicationId(appId)
                .setApiKey(appContext.getString(R.string.firebase_ranking_api_key))
                .build(), "ranking")
        FirebaseFirestore.getInstance(app)
    }

    override fun observePlayers(): Flow<LeaderboardSnapshot> = callbackFlow {
        val listener = database.collection("leaderboard")
            .orderBy("timeMs", Query.Direction.ASCENDING)
            .orderBy(FieldPath.documentId(), Query.Direction.ASCENDING)
            .limit(100)
            .addSnapshotListener(MetadataChanges.INCLUDE) { snapshot, error ->
                if (error != null) {
                    close(IOException("No se pudo consultar el ranking global. Revisa la conexión y vuelve a intentar.", error))
                } else if (snapshot != null) {
                    val players = LeaderboardMapper.map(snapshot.documents.map { it.id to (it.data ?: emptyMap()) })
                    trySend(LeaderboardSnapshot(players, snapshot.metadata.isFromCache))
                }
            }
        awaitClose { listener.remove() }
    }

    override suspend fun getPlayers(): List<Player> = observePlayers().first().players
}
