package com.example.expensetracker

import android.content.Context
import android.content.res.ColorStateList
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Color
import android.os.Handler
import android.os.Looper
import android.widget.ImageView
import androidx.annotation.ColorRes
import androidx.annotation.DrawableRes
import androidx.core.content.ContextCompat
import androidx.core.widget.ImageViewCompat
import java.io.File
import java.io.FileOutputStream
import java.net.HttpURLConnection
import java.net.URL
import java.util.Locale
import java.util.concurrent.Executors

/**
 * Resolves transaction icons silently in the background:
 * 1) Instant offline keyword match (Rickshaw, Coffee, WiFi, Gift, Rent, Recharge, Gym, Antigravity...)
 * 2) Local disk cache of previously fetched brand/app icons
 * 3) Silent background fetch + disk cache when online for unknown brand/app names (e.g. Spotify, Netflix)
 */
object SmartIconResolver {

    data class IconChoice(
        val key: String,
        val label: String,
        @DrawableRes val iconRes: Int,
        @ColorRes val colorRes: Int,
        val preserveOriginalColors: Boolean = false
    )

    data class LocalMatch(
        @DrawableRes val iconRes: Int,
        @ColorRes val colorRes: Int,
        val preserveOriginalColors: Boolean = false
    )

    val ICON_CHOICES: List<IconChoice> = listOf(
        IconChoice("rickshaw", "Rickshaw", R.drawable.ic_kw_rickshaw, R.color.sky),
        IconChoice("coffee", "Coffee", R.drawable.ic_kw_coffee, R.color.amber),
        IconChoice("wifi", "WiFi", R.drawable.ic_kw_wifi, R.color.cat_violet),
        IconChoice("gift", "Gift", R.drawable.ic_kw_gift, R.color.expense),
        IconChoice("home", "Rent", R.drawable.ic_kw_home, R.color.cat_violet),
        IconChoice("phone", "Mobile", R.drawable.ic_kw_phone, R.color.cat_teal),
        IconChoice("gym", "Gym", R.drawable.ic_kw_gym, R.color.income),
        IconChoice("antigravity", "Antigravity", R.drawable.ic_app_logo, R.color.accent_text, true),
        IconChoice("food", "Food", R.drawable.ic_cat_food, R.color.accent_text),
        IconChoice("transport", "Transport", R.drawable.ic_cat_transport, R.color.sky),
        IconChoice("shopping", "Shopping", R.drawable.ic_cat_shopping, R.color.amber),
        IconChoice("bills", "Bills", R.drawable.ic_cat_bills, R.color.cat_violet),
        IconChoice("leisure", "Leisure", R.drawable.ic_cat_leisure, R.color.expense),
        IconChoice("education", "Education", R.drawable.ic_cat_education, R.color.cat_teal),
        IconChoice("health", "Health", R.drawable.ic_cat_health, R.color.income),
        IconChoice("other", "Other", R.drawable.ic_cat_other, R.color.text_secondary)
    )

    private const val PREF_ICON_OVERRIDES = "smart_icon_overrides"

    fun setCustomIconKey(context: Context, txId: Long, iconKey: String?) {
        val prefs = context.getSharedPreferences(PREF_ICON_OVERRIDES, Context.MODE_PRIVATE)
        if (iconKey.isNullOrEmpty()) {
            prefs.edit().remove("tx_$txId").apply()
        } else {
            prefs.edit().putString("tx_$txId", iconKey).apply()
        }
    }

    fun getCustomIconKey(context: Context, txId: Long): String? {
        return context.getSharedPreferences(PREF_ICON_OVERRIDES, Context.MODE_PRIVATE)
            .getString("tx_$txId", null)
    }

    fun findChoice(key: String?): IconChoice? = ICON_CHOICES.firstOrNull { it.key == key }

    private val executor = Executors.newSingleThreadExecutor()
    private val mainHandler = Handler(Looper.getMainLooper())
    private val failedKeys = mutableSetOf<String>()

