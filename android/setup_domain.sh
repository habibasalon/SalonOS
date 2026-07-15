#!/bin/bash
mkdir -p app/src/main/java/com/habiba/salonos/appointments/domain/events
mkdir -p app/src/main/java/com/habiba/salonos/appointments/domain/repository
mkdir -p app/src/main/java/com/habiba/salonos/appointments/domain/validation
mkdir -p app/src/main/java/com/habiba/salonos/appointments/data/local
mkdir -p app/src/main/java/com/habiba/salonos/appointments/data/repository
mkdir -p app/src/main/java/com/habiba/salonos/appointments/mapper
mkdir -p app/src/main/java/com/habiba/salonos/appointments/presentation/calendar
mkdir -p app/src/main/java/com/habiba/salonos/appointments/presentation/create
mkdir -p app/src/main/java/com/habiba/salonos/appointments/presentation/detail
mkdir -p app/src/main/java/com/habiba/salonos/appointments/presentation/edit
mkdir -p app/src/main/java/com/habiba/salonos/appointments/presentation/list

cd app/src/main/java/com/habiba/salonos/appointments/domain

cat << 'INNER_EOF' > AppointmentStatus.kt
package com.habiba.salonos.appointments.domain

enum class AppointmentStatus {
    DRAFT, SCHEDULED, CONFIRMED, CHECKED_IN, IN_SERVICE, WAITING_PAYMENT, COMPLETED, NO_SHOW, CANCELLED
}
INNER_EOF

cat << 'INNER_EOF' > SyncPriority.kt
package com.habiba.salonos.appointments.domain

enum class SyncPriority {
    CRITICAL, HIGH, NORMAL, LOW
}
INNER_EOF

cat << 'INNER_EOF' > AppointmentColor.kt
package com.habiba.salonos.appointments.domain

enum class AppointmentColor {
    Default, VIP, Bridal, Urgent, Blocked
}
INNER_EOF

cat << 'INNER_EOF' > BookingSource.kt
package com.habiba.salonos.appointments.domain

enum class BookingSource {
    WalkIn, Phone, WhatsApp, Instagram, Facebook, Website, Referral
}
INNER_EOF

cat << 'INNER_EOF' > events/DomainEvent.kt
package com.habiba.salonos.appointments.domain.events

import java.time.LocalDateTime
import java.util.UUID

interface DomainEvent {
    val id: UUID
    val timestamp: LocalDateTime
}

data class AppointmentCreated(
    override val id: UUID = UUID.randomUUID(),
    val appointmentId: UUID,
    override val timestamp: LocalDateTime = LocalDateTime.now()
) : DomainEvent

data class CustomerCheckedIn(
    override val id: UUID = UUID.randomUUID(),
    val appointmentId: UUID,
    val customerId: UUID,
    override val timestamp: LocalDateTime = LocalDateTime.now()
) : DomainEvent

data class AppointmentCompleted(
    override val id: UUID = UUID.randomUUID(),
    val appointmentId: UUID,
    override val timestamp: LocalDateTime = LocalDateTime.now()
) : DomainEvent
INNER_EOF

cat << 'INNER_EOF' > AppointmentService.kt
package com.habiba.salonos.appointments.domain

import java.math.BigDecimal
import java.util.UUID

data class AppointmentService(
    val appointmentId: UUID,
    val serviceId: UUID,
    val price: BigDecimal,
    val durationMinutes: Int
)
INNER_EOF

cat << 'INNER_EOF' > AppointmentStaff.kt
package com.habiba.salonos.appointments.domain

import java.util.UUID

data class AppointmentStaff(
    val appointmentId: UUID,
    val employeeId: UUID,
    val role: String
)
INNER_EOF

cat << 'INNER_EOF' > AppointmentTimeline.kt
package com.habiba.salonos.appointments.domain

import java.time.LocalDateTime
import java.util.UUID

data class AppointmentTimeline(
    val id: UUID,
    val appointmentId: UUID,
    val oldStatus: AppointmentStatus?,
    val newStatus: AppointmentStatus,
    val changedBy: UUID?,
    val timestamp: LocalDateTime
)
INNER_EOF

cat << 'INNER_EOF' > AppointmentReminder.kt
package com.habiba.salonos.appointments.domain

import java.time.LocalDateTime
import java.util.UUID

data class AppointmentReminder(
    val id: UUID,
    val appointmentId: UUID,
    val channel: String,
    val scheduledAt: LocalDateTime,
    val sentAt: LocalDateTime?,
    val status: String,
    val attempts: Int
)
INNER_EOF

cat << 'INNER_EOF' > AppointmentNumberGenerator.kt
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
INNER_EOF

