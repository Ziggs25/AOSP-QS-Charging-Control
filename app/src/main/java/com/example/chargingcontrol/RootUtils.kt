package com.example.chargingcontrol

import java.io.BufferedReader
import java.io.InputStreamReader

object RootUtils {
    
    /**
     * Execute a command with root privileges using 'su'
     */
    fun executeRootCommand(command: String): Result {
        return try {
            val process = Runtime.getRuntime().exec(arrayOf("su", "-c", command))
            val reader = BufferedReader(InputStreamReader(process.inputStream))
            val output = reader.readText()
            reader.close()
            
            val exitCode = process.waitFor()
            
            if (exitCode == 0) {
                Result.Success(output)
            } else {
                Result.Error("Command failed with exit code: $exitCode")
            }
        } catch (e: Exception) {
            Result.Error(e.message ?: "Unknown error executing command")
        }
    }
    
    /**
     * Enable charging control
     */
    fun enableChargingControl(): Result {
        return executeRootCommand("service call lineagehealth 3 i32 1")
    }
    
    /**
     * Disable charging control
     */
    fun disableChargingControl(): Result {
        return executeRootCommand("service call lineagehealth 3 i32 0")
    }
    
    /**
     * Set charging mode
     * @param mode 1 = Automatic, 2 = Target time, 3 = Limit-based
     */
    fun setChargingMode(mode: Int): Result {
        if (mode !in 1..3) {
            return Result.Error("Invalid mode: $mode. Must be 1, 2, or 3")
        }
        return executeRootCommand("service call lineagehealth 5 i32 $mode")
    }
    
    /**
     * Launch the Lineage charging control settings UI
     */
    fun launchChargingControlUI(): Result {
        return executeRootCommand("am start -a org.lineageos.lineageparts.CHARGING_CONTROL_SETTINGS")
    }
    
    /**
     * Get current charging control status using dumpsys
     * Returns the complete dumpsys output for parsing
     */
    fun getChargingControlStatus(): Result {
        return executeRootCommand("dumpsys lineagehealth")
    }
    
    /**
     * Parse charging control enabled status from dumpsys output
     */
    fun parseChargingControlEnabled(output: String): Boolean {
        // Parse "Enabled: true" or "Enabled: false" from dumpsys output
        val enabledLine = output.lines().find { it.trim().startsWith("Enabled:") }
        return enabledLine?.contains("true") == true
    }
    
    /**
     * Parse current charging mode from dumpsys output
     */
    fun parseChargingMode(output: String): Int {
        // Parse "Mode: X" from dumpsys output
        val modeLine = output.lines().find { it.trim().startsWith("Mode:") }
        return modeLine?.let { line ->
            val modeStr = line.substringAfter("Mode:").trim()
            modeStr.toIntOrNull() ?: 1
        } ?: 1 // Default to automatic if not found
    }
    
    /**
     * Parse charging limit from dumpsys output
     */
    fun parseChargingLimit(output: String): Int {
        // Parse "Limit: X" from dumpsys output
        val limitLine = output.lines().find { it.trim().startsWith("Limit:") }
        return limitLine?.let { line ->
            val limitStr = line.substringAfter("Limit:").trim()
            limitStr.toIntOrNull() ?: 85
        } ?: 85 // Default to 85% if not found
    }
    
    sealed class Result {
        data class Success(val output: String) : Result()
        data class Error(val message: String) : Result()
    }
}
