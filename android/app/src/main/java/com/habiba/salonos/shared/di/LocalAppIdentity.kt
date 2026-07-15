package com.habiba.salonos.shared.di

import java.util.UUID

/** Stable local-only identity used until authenticated branch/staff context is implemented. */
object LocalAppIdentity {
    val branchId: UUID = UUID.fromString("00000000-0000-0000-0000-000000000001")
    val employeeId: UUID = UUID.fromString("00000000-0000-0000-0000-000000000002")
    const val organizationId: String = "local-habiba-salon"
    const val deviceId: String = "local-android"
}
