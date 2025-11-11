package com.xenonware.rotationmanager

import android.graphics.drawable.Icon
import android.provider.Settings
import android.service.quicksettings.Tile
import android.service.quicksettings.TileService

class RotationTileService : TileService() {

    private val displayRotationAngles = intArrayOf(0, 90, 180, 270)
    private val systemRotationValues = intArrayOf(0, 1, 2, 3)
    private var currentRotationIndex = 0

    override fun onStartListening() {
        super.onStartListening()
        updateTile()
    }

    override fun onClick() {
        super.onClick()
        toggleRotation()
        updateTile()
    }

    private fun toggleRotation() {
        currentRotationIndex = (currentRotationIndex + 1) % displayRotationAngles.size
        val rotationSettingValue = systemRotationValues[currentRotationIndex]

        // Check if the WRITE_SETTINGS permission is granted
        if (Settings.System.canWrite(this)) {
            Settings.System.putInt(contentResolver, Settings.System.ACCELEROMETER_ROTATION, 0)
            Settings.System.putInt(contentResolver, Settings.System.USER_ROTATION, rotationSettingValue)
        } else {
            // If permission is not granted, update the tile to reflect that permission is needed.
            qsTile?.subtitle = "Permission required"
            qsTile?.updateTile()
            // It's crucial for the user to manually grant this permission in settings:
            // Settings > Apps > Special app access > Write system settings
        }
    }

    private fun updateTile() {
        val tile = qsTile ?: return
        tile.state = Tile.STATE_ACTIVE
        tile.label = "Rotation"
        tile.subtitle = "${displayRotationAngles[currentRotationIndex]}°"
        // TODO: Replace with a proper icon for the Quick Settings Tile.
        // You can create a new Vector Asset (File -> New -> Vector Asset) and refer to it here.
        tile.icon = Icon.createWithResource(this, R.drawable.ic_tile_icon) // Placeholder icon
        tile.updateTile()
    }

    // Handle initial permission check when the tile is added to Quick Settings
    override fun onTileAdded() {
        super.onTileAdded()
        if (!Settings.System.canWrite(this)) {
            qsTile?.subtitle = "Grant Write Settings"
            qsTile?.updateTile()
        }
    }
}
