package com.habiba.salonos.sync.repository

import com.habiba.salonos.sync.domain.SyncContext
import com.habiba.salonos.sync.domain.SyncSchema

interface SyncContextProvider {
    fun forBranch(branchId: String): SyncContext
}

class StaticSyncContextProvider(
    private val organizationId: String = SyncSchema.DEVELOPMENT_ORGANIZATION_ID,
    private val deviceId: String = "local-android-device"
) : SyncContextProvider {
    override fun forBranch(branchId: String): SyncContext {
        return SyncContext(
            organizationId = organizationId,
            branchId = branchId,
            deviceId = deviceId
        )
    }
}
