package com.example.aura.fragment

import android.Manifest
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.location.Location
import android.net.Uri
import android.text.InputType
import android.widget.EditText
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import com.google.android.gms.tasks.CancellationTokenSource

internal class SosSmsController(private val fragment: Fragment) {
    private var pendingContact: String? = null

    private val locationPermissionLauncher =
        fragment.registerForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) { grants ->
            val contact = pendingContact ?: return@registerForActivityResult
            pendingContact = null

            val locationGranted =
                grants[Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                    grants[Manifest.permission.ACCESS_COARSE_LOCATION] == true ||
                    hasLocationPermission()

            if (locationGranted) {
                fetchLocationAndOpenSms(contact)
            } else {
                fragment.context?.let { context ->
                    Toast.makeText(
                        context,
                        "Location permission denied. The SMS draft will open without a location.",
                        Toast.LENGTH_LONG
                    ).show()
                }
                openSmsComposer(contact, null)
            }
        }

    fun launch() {
        val context = fragment.context ?: return
        val savedContact = context
            .getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)
            .getString(EMERGENCY_CONTACT_KEY, null)
            ?.trim()

        if (savedContact.isNullOrBlank()) {
            showEmergencyContactDialog()
        } else {
            requestLocationThenOpenSms(savedContact)
        }
    }

    private fun showEmergencyContactDialog() {
        val context = fragment.context ?: return
        val phoneInput = EditText(context).apply {
            hint = "Emergency contact phone number"
            inputType = InputType.TYPE_CLASS_PHONE
        }

        val dialog = AlertDialog.Builder(context)
            .setTitle("Set emergency contact")
            .setMessage("AURA will open a prefilled SMS draft. Review it and tap Send yourself.")
            .setView(phoneInput)
            .setNegativeButton("Cancel", null)
            .setPositiveButton("Continue", null)
            .create()

        dialog.setOnShowListener {
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener {
                val phoneNumber = phoneInput.text.toString().trim()
                if (!isValidPhoneNumber(phoneNumber)) {
                    phoneInput.error = "Enter a valid phone number"
                    return@setOnClickListener
                }

                context.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)
                    .edit()
                    .putString(EMERGENCY_CONTACT_KEY, phoneNumber)
                    .apply()
                dialog.dismiss()
                requestLocationThenOpenSms(phoneNumber)
            }
        }
        dialog.show()
    }

    private fun isValidPhoneNumber(phoneNumber: String): Boolean {
        val digits = phoneNumber.count(Char::isDigit)
        return digits >= 7 && phoneNumber.all { it.isDigit() || it in "+-(). " }
    }

    private fun requestLocationThenOpenSms(phoneNumber: String) {
        if (hasLocationPermission()) {
            fetchLocationAndOpenSms(phoneNumber)
        } else {
            pendingContact = phoneNumber
            locationPermissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
        }
    }

    private fun hasLocationPermission(): Boolean {
        val context = fragment.context ?: return false
        return ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED || ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
    }

    private fun fetchLocationAndOpenSms(phoneNumber: String) {
        val context = fragment.context ?: return
        val locationClient = LocationServices.getFusedLocationProviderClient(context)

        try {
            locationClient.getCurrentLocation(
                Priority.PRIORITY_BALANCED_POWER_ACCURACY,
                CancellationTokenSource().token
            ).addOnSuccessListener { location ->
                if (location != null) {
                    openSmsComposer(phoneNumber, location)
                } else {
                    openSmsWithLastKnownLocation(locationClient, phoneNumber)
                }
            }.addOnFailureListener {
                openSmsWithLastKnownLocation(locationClient, phoneNumber)
            }
        } catch (_: SecurityException) {
            openSmsComposer(phoneNumber, null)
        }
    }

    private fun openSmsWithLastKnownLocation(
        locationClient: com.google.android.gms.location.FusedLocationProviderClient,
        phoneNumber: String
    ) {
        try {
            locationClient.lastLocation.addOnCompleteListener { task ->
                openSmsComposer(phoneNumber, if (task.isSuccessful) task.result else null)
            }
        } catch (_: SecurityException) {
            openSmsComposer(phoneNumber, null)
        }
    }

    private fun openSmsComposer(phoneNumber: String, location: Location?) {
        val context = fragment.context ?: return
        val locationMessage = if (location == null) {
            "I could not get my current location. Please call me."
        } else {
            "My current location: https://maps.google.com/?q=${location.latitude},${location.longitude}"
        }
        val smsIntent = Intent(Intent.ACTION_SENDTO).apply {
            data = Uri.fromParts("smsto", phoneNumber, null)
            putExtra("sms_body", "SOS: I need help. $locationMessage")
        }

        try {
            fragment.startActivity(smsIntent)
            Toast.makeText(context, "Review the SMS and tap Send to alert your contact.", Toast.LENGTH_LONG).show()
        } catch (_: ActivityNotFoundException) {
            Toast.makeText(context, "No SMS app is available on this device.", Toast.LENGTH_LONG).show()
        }
    }

    private companion object {
        const val PREFERENCES_NAME = "UserPrefs"
        const val EMERGENCY_CONTACT_KEY = "EMERGENCY_CONTACT"
    }
}