    fun matchLocal(title: String, fallbackCategory: Category): LocalMatch? {
        val text = title.trim().lowercase(Locale.ROOT)
        if (text.isEmpty()) return null

        return when {
            text.contains("antigravity") ->
                LocalMatch(R.drawable.ic_app_logo, R.color.accent_text, preserveOriginalColors = true)

            hasAny(text, "rickshaw", "riksha", "rikshaw", "cng", "auto", "van") ->
                LocalMatch(R.drawable.ic_kw_rickshaw, R.color.sky)

            hasAny(text, "coffee", "tea", "cha", "latte", "cafe", "espresso") ->
                LocalMatch(R.drawable.ic_kw_coffee, R.color.amber)

            hasAny(text, "wifi", "internet", "broadband", "router", "net bill") ->
                LocalMatch(R.drawable.ic_kw_wifi, R.color.cat_violet)

            hasAny(text, "gift", "birthday", "salami", "present", "treat") ->
                LocalMatch(R.drawable.ic_kw_gift, R.color.expense)

            hasAny(text, "rent", "vara", "house", "room", "flat", "mess") ->
                LocalMatch(R.drawable.ic_kw_home, R.color.cat_violet)

            hasAny(text, "recharge", "flexiload", "mobile", "sim", "mb", "airtime") ->
                LocalMatch(R.drawable.ic_kw_phone, R.color.cat_teal)

            hasAny(text, "gym", "fitness", "workout", "yoga") ->
                LocalMatch(R.drawable.ic_kw_gym, R.color.income)

            hasAny(text, "lunch", "dinner", "breakfast", "nashta", "kacchi", "biryani", "burger", "pizza", "food", "snack") ->
                LocalMatch(R.drawable.ic_cat_food, R.color.accent_text)

            hasAny(text, "uber", "pathao", "bus", "train", "fuel", "petrol", "octane", "bike", "car", "bhara", "fare") ->
                LocalMatch(R.drawable.ic_cat_transport, R.color.sky)

            hasAny(text, "medicine", "oshudh", "doctor", "pharmacy", "hospital", "clinic") ->
                LocalMatch(R.drawable.ic_cat_health, R.color.income)

            hasAny(text, "book", "course", "tuition", "exam", "pen", "college", "university") ->
                LocalMatch(R.drawable.ic_cat_education, R.color.cat_teal)

            hasAny(text, "movie", "cinema", "game", "concert", "hangout") ->
                LocalMatch(R.drawable.ic_cat_leisure, R.color.expense)

            hasAny(text, "shirt", "shoe", "dress", "pant", "bag", "shopping", "market") ->
                LocalMatch(R.drawable.ic_cat_shopping, R.color.amber)

            hasAny(text, "salary", "bonus", "freelance", "pocket", "income") ->
                LocalMatch(R.drawable.ic_quick_budget, R.color.income)

            else -> null
        }
    }

    fun categoryColorRes(category: Category): Int = when (category) {
        Category.FOOD -> R.color.accent_text
        Category.TRANSPORT -> R.color.sky
        Category.SHOPPING -> R.color.amber
        Category.BILLS -> R.color.cat_violet
        Category.HEALTH, Category.INCOME -> R.color.income
        Category.EDUCATION -> R.color.cat_teal
        Category.LEISURE -> R.color.expense
        Category.OTHER -> R.color.text_secondary
    }

