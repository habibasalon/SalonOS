package com.habiba.salonos.appointments.domain

import java.time.LocalDate
import java.time.format.DateTimeFormatter

class AppointmentNumberGenerator {
    fun generate(branchCode: String, sequence: Int): String {
        val dateStr = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"))
        val seqStr = sequence.toString().padStart(4, '0')
        return "HB-\$branchCode-\$dateStr-\$seqStr"
    }
}
