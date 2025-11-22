package com.example.LocationTracker

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import com.google.android.gms.location.LocationServices
import io.realm.kotlin.Realm
import io.realm.kotlin.RealmConfiguration
import java.util.concurrent.TimeUnit

var onetimecall = true
class LocationWorker(
    context: Context,
    params: WorkerParameters
) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val context = applicationContext

        val fusedLocationClient =
            LocationServices.getFusedLocationProviderClient(context)

        val realm = Realm.open(RealmConfiguration.Builder(schema = setOf(LocationData::class)).build())

        val userMail = inputData.getString("user_mail") ?: ""

        val timestamp = System.currentTimeMillis()

        return try {
            getCurrentLocation(context, fusedLocationClient) { lat, lon, addr ->
                realm.writeBlocking {
                    copyToRealm(LocationData().apply {
                        Address = addr
                        latitude = lat
                        longitude = lon
                        this.timestamp = timestamp
                        usermail = userMail
                    })
                }
            }

            scheduleNext(context,userMail)
            Result.success()
        } catch (e: Exception) {
            e.printStackTrace()
            Result.retry()
        }
    }
}


fun startLocationWork(context:Context,userMail: String) {
    val data = workDataOf("user_mail" to userMail)

    val request = OneTimeWorkRequestBuilder<LocationWorker>()
        .setInitialDelay(15, TimeUnit.MINUTES)
        .setInputData(data)
        .build()

    WorkManager.getInstance(context).enqueueUniqueWork(
        "LocationWork",
        ExistingWorkPolicy.REPLACE,
        request
    )
}

private fun scheduleNext(context: Context,userMail: String) {
    val data = workDataOf("user_mail" to userMail)

    val request = OneTimeWorkRequestBuilder<LocationWorker>()
        .setInitialDelay(15, TimeUnit.MINUTES)
        .setInputData(data)
        .build()

    WorkManager.getInstance(context).enqueueUniqueWork(
        "LocationWork",
        ExistingWorkPolicy.REPLACE,
        request
    )
}
