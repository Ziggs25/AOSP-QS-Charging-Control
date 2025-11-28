package com.example.chargingcontrol

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity() {
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        // Check if launched from Quick Tile long-press
        if (intent.action == android.service.quicksettings.TileService.ACTION_QS_TILE_PREFERENCES) {
            openChargingSettings()
        }
        
        finish() // Always close this activity
    }
    
    private fun openChargingSettings() {
        val result = RootUtils.launchChargingControlUI()
        if (result is RootUtils.Result.Error) {
            Toast.makeText(this, "Could not open settings: ${result.message}", Toast.LENGTH_SHORT).show()
        }
    }
}
