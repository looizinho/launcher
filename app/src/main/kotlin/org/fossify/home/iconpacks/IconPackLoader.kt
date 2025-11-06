package com.seuapp.launcher.iconpacks

import android.content.ComponentName
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.Drawable
import android.util.LruCache
import androidx.core.graphics.drawable.toBitmap

class IconPackLoader(
  private val context: Context,
  private val packPkg: String
) {
  private val packCtx = context.createPackageContext(packPkg, 0)
  private val res = packCtx.resources
  private val cache = LruCache<String, Drawable>(256)
  private val mapping = IconPackParser.parse(context, packPkg)

  private fun loadDrawableByName(name: String): Drawable? {
    val key = "res:$name"
    cache.get(key)?.let { return it }
    val id = res.getIdentifier(name, "drawable", packPkg)
      .takeIf { it != 0 } ?: res.getIdentifier(name, "mipmap", packPkg)
    if (id == 0) return null
    return res.getDrawable(id, packCtx.theme).also { cache.put(key, it) }
  }

  fun loadFor(component: ComponentName, defaultIcon: Drawable): Drawable {
    val name = mapping.map[component]
      ?: mapping.map[ComponentName(component.packageName, component.packageName)] // fallback raro
      ?: return defaultIcon

    val base = loadDrawableByName(name) ?: return defaultIcon

    // Sem efeitos → retorna direto
    if (mapping.iconBack.isEmpty() && mapping.iconMask == null && mapping.iconUpon == null) {
      return base
    }

    val size = 192 // px-alvo; ajuste ao teu grid
    val bmp = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
    val c = Canvas(bmp)

    // BACK
    mapping.iconBack.firstOrNull()?.let { back ->
      loadDrawableByName(back)?.apply {
        setBounds(0, 0, size, size)
        draw(c)
      }
    }

    // BASE com escala
    val s = mapping.scale ?: 1.0f
    val pad = ((1.0f - s) * size / 2f).toInt()
    base.setBounds(pad, pad, size - pad, size - pad)
    base.draw(c)

    // UPON (overlay)
    mapping.iconUpon?.let { upon ->
      loadDrawableByName(upon)?.apply {
        setBounds(0, 0, size, size)
        draw(c)
      }
    }

    return android.graphics.drawable.BitmapDrawable(context.resources, bmp)
  }
}
