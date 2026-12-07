package com.margelo.nitro.renderer

import android.content.Context
import android.content.MutableContextWrapper
import android.content.res.Configuration
import android.view.ViewGroup
import androidx.fragment.app.FragmentActivity
import java.util.WeakHashMap

interface ActivityAttachment {
  fun onActivityAttached(activity: FragmentActivity)

  fun onActivityDetached()

  /** The Activity took a configuration change without being recreated, which it does for dark mode when its manifest entry handles `uiMode`. */
  fun onConfigurationChanged(configuration: Configuration) {}
}

object AndroidHost {
  private var currentActivity: FragmentActivity? = null
  private var currentRootContainer: ViewGroup? = null
  private var viewContext: MutableContextWrapper? = null
  private val attachments = WeakHashMap<ActivityAttachment, Unit>()
  val activity: FragmentActivity
    get() = checkNotNull(currentActivity) { "The NitroUI Activity is detached." }

  internal val rootContainer: ViewGroup
    get() = checkNotNull(currentRootContainer) { "The NitroUI Activity is detached." }

  internal var keyboardDismissal: KeyboardDismissal? = null
    private set

  val context: Context
    get() = checkNotNull(viewContext) { "Attach the Android host before creating views." }

  var viewportSize = Size(0.0, 0.0)
    private set

  var reload: (() -> Unit)? = null

  fun clearSession() {
    HybridApplication.clearRoot()
    attachments.clear()
  }

  fun register(attachment: ActivityAttachment) {
    attachments[attachment] = Unit
  }

  fun attach(activity: FragmentActivity, reload: () -> Unit) {
    check(currentActivity == null || currentActivity === activity) {
      "NitroUI currently supports one Activity per process."
    }
    val content = activity.findViewById<ViewGroup>(android.R.id.content)
    if (currentActivity == null) {
      // Capture the fragment container before attaching window observers and presentations.
      val root = content.getChildAt(0)
      check(content.childCount == 1 && root is ViewGroup) {
        "The Activity must contain the NitroUI root container."
      }
      currentRootContainer = root
    }
    currentActivity = activity
    if (keyboardDismissal == null) keyboardDismissal = KeyboardDismissal(activity)
    val wrapper = viewContext
    if (wrapper == null) viewContext = MutableContextWrapper(activity)
    else wrapper.baseContext = activity
    this.reload = reload
    val density = content.resources.displayMetrics.density.toDouble()
    viewportSize = Size(content.width / density, content.height / density)
    for (attachment in registeredAttachments()) attachment.onActivityAttached(activity)
  }

  fun changeConfiguration(activity: FragmentActivity) {
    if (currentActivity !== activity) return
    val configuration = activity.resources.configuration
    for (attachment in registeredAttachments()) attachment.onConfigurationChanged(configuration)
  }

  private fun registeredAttachments() = buildList { for (attachment in attachments.keys) add(attachment) }

  fun detach(activity: FragmentActivity, preserve: Boolean) {
    if (currentActivity !== activity) return
    keyboardDismissal?.close()
    keyboardDismissal = null
    for (attachment in registeredAttachments()) attachment.onActivityDetached()
    viewContext?.baseContext = activity.applicationContext
    reload = null
    currentRootContainer = null
    currentActivity = null
    if (!preserve) {
      HybridApplication.clearRoot()
      attachments.clear()
      viewContext = null
    }
  }
}
