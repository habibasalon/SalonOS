package com.habiba.salonos.staff.domain.permission

import com.habiba.salonos.staff.domain.model.Permission
import com.habiba.salonos.staff.domain.repository.StaffRepository

suspend fun StaffRepository?.requireOrAllowDevelopment(permission: Permission) {
    this?.requirePermission(permission)
}
