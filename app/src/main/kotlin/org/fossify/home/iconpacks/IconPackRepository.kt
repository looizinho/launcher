package org.fossify.home.iconpacks

import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.pm.ResolveInfo

private val ICON_PACK_ACTIONS = listOf(
  "com.novalauncher.THEME",
  "com.anddoes.launcher.THEME",
  "com.teslacoilsw.launcher.THEME",
  "org.adw.launcher.THEMES",
  "com.gau.go.launcherex.theme",
  "org.adw.launcher.icons.ACTION_PICK_ICON"
)

data class IconPackInfo(
  val packageName: String,
  val label: String
)

object IconPackRepository {
  fun discover(context: Context): List<IconPackInfo> {
    val pm = context.packageManager
    val packs = mutableMapOf<String, IconPackInfo>()

    for (action in ICON_PACK_ACTIONS) {
      val intent = Intent(action)
      val results: List<ResolveInfo> =
        pm.queryIntentActivities(intent, PackageManager.MATCH_DEFAULT_ONLY)
      for (ri in results) {
        val pkg = ri.activityInfo.packageName
        val label = ri.loadLabel(pm)?.toString() ?: pkg
        packs[pkg] = IconPackInfo(pkg, label)
      }
    }
    return packs.values.sortedBy { it.label.lowercase() }
  }
}
