package com.example.chargingcontrol

import android.os.Bundle
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import android.service.quicksettings.TileService

class MainActivity : AppCompatActivity() {
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        if (intent.action == TileService.ACTION_QS_TILE_PREFERENCES) {
            openChargingSettings()
        }
        
        finish()
    }
    
    private fun openChargingSettings() {
        val result = RootUtils.launchChargingControlUI()
        if (result is RootUtils.Result.Error) {
            Toast.makeText(this, "Could not open settings: ${result.message}", Toast.LENGTH_SHORT).show()
        }
    }
}
