package app.olauncher.helper

import android.appwidget.AppWidgetHost
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProviderInfo
import android.content.Context
import android.graphics.drawable.Drawable
import android.os.UserManager
import android.util.Log
import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import app.olauncher.R
import app.olauncher.data.Constants
import app.olauncher.data.Prefs
import app.olauncher.databinding.DialogWidgetOptionsBinding
import app.olauncher.databinding.ItemWidgetPickerBinding
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

fun clampWidgetHeightDp(heightDp: Int): Int =
    heightDp.coerceIn(Constants.WIDGET_MIN_HEIGHT_DP, Constants.WIDGET_MAX_HEIGHT_DP)

fun stepWidgetHeightDp(currentHeightDp: Int, deltaDp: Int): Int =
    clampWidgetHeightDp(currentHeightDp + deltaDp)

fun clampWidgetWidthDp(widthDp: Int, maxWidthDp: Int): Int {
    val safeMax = maxOf(Constants.WIDGET_MIN_WIDTH_DP, maxWidthDp)
    return widthDp.coerceIn(Constants.WIDGET_MIN_WIDTH_DP, safeMax)
}

fun stepWidgetWidthDp(currentWidthDp: Int, deltaDp: Int, maxWidthDp: Int): Int {
    val base = if (currentWidthDp <= 0) maxWidthDp else currentWidthDp
    return clampWidgetWidthDp(base + deltaDp, maxWidthDp)
}

fun clampWidgetPosition(
    x: Int,
    y: Int,
    widgetWidth: Int,
    widgetHeight: Int,
    parentWidth: Int,
    parentHeight: Int,
): Pair<Int, Int> {
    val maxX = maxOf(0, parentWidth - widgetWidth)
    val maxY = maxOf(0, parentHeight - widgetHeight)
    return x.coerceIn(0, maxX) to y.coerceIn(0, maxY)
}

fun hasValidWidgetId(widgetId: Int): Boolean = widgetId > 0

fun appendWidgetLogLine(existing: String, line: String, maxLines: Int = 50): String {
    val lines = if (existing.isBlank()) mutableListOf() else existing.lines().toMutableList()
    lines.add(line)
    val trimmed = if (lines.size > maxLines) lines.takeLast(maxLines) else lines
    return trimmed.joinToString("\n")
}

object WidgetLogger {
    private const val TAG = "OlauncherWidget"
    private val timeFormat = SimpleDateFormat("HH:mm:ss.SSS", Locale.US)

    fun log(prefs: Prefs, message: String) {
        runCatching { Log.d(TAG, message) }
        val entry = "[${timeFormat.format(Date())}] $message"
        prefs.widgetDebugLog = appendWidgetLogLine(prefs.widgetDebugLog, entry)
    }
}

fun formatWidgetDimensionsDp(minWidthDp: Int, minHeightDp: Int): String =
    "$minWidthDp × $minHeightDp dp"

fun sortWidgetLabels(items: List<Pair<String, String>>): List<Pair<String, String>> =
    items.sortedWith(
        compareBy<Pair<String, String>> { it.first.lowercase() }
            .thenBy { it.second.lowercase() }
    )

fun createWidgetHost(context: Context): AppWidgetHost =
    AppWidgetHost(context.applicationContext, Constants.WIDGET_HOST_ID)

data class WidgetOption(
    val providerInfo: AppWidgetProviderInfo,
    val appName: String,
    val widgetLabel: String,
    val dimensionsText: String,
    val icon: Drawable?,
)

/** Loads installed AppWidget providers across active user profiles, sorted cleanly by app and widget name. */
fun loadInstalledWidgets(context: Context): List<WidgetOption> {
    val pm = context.packageManager
    val appWidgetManager = AppWidgetManager.getInstance(context)
    val userManager = context.getSystemService(UserManager::class.java)
    val profiles = runCatching { userManager?.userProfiles }.getOrNull().orEmpty()
    val providers = if (profiles.isNotEmpty()) {
        profiles.flatMap { profile ->
            runCatching { appWidgetManager.getInstalledProvidersForProfile(profile) }
                .getOrDefault(emptyList())
        }
    } else {
        appWidgetManager.installedProviders
    }

    return providers.map { info ->
        val pkg = info.provider.packageName
        val appName = runCatching {
            val appInfo = pm.getApplicationInfo(pkg, 0)
            pm.getApplicationLabel(appInfo).toString()
        }.getOrDefault(pkg)
        val widgetLabel = runCatching { info.loadLabel(pm) }.getOrDefault(appName).ifBlank { appName }
        val icon = runCatching {
            info.loadIcon(context, context.resources.displayMetrics.densityDpi)
                ?: pm.getApplicationIcon(pkg)
        }.getOrNull()
        val dimensions = formatWidgetDimensionsDp(info.minWidth, info.minHeight)
        WidgetOption(info, appName, widgetLabel, dimensions, icon)
    }.sortedWith(
        compareBy<WidgetOption> { it.appName.lowercase() }
            .thenBy { it.widgetLabel.lowercase() }
    )
}

