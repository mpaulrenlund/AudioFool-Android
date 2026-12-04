package com.mpaulrenlund.audiofool.ui

import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect

/** A Cast device the Play On list offers (spec 6.6): MediaRouter's id and the name the device gives itself. */
data class PlayOnDevice(val id: String, val name: String)

/**
 * What Play On shows and does (spec 6.6; 2026-12-04, the user's request). The app's is
 * [com.mpaulrenlund.audiofool.cast.Casting]; ThemeLab's is made up. All of it is Compose
 * state, so the list follows devices coming and going.
 */
interface PlayOnModel {
    /** Google Cast is there (Google Play services): without it the cover menu has no Play On row. */
    val available: Boolean

    /** The Cast devices found on the Wi-Fi, by name; looked for only while the list is open. */
    val devices: List<PlayOnDevice>

    /** The device being connected to, by name, until the session is up or fails. */
    val connectingTo: String?

    /** The device the queue plays on, by name; null while the phone plays. */
    val playingOn: String?

    /** Android 17 asks before an app reaches the local network; true until it is allowed. */
    val needsPermission: Boolean

    fun refreshPermission()
    fun startLooking()
    fun stopLooking()
    fun choose(id: String)
    fun choosePhone()
}

/** The Play On row's value: where the queue plays, or the device being connected to. */
fun PlayOnModel.shownTarget(): String = connectingTo?.let { "Connecting…" } ?: playingOn ?: THIS_PHONE

const val THIS_PHONE = "This Phone"

/**
 * The cover menu's Play On list (spec 6.6), in the menu's place once its row is tapped: This
 * Phone, then each Cast device found, the one playing checked (`control.iconNeutral`: a
 * choice, not the playback colour). While none is found, "Looking for devices…", information
 * only. Where Android 17 hasn't allowed the local network, "Allow Local Network" first, which
 * asks again ([askPermission]). A choice closes the menu ([onClose]); devices are looked for
 * only while the list shows.
 */
@Composable
fun ColumnScope.PlayOnRows(model: PlayOnModel, onClose: () -> Unit, askPermission: () -> Unit) {
    DisposableEffect(model) {
        model.startLooking()
        onDispose { model.stopLooking() }
    }
    if (model.needsPermission) MenuRow("Allow Local Network", onClick = askPermission)
    val playingOn = model.playingOn
    MenuCheckRow(THIS_PHONE, checked = playingOn == null, checkColorPath = CHECK_COLOR, onClick = {
        onClose()
        if (playingOn != null) model.choosePhone()
    })
    for (device in model.devices) {
        MenuCheckRow(device.name, checked = device.name == playingOn, checkColorPath = CHECK_COLOR, onClick = {
            onClose()
            if (device.name != playingOn) model.choose(device.id)
        })
    }
    if (model.devices.isEmpty()) MenuRow("Looking for devices…", onClick = null)
}

private const val CHECK_COLOR = "color.control.iconNeutral"
