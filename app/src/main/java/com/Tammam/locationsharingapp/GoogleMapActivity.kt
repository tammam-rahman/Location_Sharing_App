package com.Tammam.locationsharingapp

import android.os.Bundle
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.MarkerOptions

import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.LatLngBounds
import com.google.android.gms.maps.model.PolylineOptions
import com.google.firebase.auth.FirebaseAuth
import android.graphics.Color
import android.location.Location

class GoogleMapActivity : AppCompatActivity(), OnMapReadyCallback {

    private lateinit var mMap: GoogleMap
    private val viewModel: GoogleMapViewModel by viewModels()
    private val currentUserId = FirebaseAuth.getInstance().currentUser?.uid

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_google_map)

        val mapFragment = supportFragmentManager.findFragmentById(R.id.map) as SupportMapFragment
        mapFragment.getMapAsync(this)
    }

    override fun onMapReady(googleMap: GoogleMap) {
        mMap = googleMap

        viewModel.users.observe(this) { users ->
            mMap.clear()
            val boundsBuilder = LatLngBounds.Builder()
            var currentUserLocation: LatLng? = null

            // Find current user location first
            for (user in users) {
                if (user.userId == currentUserId) {
                    currentUserLocation = LatLng(user.latitude, user.longitude)
                    break
                }
            }

            for (user in users) {
                val userLocation = LatLng(user.latitude, user.longitude)
                boundsBuilder.include(userLocation)

                val isCurrentUser = user.userId == currentUserId
                
                val marker = mMap.addMarker(
                    MarkerOptions()
                        .position(userLocation)
                        .title(user.displayName ?: "User")
                        .snippet(if (isCurrentUser) "You" else user.userEmail)
                        .icon(BitmapDescriptorFactory.defaultMarker(
                            if (isCurrentUser) BitmapDescriptorFactory.HUE_BLUE else BitmapDescriptorFactory.HUE_RED
                        ))
                )

                // Draw line and show distance if it's not the current user and we have current user location
                if (!isCurrentUser && currentUserLocation != null) {
                    mMap.addPolyline(
                        PolylineOptions()
                            .add(currentUserLocation, userLocation)
                            .width(5f)
                            .color(Color.GRAY)
                    )
                    
                    val distance = calculateDistance(
                        currentUserLocation.latitude, currentUserLocation.longitude,
                        user.latitude, user.longitude
                    )
                    marker?.snippet = "${user.userEmail} (${String.format("%.2f", distance / 1000)} km away)"
                }
            }

            if (users.isNotEmpty()) {
                val bounds = boundsBuilder.build()
                if (users.size == 1) {
                    mMap.animateCamera(CameraUpdateFactory.newLatLngZoom(LatLng(users[0].latitude, users[0].longitude), 15f))
                } else {
                    mMap.animateCamera(CameraUpdateFactory.newLatLngBounds(bounds, 100))
                }
            }
        }

        viewModel.fetchUsers()
    }

    private fun calculateDistance(lat1: Double, lon1: Double, lat2: Double, lon2: Double): Float {
        val results = FloatArray(1)
        Location.distanceBetween(lat1, lon1, lat2, lon2, results)
        return results[0]
    }
}
