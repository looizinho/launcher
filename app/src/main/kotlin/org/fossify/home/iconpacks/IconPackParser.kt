package com.seuapp.launcher.iconpacks

import android.content.ComponentName
import android.content.Context
import android.content.res.Resources
import android.util.Xml
import org.xmlpull.v1.XmlPullParser

data class IconPackMapping(
  val map: Map<ComponentName, String>,
  val iconBack: List<String>,
  val iconMask: String?,
  val iconUpon: String?,
  val scale: Float?
)

object IconPackParser {
  fun parse(context: Context, packPkg: String): IconPackMapping {
    val packCtx = context.createPackageContext(packPkg, 0)
    val res: Resources = packCtx.resources

    fun openAppFilter(): XmlPullParser? {
      // assets/appfilter.xml
      runCatching {
        val parser = Xml.newPullParser()
        packCtx.assets.open("appfilter.xml").use { input ->
          parser.setInput(input, "UTF-8")
          return parser
        }
      }
      // res/xml/appfilter.xml
      runCatching {
        val id = res.getIdentifier("appfilter", "xml", packPkg)
        if (id != 0) return res.getXml(id)
      }
      return null
    }

    val parser = openAppFilter() ?: return IconPackMapping(emptyMap(), emptyList(), null, null, null)

    val map = mutableMapOf<ComponentName, String>()
    val backs = mutableListOf<String>()
    var mask: String? = null
    var upon: String? = null
    var scale: Float? = null

    var event = parser.eventType
    while (event != XmlPullParser.END_DOCUMENT) {
      if (event == XmlPullParser.START_TAG) {
        when (parser.name.lowercase()) {
          "item" -> {
            val comp = parser.getAttributeValue(null, "component")
            val drawable = parser.getAttributeValue(null, "drawable")
            if (!comp.isNullOrBlank() && !drawable.isNullOrBlank()) {
              // ComponentInfo{com.foo/.MainActivity}
              val cname = comp.substringAfter('{').substringBefore('}')
              val pkg = cname.substringBefore('/')
              val cls = cname.substringAfter('/')
              val klass = if (cls.startsWith(".")) pkg + cls else cls
              map[ComponentName(pkg, klass)] = drawable
            }
          }
          "iconback" -> {
            (0 until parser.attributeCount).forEach { i ->
              val v = parser.getAttributeValue(i)
              if (!v.isNullOrBlank()) backs += v
            }
          }
          "iconmask" -> mask = parser.getAttributeValue(null, "img")
          "iconupon" -> upon = parser.getAttributeValue(null, "img")
          "scale" -> parser.getAttributeValue(null, "factor")?.toFloatOrNull()?.let { scale = it }
        }
      }
      event = parser.next()
    }

    return IconPackMapping(map, backs, mask, upon, scale)
  }
}
