package com.example.a211440_faizuddin_drnorizal_project2

import android.content.Context
import com.google.firebase.FirebaseApp
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow

class CommunityRepository(private val context: Context) {

    val isConfigured: Boolean
        get() = FirebaseApp.getApps(context).isNotEmpty()

    private val collection
        get() = FirebaseFirestore.getInstance().collection("community_posts")

    fun posts(): Flow<List<CommunityPost>> = callbackFlow {
        val registration = collection
            .orderBy("createdAt", Query.Direction.DESCENDING)
            .limit(50)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                } else if (snapshot != null) {
                    trySend(snapshot.documents.map { doc ->
                        CommunityPost(
                            id = doc.id,
                            kind = doc.getString("kind").orEmpty(),
                            title = doc.getString("title").orEmpty(),
                            detail = doc.getString("detail").orEmpty(),
                            author = doc.getString("author").orEmpty(),
                            state = doc.getString("state").orEmpty(),
                            createdAt = doc.getLong("createdAt") ?: 0L
                        )
                    })
                }
            }
        awaitClose { registration.remove() }
    }

    fun add(post: CommunityPost, onSuccess: () -> Unit, onError: (Exception) -> Unit) {
        val data = mapOf(
            "kind" to post.kind,
            "title" to post.title.take(100),
            "detail" to post.detail.take(500),
            "author" to post.author.take(50),
            "state" to post.state,
            "createdAt" to post.createdAt
        )
        collection.add(data)
            .addOnSuccessListener { onSuccess() }
            .addOnFailureListener { onError(it) }
    }
}
