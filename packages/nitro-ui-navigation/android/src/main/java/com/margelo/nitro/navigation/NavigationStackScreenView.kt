package com.margelo.nitro.navigation

import android.content.Context
import android.text.SpannableString
import android.text.Spanned
import android.text.style.ForegroundColorSpan
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.Toolbar
import androidx.core.graphics.Insets
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.color.MaterialColors

// Keep the fragment transition on its own view so app updates can still style the content.
internal class NavigationStackScreenView(context: Context, val content: View) : LinearLayout(context) {
  private var toolbar = makeToolbar()
  private var navigationIconTint: Int? = null
  private var systemInsets = Insets.NONE

  init {
    orientation = VERTICAL
    val toolbarHeight = (56 * resources.displayMetrics.density).toInt()
    addView(toolbar, LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, toolbarHeight))
    addView(content, LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT))
    ViewCompat.setOnApplyWindowInsetsListener(this) { _, insets ->
      val types = WindowInsetsCompat.Type.systemBars() or WindowInsetsCompat.Type.displayCutout()
      systemInsets = insets.getInsets(types)
      updatePadding()
      insets
    }
  }

  private fun makeToolbar(): Toolbar {
    val toolbar = Toolbar(context)
    toolbar.visibility = GONE
    return toolbar
  }

  /** Builds the header again from the theme, which a switch between light and dark mode changed. It stays hidden until its next update. */
  fun rebuildHeader() {
    val replacement = makeToolbar()
    removeView(toolbar)
    addView(replacement, 0, toolbar.layoutParams)
    toolbar = replacement
    background = null
    updatePadding()
  }

  fun updateHeader(
    title: String?,
    tint: Int?,
    shown: Boolean,
    canGoBack: Boolean,
    onBack: View.OnClickListener?,
  ): Boolean {
    toolbar.title = headerTitle(title.orEmpty(), tint)
    if (canGoBack != (toolbar.navigationIcon != null) || (canGoBack && tint != navigationIconTint)) {
      if (canGoBack) {
        toolbar.setNavigationIcon(com.margelo.nitroui.runtime.R.drawable.nitro_arrow_back)
        if (tint != null) toolbar.navigationIcon?.mutate()?.setTint(tint)
      } else {
        toolbar.navigationIcon = null
      }
      navigationIconTint = tint
    }
    toolbar.setNavigationOnClickListener(onBack)
    val visibility = if (shown) VISIBLE else GONE
    if (toolbar.visibility == visibility) return false
    toolbar.visibility = visibility
    if (shown) setBackgroundColor(headerBackground()) else background = null
    updatePadding()
    return true
  }

  private fun headerBackground() =
    MaterialColors.getColor(context, android.R.attr.colorBackground, "NavigationStackScreen")

  fun clearBackAction() {
    toolbar.setNavigationOnClickListener(null)
  }

  private fun headerTitle(title: String, tint: Int?): CharSequence {
    if (tint == null) return title
    val styled = SpannableString(title)
    styled.setSpan(ForegroundColorSpan(tint), 0, title.length, Spanned.SPAN_INCLUSIVE_INCLUSIVE)
    return styled
  }

  private fun updatePadding() {
    val insets = if (toolbar.visibility == VISIBLE) systemInsets else Insets.NONE
    setPadding(insets.left, insets.top, insets.right, 0)
  }

  override fun dispatchTouchEvent(event: MotionEvent): Boolean {
    return isEnabled && super.dispatchTouchEvent(event)
  }
}
