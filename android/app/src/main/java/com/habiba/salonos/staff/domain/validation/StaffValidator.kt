package com.habiba.salonos.staff.domain.validation

import com.habiba.salonos.staff.domain.model.Role
import com.habiba.salonos.staff.domain.model.RoleType
import com.habiba.salonos.staff.domain.model.StaffMember
import com.habiba.salonos.staff.domain.model.StaffStatus

data class StaffValidationResult(val isValid: Boolean, val errors: List<String>) {
    fun throwIfInvalid() {
        if (!isValid) throw IllegalArgumentException(errors.joinToString("; "))
    }
}

class StaffValidator {
    fun validateStaff(
        staff: StaffMember,
        employeeNumberExists: Boolean = false,
        phoneExists: Boolean = false,
        emailExists: Boolean = false
    ): StaffValidationResult {
        val errors = mutableListOf<String>()
        if (staff.firstName.isBlank()) errors += "First name is required"
        if (staff.roleId.toString().isBlank()) errors += "Role is required"
        if (employeeNumberExists) errors += "Employee number is already in use"
        if (staff.phone != null && phoneExists) errors += "Phone is already in use"
        if (staff.email != null && emailExists) errors += "Email is already in use"
        staff.commissionRateBasisPoints?.let {
            if (it < 0 || it > 10_000) errors += "Commission rate must be between 0 and 10000 basis points"
        }
        if (staff.status == StaffStatus.ACTIVE && staff.terminationDate != null) {
            errors += "Terminated staff cannot remain active"
        }
        return StaffValidationResult(errors.isEmpty(), errors)
    }

    fun validatePin(pin: CharArray): StaffValidationResult {
        val errors = mutableListOf<String>()
        if (pin.size < 4 || pin.size > 12) errors += "PIN must be 4 to 12 digits"
        if (!pin.all { it.isDigit() }) errors += "PIN must contain digits only"
        return StaffValidationResult(errors.isEmpty(), errors)
    }

    fun validateRole(role: Role, isOnlyOwnerRole: Boolean = false): StaffValidationResult {
        val errors = mutableListOf<String>()
        if (role.name.isBlank()) errors += "Role name is required"
        if (role.type == RoleType.OWNER && role.deletedAt != null && isOnlyOwnerRole) {
            errors += "The only owner role cannot be archived"
        }
        return StaffValidationResult(errors.isEmpty(), errors)
    }

    fun validateArchiveStaff(staff: StaffMember, isOnlyActiveOwner: Boolean): StaffValidationResult {
        val errors = mutableListOf<String>()
        if (staff.status == StaffStatus.ACTIVE && isOnlyActiveOwner) {
            errors += "Cannot suspend or archive the only active owner"
        }
        return StaffValidationResult(errors.isEmpty(), errors)
    }
}