class WidgetPickerAdapter(
    private val items: List<WidgetOption>,
    private val onSelect: (WidgetOption) -> Unit,
) : RecyclerView.Adapter<WidgetPickerAdapter.ViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder =
        ViewHolder(ItemWidgetPickerBinding.inflate(LayoutInflater.from(parent.context), parent, false))

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val item = items[position]
        holder.binding.apply {
            widgetLabel.text = item.widgetLabel
            widgetMeta.text = "${item.appName} • ${item.dimensionsText}"
            widgetAppIcon.setImageDrawable(item.icon)
            root.setOnClickListener { onSelect(item) }
        }
    }

    override fun getItemCount(): Int = items.size

    class ViewHolder(val binding: ItemWidgetPickerBinding) : RecyclerView.ViewHolder(binding.root)
}

/**
 * Returns the active [AppWidgetProviderInfo] for [prefs.widgetId], or null after cleaning up
 * stale/uninstalled widget IDs from [appWidgetHost] and [prefs].
 */
fun resolveActiveWidgetInfo(
    context: Context,
    prefs: Prefs,
    appWidgetHost: AppWidgetHost,
): AppWidgetProviderInfo? {
    val widgetId = prefs.widgetId
    if (!hasValidWidgetId(widgetId)) return null
    val info = AppWidgetManager.getInstance(context).getAppWidgetInfo(widgetId)
    if (info == null) {
        clearStoredWidget(prefs, appWidgetHost)
    }
    return info
}

/** Deletes the currently stored widget ID from [appWidgetHost] and resets [Prefs.widgetId] to `-1`. */
fun clearStoredWidget(prefs: Prefs, appWidgetHost: AppWidgetHost) {
    val currentId = prefs.widgetId
    if (hasValidWidgetId(currentId)) {
        runCatching { appWidgetHost.deleteAppWidgetId(currentId) }
    }
    prefs.widgetId = -1
    prefs.widgetX = -1
    prefs.widgetY = -1
    prefs.widgetWidthDp = 0
}

/**
 * Shows the shared resize/move/remove dialog for the currently placed home widget.
 */
fun showWidgetOptionsDialog(
    context: Context,
    layoutInflater: LayoutInflater,
    prefs: Prefs,
    appWidgetHost: AppWidgetHost,
    maxWidthDp: Int = 360,
    onHeightChanged: (Int) -> Unit,
    onWidthChanged: (Int) -> Unit = {},
    onMoveRequested: (() -> Unit)? = null,
    onRemoved: () -> Unit,
): OlDialog {
    var optionsBinding: DialogWidgetOptionsBinding? = null
    val dialog = context.createDialog(
        title = R.string.widget_options,
        action = R.string.okay,
        neutral = R.string.remove_widget,
        onNeutral = {
            clearStoredWidget(prefs, appWidgetHost)
            onRemoved()
        },
    ) { container ->
        DialogWidgetOptionsBinding.inflate(layoutInflater, container, false)
            .also { optionsBinding = it }.root
    }

    optionsBinding?.apply {
        fun updateHeightLabel(heightDp: Int) {
            widgetHeightCurrent.text = context.getString(R.string.widget_height_dp, heightDp)
        }
        fun updateWidthLabel(widthDp: Int) {
            widgetWidthCurrent.text = if (widthDp <= 0) context.getString(R.string.widget_auto)
            else context.getString(R.string.widget_height_dp, widthDp)
        }
        updateHeightLabel(clampWidgetHeightDp(prefs.widgetHeightDp))
        updateWidthLabel(prefs.widgetWidthDp)

        widgetHeightMinus.setOnClickListener {
            val next = stepWidgetHeightDp(prefs.widgetHeightDp, -Constants.WIDGET_HEIGHT_STEP_DP)
            prefs.widgetHeightDp = next
            updateHeightLabel(next)
            onHeightChanged(next)
        }
        widgetHeightPlus.setOnClickListener {
            val next = stepWidgetHeightDp(prefs.widgetHeightDp, Constants.WIDGET_HEIGHT_STEP_DP)
            prefs.widgetHeightDp = next
            updateHeightLabel(next)
            onHeightChanged(next)
        }
        widgetWidthMinus.setOnClickListener {
            val next = stepWidgetWidthDp(prefs.widgetWidthDp, -Constants.WIDGET_WIDTH_STEP_DP, maxWidthDp)
            prefs.widgetWidthDp = next
            updateWidthLabel(next)
            onWidthChanged(next)
        }
        widgetWidthPlus.setOnClickListener {
            val next = stepWidgetWidthDp(prefs.widgetWidthDp, Constants.WIDGET_WIDTH_STEP_DP, maxWidthDp)
            prefs.widgetWidthDp = next
            updateWidthLabel(next)
            onWidthChanged(next)
        }
        if (onMoveRequested != null) {
            widgetMoveBtn.visibility = android.view.View.VISIBLE
            widgetMoveBtn.setOnClickListener {
                dialog.dismiss()
                onMoveRequested()
            }
        }
    }
    dialog.showRespectingStatusBar()
    return dialog
}
