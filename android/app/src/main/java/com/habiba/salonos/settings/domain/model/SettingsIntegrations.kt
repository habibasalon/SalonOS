package com.habiba.salonos.settings.domain.model

import com.habiba.salonos.printer.receipt.PrinterProfile
import com.habiba.salonos.printer.receipt.ReceiptSnapshot

fun ReceiptSettings.toPrinterProfile(): PrinterProfile = PrinterProfile(
    charactersPerLine = charactersPerLine,
    paperWidthMm = paperWidth,
    encoding = "UTF-8",
    codePage = null,
    cutterSupported = cutterEnabled,
    feedLinesAfterPrint = 3
)

fun ReceiptSnapshot.withSettings(snapshot: BranchSettingsSnapshot): ReceiptSnapshot {
    val business = snapshot.businessProfile
    val receipt = snapshot.receiptSettings
    val branch = snapshot.branch
    val branchLine = branch?.addressLine1?.takeIf { it.isNotBlank() }
    val footer = listOfNotNull(
        receipt?.thankYouMessage,
        receipt?.footerMessage,
        branchLine
    ).firstOrNull { it.isNotBlank() } ?: footer
    return copy(
        businessName = if (receipt?.showBusinessName != false) business?.businessName ?: businessName else "",
        footer = footer
    )
}
