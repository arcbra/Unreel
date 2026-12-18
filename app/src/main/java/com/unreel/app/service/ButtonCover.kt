// SPDX-License-Identifier: GPL-3.0-or-later
package com.unreel.app.service

import android.accessibilityservice.AccessibilityService
import android.content.res.Configuration
import android.graphics.Color
import android.graphics.PixelFormat
import android.graphics.Rect
import android.os.Build
import android.view.Gravity
import android.view.View
import android.view.WindowManager
import android.widget.Toast

/**
 * A plain rectangle that Unreel draws ON TOP of a button of another app (for example, the
 * "Shorts" tab of YouTube's bottom bar).
 *
 * Android doesn't let one app hide or change the buttons of another app. What an accessibility
 * service CAN do is add its own window above everything (TYPE_ACCESSIBILITY_OVERLAY, which needs
 * no extra permission). So we paint a rectangle with the same colour as the bar, exactly where
 * the button is:
 * - the button disappears from view, and
 * - taps land on our rectangle instead of the button, so they do nothing except show [message].
 */
class ButtonCover(
    private val service: AccessibilityService,
    private val message: String,
) {
    private val windowManager = service.getSystemService(WindowManager::class.java)
    private var view: View? = null
    private val currentBounds = Rect()

    val isShowing: Boolean
        get() = view != null

    /** Shows the cover over [bounds] (screen coordinates), or moves it if it was elsewhere. */
    fun showAt(bounds: Rect) {
        if (view != null && bounds == currentBounds) return // Already in place: nothing to do.
        hide()

        val cover = View(service).apply {
            setBackgroundColor(backgroundColor())
            // So screen readers (TalkBack) announce something meaningful.
            contentDescription = message
            setOnClickListener {
                Toast.makeText(service, message, Toast.LENGTH_SHORT).show()
            }
        }

        val params = WindowManager.LayoutParams(
            bounds.width(),
            bounds.height(),
            WindowManager.LayoutParams.TYPE_ACCESSIBILITY_OVERLAY,
            // NOT_FOCUSABLE: the keyboard and the "back" button keep going to the app below.
            // LAYOUT_IN_SCREEN + LAYOUT_NO_LIMITS: x/y are measured from the top-left corner of
            // the screen, the same coordinates that getBoundsInScreen() gives us.
            WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE or
                WindowManager.LayoutParams.FLAG_LAYOUT_IN_SCREEN or
                WindowManager.LayoutParams.FLAG_LAYOUT_NO_LIMITS,
            PixelFormat.TRANSLUCENT,
        ).apply {
            gravity = Gravity.TOP or Gravity.START
            x = bounds.left
            y = bounds.top
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                layoutInDisplayCutoutMode =
                    WindowManager.LayoutParams.LAYOUT_IN_DISPLAY_CUTOUT_MODE_SHORT_EDGES
            }
        }

        windowManager.addView(cover, params)
        view = cover
        currentBounds.set(bounds)
    }

    fun hide() {
        view?.let { windowManager.removeView(it) }
        view = null
        currentBounds.setEmpty()
    }

    /**
     * Instagram and YouTube follow the phone's light/dark theme, so we pick the colour of their
     * bottom bar in each case.
     */
    private fun backgroundColor(): Int {
        val nightMode = service.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK
        return if (nightMode == Configuration.UI_MODE_NIGHT_YES) DARK_BAR else Color.WHITE
    }

    private companion object {
        val DARK_BAR = Color.rgb(0x0F, 0x0F, 0x0F)
    }
}