    fun bindTransactionIcon(iconView: ImageView, tx: Transaction) {
        val context = iconView.context
        val tagKey = "${tx.id}_${tx.title}"
        iconView.tag = tagKey

        val customChoice = findChoice(getCustomIconKey(context, tx.id))
        if (customChoice != null) {
            applyVectorBadge(
                iconView = iconView,
                context = context,
                iconRes = customChoice.iconRes,
                colorRes = customChoice.colorRes,
                preserveOriginalColors = customChoice.preserveOriginalColors
            )
            return
        }

        val local = matchLocal(tx.title, tx.category)
        if (local != null) {
            applyVectorBadge(
                iconView = iconView,
                context = context,
                iconRes = local.iconRes,
                colorRes = local.colorRes,
                preserveOriginalColors = local.preserveOriginalColors
            )
            return
        }

        // Default category fallback immediately (zero flicker)
        val fallbackColor = categoryColorRes(tx.category)
        applyVectorBadge(iconView, context, tx.category.icon, fallbackColor, preserveOriginalColors = false)

        // Extract a clean brand/object token for cached or online lookup
        val token = extractLookupToken(tx.title, tx.category) ?: return
        val cacheFile = File(File(context.cacheDir, "smart_icons"), "$token.png")

        if (cacheFile.exists()) {
            val bmp = BitmapFactory.decodeFile(cacheFile.absolutePath)
            if (bmp != null) {
                applyBitmapBadge(iconView, context, bmp, fallbackColor)
                return
            }
        }

        if (failedKeys.contains(token)) return

        executor.execute {
            val bmp = fetchBrandIcon(token)
            if (bmp != null) {
                cacheFile.parentFile?.mkdirs()
                try {
                    FileOutputStream(cacheFile).use { out ->
                        bmp.compress(Bitmap.CompressFormat.PNG, 100, out)
                    }
                } catch (_: Exception) {
                }
                mainHandler.post {
                    if (iconView.tag == tagKey) {
                        applyBitmapBadge(iconView, context, bmp, fallbackColor)
                    }
                }
            } else {
                failedKeys.add(token)
            }
        }
    }

    private fun applyVectorBadge(
        iconView: ImageView,
        context: Context,
        @DrawableRes iconRes: Int,
        @ColorRes colorRes: Int,
        preserveOriginalColors: Boolean
    ) {
        iconView.setImageResource(iconRes)
        val fgColor = ContextCompat.getColor(context, colorRes)
        val softBg = Color.argb(38, Color.red(fgColor), Color.green(fgColor), Color.blue(fgColor))
        iconView.backgroundTintList = ColorStateList.valueOf(softBg)
        if (preserveOriginalColors) {
            ImageViewCompat.setImageTintList(iconView, null)
        } else {
            ImageViewCompat.setImageTintList(iconView, ColorStateList.valueOf(fgColor))
        }
    }

    private fun applyBitmapBadge(
        iconView: ImageView,
        context: Context,
        bitmap: Bitmap,
        @ColorRes fallbackColorRes: Int
    ) {
        ImageViewCompat.setImageTintList(iconView, null)
        iconView.setImageBitmap(bitmap)
        val fgColor = ContextCompat.getColor(context, fallbackColorRes)
        val softBg = Color.argb(32, Color.red(fgColor), Color.green(fgColor), Color.blue(fgColor))
        iconView.backgroundTintList = ColorStateList.valueOf(softBg)
    }

    private fun extractLookupToken(title: String, category: Category): String? {
        val clean = title.trim().lowercase(Locale.ROOT)
        if (clean.isEmpty() || clean == category.label.lowercase(Locale.ROOT)) return null
        val word = clean.split(Regex("\\s+"))
            .map { it.replace(Regex("[^a-z0-9]"), "") }
            .firstOrNull { it.length >= 3 && it !in STOP_WORDS }
        return word
    }

    private fun fetchBrandIcon(token: String): Bitmap? {
        return try {
            val url = URL("https://www.google.com/s2/favicons?domain=$token.com&sz=128")
            val conn = (url.openConnection() as HttpURLConnection).apply {
                connectTimeout = 3500
                readTimeout = 3500
                instanceFollowRedirects = true
            }
            if (conn.responseCode != HttpURLConnection.HTTP_OK) return null
            val bytes = conn.inputStream.use { it.readBytes() }
            if (bytes.size < 450) return null
            val bmp = BitmapFactory.decodeByteArray(bytes, 0, bytes.size) ?: return null
            // Ignore generic 16x16 fallback globes
            if (bmp.width <= 16 || bmp.height <= 16) null else bmp
        } catch (_: Exception) {
            null
        }
    }

    private fun hasAny(text: String, vararg keywords: String): Boolean {
        return keywords.any { text.contains(it) }
    }

    private val STOP_WORDS = setOf("for", "the", "and", "with", "bill", "fee", "app", "pay", "paid")
}
