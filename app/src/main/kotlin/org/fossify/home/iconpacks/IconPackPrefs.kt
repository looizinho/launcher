package org.fossify.home.iconpacks

import android.content.Context
import androidx.core.content.edit

private const val PREFS = "icon_pack_prefs"
private const val KEY_PKG = "icon_pack_pkg"

object IconPackPrefs {
  fun getSelected(context: Context): String? =
    context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString(KEY_PKG, null)

  fun setSelected(context: Context, pkg: String?) {
    context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit {
      if (pkg == null) remove(KEY_PKG) else putString(KEY_PKG, pkg)
    }
  }
}
