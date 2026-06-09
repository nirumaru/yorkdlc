package com.example.yorkdlc.ui.util

import android.widget.ImageView
import com.example.yorkdlc.R

/**
 * Loads a drawable by resource name stored in imageUrl.
 * Falls back to ic_launcher_background if the name is blank or not found.
 */
fun ImageView.loadDrawable(resourceName: String) {
    val resId = if (resourceName.isNotBlank()) {
        context.resources.getIdentifier(resourceName, "drawable", context.packageName)
    } else 0
    setImageResource(if (resId != 0) resId else R.drawable.ic_launcher_background)
}
