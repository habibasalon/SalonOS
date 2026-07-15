/**
 * Utility package — Habiba Printer SDK
 *
 * Intended for:
 * - Pure Kotlin extension functions (e.g. ByteArray.toHexString())
 * - Application-wide constants (e.g. BT_SCAN_TIMEOUT_MS)
 * - Shared helpers that do not belong to any specific layer
 *
 * Rules:
 * - No Android framework imports (Context, etc.) — keep utilities pure Kotlin
 *   where possible. Framework-dependent helpers go in a sub-package.
 * - No ViewModel, Repository, or Composable references — this package has
 *   zero outbound dependencies inside the project.
 *
 * Empty in Phase 1. Phase 2 will add ESC/POS byte-building utilities here.
 */
package com.habiba.salonos.shared.util
