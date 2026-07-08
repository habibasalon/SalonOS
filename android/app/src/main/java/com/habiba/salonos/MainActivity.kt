package com.habiba.salonos

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.habiba.salonos.core.navigation.AppNavGraph
import com.habiba.salonos.core.ui.theme.HabibaPrinterSDKTheme

/**
 * The single Activity that hosts the entire Compose UI.
 *
 * Design decisions:
 * - Single Activity: the recommended pattern for Compose apps. Navigation
 *   between screens happens inside [AppNavGraph] — no Intent cost.
 * - [enableEdgeToEdge]: extends drawing area to system bar regions so the
 *   app looks full-bleed. Individual screens handle insets via
 *   [safeDrawingPadding] in [AppNavGraph], not here.
 * - This class has no business logic. It is purely a lifecycle bridge between
 *   the Android framework and the Compose tree.
 */
class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            HabibaPrinterSDKTheme {
                AppNavGraph()
            }
        }
    }
}
