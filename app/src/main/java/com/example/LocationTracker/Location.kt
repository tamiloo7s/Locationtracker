package com.example.LocationTracker

import android.annotation.SuppressLint
import android.content.Context
import android.content.Intent
import android.location.Geocoder
import android.location.LocationManager
import android.os.Looper
import android.provider.Settings
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import io.realm.kotlin.ext.query
import io.realm.kotlin.notifications.ResultsChange
import io.realm.kotlin.types.RealmObject
import io.realm.kotlin.types.annotations.PrimaryKey
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import org.mongodb.kbson.ObjectId
import java.util.Locale


class LocationData: RealmObject{
    @PrimaryKey
    var id : ObjectId = ObjectId()
    var Address:String = ""
    var latitude: Double = 0.0
    var longitude: Double = 0.0

    var timestamp:Long = 0L

    var usermail:String = ""
}

class mainViewmodel : ViewModel() {
    val _locationList = MutableStateFlow<List<LocationData>>(emptyList())
    val loctionList = _locationList.asStateFlow()
    fun observeTimeEntries(usermail:String) {

        viewModelScope.launch {
            realm.query<LocationData>("usermail == $0",usermail).asFlow().collect { change: ResultsChange<LocationData> ->
                _locationList.value = change.list
            }
        }
    }
}


@SuppressLint("MissingPermission")
fun getCurrentLocation(
    context: Context,
    fusedLocationProviderClient: FusedLocationProviderClient,
    callback: (Double, Double, String) -> Unit
) {

    val locationManager =
        context.getSystemService(Context.LOCATION_SERVICE) as LocationManager

    if (!locationManager.isProviderEnabled(LocationManager.GPS_PROVIDER)) {
        val intent = Intent(Settings.ACTION_LOCATION_SOURCE_SETTINGS)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK
        context.startActivity(intent)
        return
    }

    fusedLocationProviderClient.lastLocation.addOnSuccessListener { location ->

        if (location != null) {
            val lat = location.latitude
            val lon = location.longitude

            val geocoder = Geocoder(context, Locale.getDefault())
            val addressText = try {
                val list = geocoder.getFromLocation(location.latitude, location.longitude, 1)
                list?.firstOrNull()?.getAddressLine(0) ?: "Address not found"
            } catch (e: Exception) {
                "Unable to get address"
            }

            callback(lat, lon, addressText)

        } else {
            val request = LocationRequest.Builder(
                Priority.PRIORITY_HIGH_ACCURACY, 2000
            ).setMaxUpdates(1).build()

            fusedLocationProviderClient.requestLocationUpdates(
                request,
                object : LocationCallback() {
                    override fun onLocationResult(result: LocationResult) {
                        val loc = result.lastLocation ?: return
                        val lat = loc.latitude
                        val lon = loc.longitude

                        val geocoder = Geocoder(context, Locale.getDefault())
                        val addressText = try {
                            val list = geocoder.getFromLocation(loc.latitude, loc.longitude, 1)
                            list?.firstOrNull()?.getAddressLine(0) ?: "Address not found"
                        } catch (e: Exception) {
                            "Unable to get address"
                        }

                        callback(lat, lon, addressText)
                    }
                },
                Looper.getMainLooper()
            )
        }
    }
}

