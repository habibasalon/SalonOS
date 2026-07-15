package com.habiba.salonos.shared.security

object ForbiddenSyncFields {
    val pinCredentialNames = setOf(
        "pin",
        "pinHash",
        "pinSalt",
        "staffPinCredential",
        "staffPinCredentials"
    )
}
