package com.example.data

import android.app.ActivityOptions
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.content.res.Resources
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.Drawable
import android.net.Uri
import android.provider.Settings
import android.util.LruCache
import android.view.View
import androidx.core.graphics.createBitmap
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.xmlpull.v1.XmlPullParser

class AppRepository(private val context: Context) {

    private val pm: PackageManager = context.packageManager
    private val iconCache = LruCache<String, Bitmap>(96)

    /**
     * Queries real launchable apps installed on the device.
     * Applies any selected external third-party icon pack's appfilter.xml mapping seamlessly.
     */
    suspend fun loadInstalledApps(externalIconPackPkg: String? = null): List<InstalledAppInfo> =
        withContext(Dispatchers.IO) {
            val intent = Intent(Intent.ACTION_MAIN).addCategory(Intent.CATEGORY_LAUNCHER)
            val resolved = pm.queryIntentActivities(intent, 0)

            val iconPackMap: Map<String, String>
            val iconPackRes: Resources?
            if (!externalIconPackPkg.isNullOrBlank()) {
                val resPair = loadExternalIconPack(externalIconPackPkg)
                iconPackRes = resPair.first
                iconPackMap = resPair.second
            } else {
                iconPackRes = null
                iconPackMap = emptyMap()
            }

            val apps = resolved.mapNotNull { info ->
                val activityInfo = info.activityInfo ?: return@mapNotNull null
                val pkg = activityInfo.packageName
                val act = activityInfo.name
                val label = info.loadLabel(pm)?.toString().orEmpty().ifBlank { pkg }
                val isSelf = pkg == context.packageName

                val cacheKey = "${externalIconPackPkg ?: "sys"}:$pkg/$act"
                val cached = iconCache.get(cacheKey)
                val bitmap = cached ?: run {
                    val drawable = findIconPackDrawable(
                        packPkg = externalIconPackPkg,
                        packRes = iconPackRes,
                        appFilter = iconPackMap,
                        targetPkg = pkg,
                        targetActivity = act,
                    ) ?: runCatching { info.loadIcon(pm) }.getOrNull()
                    drawable?.toSquareBitmap(120)?.also { iconCache.put(cacheKey, it) }
                }

                InstalledAppInfo(
                    packageName = pkg,
                    activityName = act,
                    label = label,
                    iconBitmap = bitmap,
                    isElecLauch = isSelf,
                )
            }

            apps.distinctBy { "${it.packageName}/${it.activityName}" }
                .sortedWith(compareBy({ !it.isElecLauch }, { it.label.lowercase() }))
        }

    /**
     * Discovers installed third-party ADW / Nova / Apex-compatible icon pack APKs.
     */
    suspend fun loadInstalledIconPacks(): List<IconPackInfo> = withContext(Dispatchers.IO) {
        val actions = listOf(
            "org.adw.launcher.THEMES",
            "com.novalauncher.THEME",
            "com.anddoes.launcher.THEME",
        )
        val found = linkedMapOf<String, IconPackInfo>()
        for (action in actions) {
            val query = Intent(action)
            val list = runCatching { pm.queryIntentActivities(query, 0) }.getOrDefault(emptyList())
            for (ri in list) {
                val pkg = ri.activityInfo?.packageName ?: continue
                if (found.containsKey(pkg) || pkg == context.packageName) continue
                val label = ri.loadLabel(pm)?.toString().orEmpty().ifBlank { pkg }
                val icon = runCatching { ri.loadIcon(pm)?.toSquareBitmap(128) }.getOrNull()
                found[pkg] = IconPackInfo(packageName = pkg, label = label, previewBitmap = icon)
            }
        }
        found.values.sortedBy { it.label.lowercase() }
    }

    fun launchApp(app: InstalledAppInfo, sourceView: View? = null): Boolean {
        val launchIntent = Intent(Intent.ACTION_MAIN).apply {
            addCategory(Intent.CATEGORY_LAUNCHER)
            component = ComponentName(app.packageName, app.activityName)
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED
        }
        return runCatching {
            val options = if (sourceView != null) {
                ActivityOptions.makeScaleUpAnimation(
                    sourceView,
                    sourceView.width / 2,
                    sourceView.height / 2,
                    sourceView.width.coerceAtLeast(1),
                    sourceView.height.coerceAtLeast(1),
                ).toBundle()
            } else {
                null
            }
            context.startActivity(launchIntent, options)
            true
        }.getOrDefault(false)
    }

    fun openAppInfo(packageName: String) {
        runCatching {
            val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS).apply {
                data = Uri.fromParts("package", packageName, null)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }
    }

    private fun loadExternalIconPack(packPkg: String): Pair<Resources?, Map<String, String>> {
        val resources = runCatching { pm.getResourcesForApplication(packPkg) }.getOrNull()
            ?: return null to emptyMap()
        val mapping = mutableMapOf<String, String>()
        runCatching {
            val xmlId = resources.getIdentifier("appfilter", "xml", packPkg)
            if (xmlId != 0) {
                val parser = resources.getXml(xmlId)
                var eventType = parser.eventType
                while (eventType != XmlPullParser.END_DOCUMENT) {
                    if (eventType == XmlPullParser.START_TAG && parser.name == "item") {
                        val comp = parser.getAttributeValue(null, "component")
                        val draw = parser.getAttributeValue(null, "drawable")
                        if (!comp.isNullOrBlank() && !draw.isNullOrBlank()) {
                            val normalized = comp.removePrefix("ComponentInfo{").removeSuffix("}")
                            mapping[normalized] = draw
                        }
                    }
                    eventType = parser.next()
                }
            }
        }
        return resources to mapping
    }

    @Suppress("DiscouragedApi")
    private fun findIconPackDrawable(
        packPkg: String?,
        packRes: Resources?,
        appFilter: Map<String, String>,
        targetPkg: String,
        targetActivity: String,
    ): Drawable? {
        if (packPkg.isNullOrBlank() || packRes == null) return null
        val drawableName = appFilter["$targetPkg/$targetActivity"]
            ?: appFilter.entries.firstOrNull { it.key.startsWith("$targetPkg/") }?.value
            ?: return null
        val resId = packRes.getIdentifier(drawableName, "drawable", packPkg)
        if (resId == 0) return null
        return runCatching { packRes.getDrawable(resId, null) }.getOrNull()
    }

    private fun Drawable.toSquareBitmap(sizePx: Int): Bitmap {
        val bitmap = createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        setBounds(0, 0, sizePx, sizePx)
        draw(canvas)
        return bitmap
    }
}
