package com.example.callblocker

import android.telecom.Call
import android.telecom.CallScreeningService

class CallBlockerService : CallScreeningService() {

    override fun onScreenCall(callDetails: Call.Details) {
        val allow = CallResponse.Builder().build()

        if (callDetails.callDirection != Call.Details.DIRECTION_INCOMING ||
            !Prefs.enabled(this)
        ) {
            respondToCall(callDetails, allow)
            return
        }

        val raw = callDetails.handle?.schemeSpecificPart.orEmpty()
        var digits = raw.filter { it.isDigit() }
        if (Prefs.normalize(this) && raw.startsWith("+84")) {
            digits = "0" + digits.removePrefix("84")
        }

        val block = digits.isNotEmpty() &&
            digits.length == Prefs.length(this) &&
            digits !in Prefs.whitelist(this)

        if (block) {
            Prefs.addLog(this, raw)
            respondToCall(
                callDetails,
                CallResponse.Builder()
                    .setDisallowCall(true)
                    .setRejectCall(true)
                    .setSkipNotification(true)
                    .build()
            )
        } else {
            respondToCall(callDetails, allow)
        }
    }
}
