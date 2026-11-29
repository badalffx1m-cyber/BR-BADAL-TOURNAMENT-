package com.example.data

import android.content.Context
import android.net.ConnectivityManager
import android.net.Network
import android.net.NetworkCapabilities
import android.net.NetworkRequest
import android.util.Log
import com.example.R
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.distinctUntilChanged

object FirebaseLazy {
    @Volatile
    private var initAttempted = false

    fun ensureInitialized(context: Context): Boolean {
        val appContext = context.applicationContext
        return try {
            if (FirebaseApp.getApps(appContext).isNotEmpty()) {
                true
            } else if (!initAttempted) {
                initAttempted = true
                FirebaseApp.initializeApp(appContext) != null || FirebaseApp.getApps(appContext).isNotEmpty()
            } else {
                FirebaseApp.getApps(appContext).isNotEmpty()
            }
        } catch (t: Throwable) {
            Log.w("FirebaseLazy", "Firebase not configured or unavailable: ${t.message}")
            false
        }
    }

    fun isAvailable(context: Context): Boolean = ensureInitialized(context)

    fun authOrNull(context: Context): FirebaseAuth? {
        if (!ensureInitialized(context)) return null
        return try {
            Firebase.auth
        } catch (t: Throwable) {
            Log.w("FirebaseLazy", "FirebaseAuth unavailable: ${t.message}")
            null
        }
    }

    fun firestoreOrNull(context: Context): FirebaseFirestore? {
        if (!ensureInitialized(context)) return null
        return try {
            val dbId = runCatching {
                context.applicationContext.getString(R.string.firestore_database_id)
            }.getOrNull().orEmpty()
            if (dbId.isNotBlank()) {
                FirebaseFirestore.getInstance(dbId)
            } else {
                FirebaseFirestore.getInstance()
            }
        } catch (t: Throwable) {
            Log.w("FirebaseLazy", "FirebaseFirestore unavailable: ${t.message}")
            null
        }
    }
}

fun isNetworkCurrentlyAvailable(context: Context): Boolean {
    return try {
        val cm = context.applicationContext.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
            ?: return false
        val activeNetwork = cm.activeNetwork ?: return false
        val caps = cm.getNetworkCapabilities(activeNetwork) ?: return false
        caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
    } catch (_: Throwable) {
        false
    }
}

fun observeNetworkConnectivity(context: Context): Flow<Boolean> = callbackFlow {
    val appContext = context.applicationContext
    val cm = runCatching {
        appContext.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
    }.getOrNull()

    if (cm == null) {
        trySend(false)
        close()
        return@callbackFlow
    }

    trySend(isNetworkCurrentlyAvailable(appContext))

    val callback = object : ConnectivityManager.NetworkCallback() {
        override fun onAvailable(network: Network) {
            trySend(true)
        }

        override fun onLost(network: Network) {
            trySend(isNetworkCurrentlyAvailable(appContext))
        }

        override fun onCapabilitiesChanged(network: Network, networkCapabilities: NetworkCapabilities) {
            trySend(networkCapabilities.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET))
        }
    }

    val registered = runCatching {
        val request = NetworkRequest.Builder()
            .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
            .build()
        cm.registerNetworkCallback(request, callback)
        true
    }.getOrDefault(false)

    awaitClose {
        if (registered) {
            runCatching { cm.unregisterNetworkCallback(callback) }
        }
    }
}.distinctUntilChanged()
