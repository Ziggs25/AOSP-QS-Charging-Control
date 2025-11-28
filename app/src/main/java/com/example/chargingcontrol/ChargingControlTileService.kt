package com.example.chargingcontrol

import android.app.PendingIntent
import android.content.Intent
import android.os.Build
import android.service.quicksettings.TileService
import android.service.quicksettings.Tile
import androidx.annotation.RequiresApi

@RequiresApi(Build.VERSION_CODES.N)
class ChargingControlTileService : TileService() {
    
    private var clickCount = 0
    private val multiClickThreshold = 300L // 300ms window for multi-clicks
    private var lastClickTime = 0L
    
    override fun onStartListening() {
        super.onStartListening()
        // Always refresh tile state when user opens Quick Settings
        updateTile()
        
        // Set up long-press to open charging control settings
        setupLongPressAction()
    }
    
    private fun setupLongPressAction() {
        // Set up the tile to open MainActivity on long-press
        // This is the standard Android behavior for QuickTiles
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
        
        // Simple approach: Triple tap to open settings, single tap to toggle
        val currentTime = System.currentTimeMillis()
        
        if (currentTime - lastClickTime < 400) { // Rapid successive clicks
            clickCount++
            if (clickCount == 3) {
                // Triple tap detected - launch settings
                launchChargingControlSettings()
                clickCount = 0
                return
            }
        } else {
            clickCount = 1
        }
        
        lastClickTime = currentTime
        
        // Wait to see if more clicks are coming, then toggle if not triple tap
        android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
            if (clickCount < 3) {
                toggleChargingControl()
            }
            clickCount = 0
        }, 400)
    }
    
    private fun toggleChargingControl() {
        // Get current state and toggle
        val (currentState, _) = getChargingControlInfo()
        if (currentState) {
            disableChargingControl()
        } else {
            enableChargingControl()
        }
        
        // Update tile with new state (add small delay to let system update)
        android.os.Handler(android.os.Looper.getMainLooper()).postDelayed({
            updateTile()
        }, 500)
    }
    
    private fun launchChargingControlSettings() {
        val result = RootUtils.launchChargingControlUI()
        when (result) {
            is RootUtils.Result.Success -> {
                android.util.Log.d("ChargingControlTile", "Launched charging control settings")
                // Collapse the quick settings panel
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    try {
                        startActivityAndCollapse(Intent("org.lineageos.lineageparts.CHARGING_CONTROL_SETTINGS").apply {
                            flags = Intent.FLAG_ACTIVITY_NEW_TASK
                        })
                    } catch (e: Exception) {
                        android.util.Log.e("ChargingControlTile", "Could not collapse panel: ${e.message}")
                    }
                }
            }
            is RootUtils.Result.Error -> {
                android.util.Log.e("ChargingControlTile", "Failed to launch settings: ${result.message}")
            }
        }
    }
    
    private fun getChargingControlInfo(): Pair<Boolean, Int> {
        val result = RootUtils.getChargingControlStatus()
        return if (result is RootUtils.Result.Success) {
            val isEnabled = RootUtils.parseChargingControlEnabled(result.output)
            val mode = RootUtils.parseChargingMode(result.output)
            Pair(isEnabled, mode)
        } else {
            android.util.Log.e("ChargingControlTile", "Failed to get status: ${(result as RootUtils.Result.Error).message}")
            Pair(false, 1) // Default to disabled, automatic mode
        }
    }
    
    private fun enableChargingControl() {
        val result = RootUtils.enableChargingControl()
        if (result is RootUtils.Result.Error) {
            android.util.Log.e("ChargingControlTile", "Failed to enable: ${result.message}")
        }
    }
    
    private fun disableChargingControl() {
        val result = RootUtils.disableChargingControl()
        if (result is RootUtils.Result.Error) {
            android.util.Log.e("ChargingControlTile", "Failed to disable: ${result.message}")
        }
    }
    
    private fun setChargingMode(mode: Int) {
        val result = RootUtils.setChargingMode(mode)
        if (result is RootUtils.Result.Error) {
            android.util.Log.e("ChargingControlTile", "Failed to set mode: ${result.message}")
        }
    }
    
    private fun updateTile() {
        val tile = qsTile
        
        // Get current state from system using dumpsys
        val (isEnabled, currentMode) = getChargingControlInfo()
        
        android.util.Log.d("ChargingControlTile", "Tile update: enabled=$isEnabled, mode=$currentMode")
        
        // Update tile appearance based on actual state
        tile.state = if (isEnabled) Tile.STATE_ACTIVE else Tile.STATE_INACTIVE
        
        // Set label with mode info
        tile.label = when (currentMode) {
            1 -> "Charging (Auto)"
            2 -> "Charging (Time)"
            3 -> "Charging (Limit)"
            else -> "Charging Control"
        }
        
        // Add subtitle for Android 12+ (API 31+)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            tile.subtitle = if (isEnabled) "Enabled" else "Disabled"
        }
        
        tile.updateTile()
    }
    

}
