package com.example.mapagps


import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.mylocation.GpsMyLocationProvider
import org.osmdroid.views.overlay.mylocation.MyLocationNewOverlay

class MapActivity : AppCompatActivity() {

    private lateinit var map: MapView //widok mapy z osmodroid
    private lateinit var myLocationOverlay: MyLocationNewOverlay  //klasa od osmodroif tworzy te takie kółko niebieskie i ludzika i ze sie rusza aktualizuje
    private lateinit var coordsTextView: TextView
    private val PERMISSION_REQUEST = 100

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_map)

        // git1
        Configuration.getInstance().load(applicationContext, getSharedPreferences("osmdroid", MODE_PRIVATE))

        map = findViewById(R.id.map)
        map.setTileSource(TileSourceFactory.MAPNIK)
        map.setMultiTouchControls(true) // zoom

        coordsTextView = findViewById(R.id.tvCoords)

        // Przycisk powrotu do MainActivity
        val backButton = findViewById<Button>(R.id.btnBack)
        backButton.setOnClickListener {
            finish()
        }

        // Przycisk pokazujący aktualną lokalizację
        val showLocationButton = findViewById<Button>(R.id.btnShowMyLocation)
        showLocationButton.setOnClickListener {
            // sprawdzamy uprawnienia GPS git 2
            if (ContextCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this, arrayOf(Manifest.permission.ACCESS_FINE_LOCATION), PERMISSION_REQUEST)
            } else {
                startShowingLocation()
            }
        }
    }

    private fun startShowingLocation() {
       //git 3
        if (!::myLocationOverlay.isInitialized) {
            myLocationOverlay = MyLocationNewOverlay(GpsMyLocationProvider(this), map)
            myLocationOverlay.isDrawAccuracyEnabled = true // rysuje kółko dokładności
        }

        // git4
        if (!map.overlays.contains(myLocationOverlay)) {
            map.overlays.add(myLocationOverlay)
        }

        myLocationOverlay.enableMyLocation() // włącz GPS
        myLocationOverlay.enableFollowLocation() // mapa podąża za użytkownikiem

        // Po pierwszym fixie GPS ustawiamy przybliżenie i wyświetlamy współrzędne
        myLocationOverlay.runOnFirstFix {
            val loc = myLocationOverlay.myLocation
            if (loc != null) {
                runOnUiThread {                      //useEffect
                    map.controller.setZoom(18.5)
                    map.controller.animateTo(loc)
                    updateCoordinates(loc)
                }
            } else {
                runOnUiThread {
                    Toast.makeText(this, "Nie udało się odczytać lokalizacji", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun updateCoordinates(point: GeoPoint)   { //klasa osmdroid która przechowuje współrzedne
        coordsTextView.text = "Szerokość: ${point.latitude}\nDługość: ${point.longitude}"
    }


    override fun onResume() {
        super.onResume()
        map.onResume()
    }

    override fun onPause() {
        super.onPause()
        map.onPause()
    }





























    override fun onRequestPermissionsResult(requestCode: Int, permissions: Array<out String>, grantResults: IntArray) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == PERMISSION_REQUEST && grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
            startShowingLocation() // użytkownik zgodził się, więc włączamy GPS
        } else {
            Toast.makeText(this, "Brak uprawnień do lokalizacji", Toast.LENGTH_SHORT).show()
        }
    }
}
