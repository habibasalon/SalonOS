package com.habiba.salonos.customers.mapper

import com.habiba.salonos.customers.data.local.CustomerEntity
import com.habiba.salonos.customers.domain.Customer
import com.habiba.salonos.shared.domain.money.CurrencyCode
import com.habiba.salonos.shared.domain.money.Money

fun CustomerEntity.toDomain(): Customer {
    return Customer(
        id = id,
        branchId = branchId,
        firstName = firstName,
        lastName = lastName,
        phone = phone,
        alternatePhone = alternatePhone,
        email = email,
        gender = gender,
        birthday = birthday,
        anniversary = anniversary,
        address = address,
        city = city,
        notes = notes,
        referralSource = referralSource,
        preferredStaffId = preferredStaffId,
        preferredLanguage = preferredLanguage,
        loyaltyPoints = loyaltyPoints,
        totalVisits = totalVisits,
        totalSpent = Money.fromMinor(totalSpentMinor, CurrencyCode.valueOf(totalSpentCurrency)),
        lastVisit = lastVisit,
        status = status,
        syncState = syncState,
        createdAt = createdAt,
        updatedAt = updatedAt,
        deletedAt = deletedAt
    )
}

fun Customer.toEntity(): CustomerEntity {
    return CustomerEntity(
        id = id,
        branchId = branchId,
        firstName = firstName,
        lastName = lastName,
        phone = phone,
        alternatePhone = alternatePhone,
        email = email,
        gender = gender,
        birthday = birthday,
        anniversary = anniversary,
        address = address,
        city = city,
        notes = notes,
        referralSource = referralSource,
        preferredStaffId = preferredStaffId,
        preferredLanguage = preferredLanguage,
        loyaltyPoints = loyaltyPoints,
        totalVisits = totalVisits,
        totalSpentMinor = totalSpent.amountMinor,
        totalSpentCurrency = totalSpent.currency.name,
        lastVisit = lastVisit,
        status = status,
        syncState = syncState,
        createdAt = createdAt,
        updatedAt = updatedAt,
        deletedAt = deletedAt
    )
}
