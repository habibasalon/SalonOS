package com.habiba.salonos.settings.domain.validation

import com.habiba.salonos.settings.domain.model.*

data class SettingsValidationResult(val isValid: Boolean, val errors: List<String>) {
    fun throwIfInvalid() {
        if (!isValid) throw IllegalArgumentException(errors.joinToString("; "))
    }
}

class SettingsValidator {
    fun validateBusinessProfile(profile: BusinessProfile): SettingsValidationResult {
        val errors = mutableListOf<String>()
        if (profile.businessName.isBlank()) errors += "Business name is required"
        validatePhone(profile.phone, errors)
        validatePhone(profile.alternatePhone, errors)
        validateEmail(profile.email, errors)
        validateUrl(profile.website, "Website", errors)
        return SettingsValidationResult(errors.isEmpty(), errors)
    }

    fun validateBranch(branch: Branch, hasOtherPrimaryBranch: Boolean = false): SettingsValidationResult {
        val errors = mutableListOf<String>()
        if (branch.branchName.isBlank()) errors += "Branch name is required"
        if (branch.branchCode.isBlank()) errors += "Branch code is required"
        if (branch.timezone.isBlank()) errors += "Timezone is required"
        if (branch.currencyCode.isBlank()) errors += "Currency is required"
        if (!branch.isPrimary && !hasOtherPrimaryBranch) errors += "At least one primary branch is required"
        validateEmail(branch.email, errors)
        validatePhone(branch.phone, errors)
        return SettingsValidationResult(errors.isEmpty(), errors)
    }

    fun validateBusinessHours(hours: BusinessHours, duplicateDay: Boolean = false): SettingsValidationResult {
        val errors = mutableListOf<String>()
        if (duplicateDay) errors += "Business hours already exist for this day"
        if (hours.isOpen) {
            val open = hours.openTime
            val close = hours.closeTime
            if (open == null || close == null || !open.isBefore(close)) errors += "Open time must be before close time"
            val breakStart = hours.breakStartTime
            val breakEnd = hours.breakEndTime
            if ((breakStart == null) != (breakEnd == null)) errors += "Break start and end must both be set"
            if (open != null && close != null && breakStart != null && breakEnd != null) {
                if (!open.isBefore(breakStart) || !breakStart.isBefore(breakEnd) || !breakEnd.isBefore(close)) {
                    errors += "Break time must be inside working hours"
                }
            }
        }
        return SettingsValidationResult(errors.isEmpty(), errors)
    }

    fun validateReceiptSettings(settings: ReceiptSettings): SettingsValidationResult {
        val errors = mutableListOf<String>()
        if (settings.charactersPerLine <= 0) errors += "Characters per line must be greater than zero"
        if (settings.defaultCopies < 1) errors += "Default copies must be at least 1"
        if (settings.paperWidth !in setOf(58, 80)) errors += "Paper width must be 58mm or 80mm"
        if (settings.cutterEnabled && settings.paperWidth == 58) errors += "Cutter must remain disabled for the default 58mm profile"
        validateUrl(settings.googleReviewUrl, "QR URL", errors)
        return SettingsValidationResult(errors.isEmpty(), errors)
    }

    fun validateInvoiceSettings(settings: InvoiceSettings): SettingsValidationResult {
        val errors = mutableListOf<String>()
        if (settings.invoicePrefix.isBlank()) errors += "Invoice prefix is required"
        if (settings.nextInvoiceSequence <= 0) errors += "Next invoice sequence must be positive"
        return SettingsValidationResult(errors.isEmpty(), errors)
    }

    fun validateAppointmentSettings(settings: AppointmentSettings): SettingsValidationResult {
        val errors = mutableListOf<String>()
        if (settings.slotDurationMinutes <= 0) errors += "Slot duration must be positive"
        if (settings.defaultAppointmentDurationMinutes <= 0) errors += "Default appointment duration must be positive"
        if (settings.defaultReminderMinutes < 0) errors += "Reminder minutes cannot be negative"
        return SettingsValidationResult(errors.isEmpty(), errors)
    }

    fun validateTaxSettings(settings: TaxSettings): SettingsValidationResult {
        val errors = mutableListOf<String>()
        if (settings.taxRateBasisPoints !in 0..10_000) errors += "Tax basis points must be between 0 and 10000"
        if (!settings.taxEnabled && settings.taxRateBasisPoints != 0) errors += "Disabled tax cannot have a non-zero rate"
        return SettingsValidationResult(errors.isEmpty(), errors)
    }

    fun validateDeviceSettings(settings: DeviceSettings): SettingsValidationResult {
        val errors = mutableListOf<String>()
        if (settings.deviceId.isBlank()) errors += "Device id is required"
        if (settings.deviceName.isBlank()) errors += "Device name is required"
        if (settings.branchId.toString().isBlank()) errors += "Branch is required"
        return SettingsValidationResult(errors.isEmpty(), errors)
    }

    private fun validatePhone(phone: String?, errors: MutableList<String>) {
        if (phone != null && phone.isNotBlank() && !phone.matches(Regex("^[+0-9 ()-]{7,20}$"))) errors += "Phone format is invalid"
    }

    private fun validateEmail(email: String?, errors: MutableList<String>) {
        if (email != null && email.isNotBlank() && !email.matches(Regex("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$"))) errors += "Email format is invalid"
    }

    private fun validateUrl(url: String?, label: String, errors: MutableList<String>) {
        if (url != null && url.isNotBlank() && !(url.startsWith("https://") || url.startsWith("http://"))) errors += "$label must start with http:// or https://"
    }
}
