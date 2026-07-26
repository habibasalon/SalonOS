package com.habiba.salonos.shared.di

import java.util.UUID

/** Stable Phase 21.1 test identity used until authenticated branch/staff context is implemented. */
object LocalAppIdentity {
    val branchId: UUID = UUID.fromString("11000000-0000-0000-0000-0000000000a1")
    val employeeId: UUID = UUID.fromString("00000000-0000-0000-0000-000000000002")
    const val organizationId: String = "10000000-0000-0000-0000-0000000000a1"
    const val deviceId: String = "local-android"
}
