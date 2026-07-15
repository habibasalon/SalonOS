package com.habiba.salonos.analytics.export

interface ReportExporter<Report> {
    fun exportToCsv(report: Report): String
    fun exportToPdf(report: Report): ByteArray
}
