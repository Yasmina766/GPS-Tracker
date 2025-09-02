package com.example.gpstracker

import android.Manifest
import android.annotation.SuppressLint
import android.app.Dialog
import android.content.DialogInterface
import android.content.pm.PackageManager
import android.location.Location
import android.os.Bundle
import android.os.Looper
import android.util.Log
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.RequiresPermission
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.Marker
import com.google.android.gms.maps.model.MarkerOptions


class MainActivity : AppCompatActivity() , OnMapReadyCallback {
    val permissionLauncher = registerForActivityResult(ActivityResultContracts.RequestPermission(),)
    { result ->
                Log.e("TAG" , "On Activity Result Permission Granted -> $result")
                if(result) {
                    // if result is true
                    getLocation()
                } else {
                    Toast.makeText(this@MainActivity ,getString(R.string.location_permission_denied), Toast.LENGTH_LONG).show()
                }
        }
    private var marker : Marker?=null
    private  var googleMap : GoogleMap ?=null
    private lateinit var fusedLocationProviderClient : FusedLocationProviderClient
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        requestPermission()
    }
    val locationCallback = object : LocationCallback() {
        override fun onLocationResult(result: LocationResult) {
            if(result.lastLocation!=null)
                showMarkerOnMap(result.lastLocation!!)
        }
    }
    fun showMarkerOnMap(location: Location){
        val currentLatLng = LatLng(location.latitude, location.longitude)
        if(googleMap!=null) {
            if (marker == null){
            val markerOptions = MarkerOptions()
            markerOptions.position(currentLatLng)
            markerOptions.title(getString(R.string.your_current_location))
            marker = googleMap?.addMarker(markerOptions)
        }else{
            marker?.position = currentLatLng
            }
            googleMap?.animateCamera(CameraUpdateFactory.newLatLngZoom(currentLatLng,20f))
        }

    }
    @SuppressLint("MissingPermission")
    fun getLocation()
    {
        fusedLocationProviderClient = LocationServices.getFusedLocationProviderClient(this)
        val priority = Priority.PRIORITY_HIGH_ACCURACY
        fusedLocationProviderClient.getCurrentLocation(priority,null)
            .addOnSuccessListener {
                if(it!=null)
               Log.e("TAG", "getLocation : latitude -> ${it.latitude} , longitude -> ${it.longitude}",)
                else
                    Log.e("TAG", "getLocation : location is null")
            }
            .addOnFailureListener {
                Log.e("TAG", "getLocation -> ${it.message} ")
            }
        val locationRequest = LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY,10_000).build()
        fusedLocationProviderClient.requestLocationUpdates(locationRequest,locationCallback,Looper.getMainLooper())
        val mapFragment = supportFragmentManager
            .findFragmentById(R.id.map) as SupportMapFragment
        mapFragment.getMapAsync(this)


    }
    fun requestPermission(){
        when{
            ContextCompat.checkSelfPermission(this,
                Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED ->{
                getLocation()
            }
            shouldShowRequestPermissionRationale(Manifest.permission.ACCESS_FINE_LOCATION) -> showLocationRationalDialog()

            else ->permissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION)
        }
    }
    fun showLocationRationalDialog()
    {
        AlertDialog.Builder(this)
            .setMessage(getString(R.string.gps_tracker_needs_the_location_permission_to_find_the_nearest_drivers))
            .setCancelable(false)
            .setPositiveButton(getString(R.string.i_understand) ){ dialog ,_ ->
                    permissionLauncher.launch(Manifest.permission.ACCESS_FINE_LOCATION) }
            .setNegativeButton(getString(R.string.no)){dialog,_ ->
                dialog.dismiss()
            }.show()
    }

    override fun onMapReady(googleMap: GoogleMap) {
        this.googleMap = googleMap
    }
}