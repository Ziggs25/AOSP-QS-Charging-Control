package com.example.chargingcontrol

import android.os.Build
import android.os.Handler
import android.os.Looper
import android.service.quicksettings.TileService
import android.service.quicksettings.Tile
import android.util.Log
import androidx.annotation.RequiresApi

@RequiresApi(Build.VERSION_CODES.N)
class ChargingControlTileService : TileService() {
    
    override fun onStartListening() {
        super.onStartListening()
        // Always refresh tile state when user opens Quick Settings
        updateTile()
    }
    
    override fun onStopListening() {
        super.onStopListening()
    }
    
    override fun onTileAdded() {
        super.onTileAdded()
        updateTile()
    }
    
    override fun onTileRemoved() {
        super.onTileRemoved()
    }
    
    override fun onClick() {
        super.onClick()
        
        val (currentState, _) = getChargingControlInfo()
        if (currentState) {
            disableChargingControl()
        } else {
            enableChargingControl()
        }
        
        Handler(Looper.getMainLooper()).postDelayed({
            updateTile()
        }, 500)
    }
    
    private fun getChargingControlInfo(): Pair<Boolean, Int> {
        val result = RootUtils.getChargingControlStatus()
        return if (result is RootUtils.Result.Success) {
            val isEnabled = RootUtils.parseChargingControlEnabled(result.output)
            val mode = RootUtils.parseChargingMode(result.output)
            Pair(isEnabled, mode)
        } else {
            val error = result as RootUtils.Result.Error
            Log.e(TAG, "Failed to get status: ${error.message}")
            Pair(false, 1)
        }
    }
    
    private fun enableChargingControl() {
        val result = RootUtils.enableChargingControl()
        if (result is RootUtils.Result.Error) {
            Log.e(TAG, "Failed to enable: ${result.message}")
        }
    }
    
    private fun disableChargingControl() {
        val result = RootUtils.disableChargingControl()
        if (result is RootUtils.Result.Error) {
            Log.e(TAG, "Failed to disable: ${result.message}")
        }
    }
    
    private fun updateTile() {
        val tile = qsTile
        val (isEnabled, currentMode) = getChargingControlInfo()
        
        Log.d(TAG, "Tile update: enabled=$isEnabled, mode=$currentMode")
        
        tile.state = if (isEnabled) Tile.STATE_ACTIVE else Tile.STATE_INACTIVE
        tile.label = when (currentMode) {
            1 -> "Charging (Auto)"
            2 -> "Charging (Time)"
            3 -> "Charging (Limit)"
            else -> "Charging Control"
        }
        
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            tile.subtitle = if (isEnabled) "Enabled" else "Disabled"
        }
        
        tile.updateTile()
    }
    
    companion object {
        private const val TAG = "ChargingControlTile"
    }
}
