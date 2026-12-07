package com.example.expensetracker

import android.app.DatePickerDialog
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import com.google.android.material.button.MaterialButton
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class AddExpenseActivity : AppCompatActivity() {

    private var selectedType: String = "EXPENSE"
    private var selectedCategory: Category = Category.FOOD
    private val calendar: Calendar = Calendar.getInstance()
    private var editTxId: Long = -1L
    private var pendingCustomIconKey: String? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_expense)
        findViewById<View>(R.id.addExpenseRoot).applySystemBarInsets()

        findViewById<ImageView>(R.id.btnClose).setOnClickListener { finish() }

        // Segmented Type Toggle
        val toggleExpense = findViewById<TextView>(R.id.toggleExpense)
        val toggleIncome = findViewById<TextView>(R.id.toggleIncome)
        val toggleTransfer = findViewById<TextView>(R.id.toggleTransfer)
        val typeTabs = listOf(toggleExpense to "EXPENSE", toggleIncome to "INCOME", toggleTransfer to "TRANSFER")

        fun updateTypeSelection(type: String) {
            selectedType = type
            val primaryColor = ContextCompat.getColor(this, R.color.text_primary)
            val secondaryColor = ContextCompat.getColor(this, R.color.text_secondary)
            typeTabs.forEach { (tab, tabType) ->
                val isSelected = tabType == type
                tab.setBackgroundResource(
                    if (isSelected) R.drawable.bg_segment_expense_selected
                    else R.drawable.bg_segment_unselected
                )
                tab.elevation = if (isSelected) 4f else 0f
                tab.setTextColor(if (isSelected) primaryColor else secondaryColor)
            }
        }
        typeTabs.forEach { (tab, tabType) -> tab.setOnClickListener { updateTypeSelection(tabType) } }
        intent.getStringExtra(EXTRA_INITIAL_TYPE)?.let { initial ->
            if (initial == "INCOME" || initial == "EXPENSE" || initial == "TRANSFER") {
                updateTypeSelection(initial)
            }
        }

        // Category 4x2 Grid
        val categories = listOf(
            Triple(findViewById<LinearLayout>(R.id.catFood), findViewById<ImageView>(R.id.iconFood), findViewById<TextView>(R.id.tvCatFood) to Category.FOOD),
            Triple(findViewById<LinearLayout>(R.id.catTransport), findViewById<ImageView>(R.id.iconTransport), findViewById<TextView>(R.id.tvCatTransport) to Category.TRANSPORT),
            Triple(findViewById<LinearLayout>(R.id.catShopping), findViewById<ImageView>(R.id.iconShopping), findViewById<TextView>(R.id.tvCatShopping) to Category.SHOPPING),
            Triple(findViewById<LinearLayout>(R.id.catBills), findViewById<ImageView>(R.id.iconBills), findViewById<TextView>(R.id.tvCatBills) to Category.BILLS),
            Triple(findViewById<LinearLayout>(R.id.catLeisure), findViewById<ImageView>(R.id.iconLeisure), findViewById<TextView>(R.id.tvCatLeisure) to Category.LEISURE),
            Triple(findViewById<LinearLayout>(R.id.catEducation), findViewById<ImageView>(R.id.iconEducation), findViewById<TextView>(R.id.tvCatEducation) to Category.EDUCATION),
            Triple(findViewById<LinearLayout>(R.id.catHealth), findViewById<ImageView>(R.id.iconHealth), findViewById<TextView>(R.id.tvCatHealth) to Category.HEALTH),
            Triple(findViewById<LinearLayout>(R.id.catOther), findViewById<ImageView>(R.id.iconOther), findViewById<TextView>(R.id.tvCatOther) to Category.OTHER)
        )

        val etNote = findViewById<EditText>(R.id.etNote)
        val iconOther = findViewById<ImageView>(R.id.iconOther)
        val btnPickCustomIcon = findViewById<ImageView>(R.id.btnPickCustomIcon)

        fun applyCustomIconPreview(key: String?) {
            val choice = SmartIconResolver.findChoice(key)
            if (choice != null) {
                btnPickCustomIcon.setImageResource(choice.iconRes)
                if (choice.preserveOriginalColors) {
                    btnPickCustomIcon.clearColorFilter()
                } else {
                    btnPickCustomIcon.setColorFilter(ContextCompat.getColor(this, choice.colorRes))
                }
            } else {
                btnPickCustomIcon.setImageResource(R.drawable.ic_cat_other)
                btnPickCustomIcon.setColorFilter(ContextCompat.getColor(this, R.color.accent_text))
            }
        }

        fun updateOtherLiveIcon(noteText: String) {
            val customChoice = SmartIconResolver.findChoice(pendingCustomIconKey)
            if (customChoice != null) {
                iconOther.setImageResource(customChoice.iconRes)
                if (customChoice.preserveOriginalColors) iconOther.clearColorFilter()
                else iconOther.setColorFilter(ContextCompat.getColor(this, customChoice.colorRes))
                return
            }
            val match = SmartIconResolver.matchLocal(noteText, Category.OTHER)
            if (match != null) {
                iconOther.setImageResource(match.iconRes)
                if (match.preserveOriginalColors) {
                    iconOther.clearColorFilter()
                } else {
                    iconOther.setColorFilter(ContextCompat.getColor(this, match.colorRes))
                }
            } else {
                iconOther.setImageResource(Category.OTHER.icon)
                iconOther.setColorFilter(ContextCompat.getColor(this, R.color.text_secondary))
            }
        }

        fun selectCategory(category: Category) {
            selectedCategory = category
            val activeColor = ContextCompat.getColor(this, R.color.text_primary)
            val inactiveColor = ContextCompat.getColor(this, R.color.text_secondary)
            categories.forEach { (tile, icon, textPair) ->
                val (label, cat) = textPair
                val isSelected = cat == category
                tile.setBackgroundResource(if (isSelected) R.drawable.bg_tag_selected else R.drawable.bg_tag_unselected)
                if (cat == Category.OTHER) {
                    updateOtherLiveIcon(etNote.text.toString())
                } else {
                    val catColor = ContextCompat.getColor(this, SmartIconResolver.categoryColorRes(cat))
                    icon.setColorFilter(catColor)
                }
                icon.alpha = if (isSelected) 1f else 0.78f
                label.setTextColor(if (isSelected) activeColor else inactiveColor)
            }
            if (category == Category.OTHER) {
                etNote.hint = "What is this for? (e.g. Gift, WiFi, Gym)"
                etNote.requestFocus()
            } else {
                etNote.hint = "Add a note (optional)"
            }
        }
        categories.forEach { (tile, _, textPair) -> tile.setOnClickListener { selectCategory(textPair.second) } }
        selectCategory(selectedCategory)

        etNote.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) = Unit
            override fun afterTextChanged(s: Editable?) {
                if (selectedCategory == Category.OTHER) {
                    updateOtherLiveIcon(s?.toString().orEmpty())
                }
            }
        })

        btnPickCustomIcon.setOnClickListener {
            AppDialogs.showIconPickerSheet(this) { key ->
                pendingCustomIconKey = key
                applyCustomIconPreview(key)
                updateOtherLiveIcon(etNote.text.toString())
            }
        }

        // Date Picker
        val tvSelectedDate = findViewById<TextView>(R.id.tvSelectedDate)
        val dateFormat = SimpleDateFormat("d MMM yyyy", Locale.getDefault())
        tvSelectedDate.text = dateFormat.format(calendar.time)

        findViewById<LinearLayout>(R.id.layoutDateSelect).setOnClickListener {
            DatePickerDialog(
                this,
                { _, year, month, dayOfMonth ->
                    calendar.set(Calendar.YEAR, year)
                    calendar.set(Calendar.MONTH, month)
                    calendar.set(Calendar.DAY_OF_MONTH, dayOfMonth)
                    tvSelectedDate.text = dateFormat.format(calendar.time)
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
            ).show()
        }

        // Save / Update Button -> Persist to SQLite database
        val etBigAmount = findViewById<EditText>(R.id.etBigAmount)
        val btnSave = findViewById<MaterialButton>(R.id.btnSaveTransaction)
        val tvTitle = findViewById<TextView>(R.id.tvAddTxTitle)

        editTxId = intent.getLongExtra(EXTRA_EDIT_TX_ID, -1L)
        if (editTxId > 0L) {
            val existing = TransactionRepository.getById(this, editTxId)
            if (existing != null) {
                tvTitle.text = "Edit Transaction"
                btnSave.text = "Update Transaction"
                etBigAmount.setText(existing.amount.toString())
                etNote.setText(existing.title)
                updateTypeSelection(if (existing.isIncome) "INCOME" else "EXPENSE")
                if (existing.category != Category.INCOME) {
                    selectCategory(existing.category)
                }
                calendar.timeInMillis = existing.timeMillis
                tvSelectedDate.text = dateFormat.format(calendar.time)
                pendingCustomIconKey = SmartIconResolver.getCustomIconKey(this, editTxId)
                applyCustomIconPreview(pendingCustomIconKey)
            } else {
                editTxId = -1L
            }
        }

        btnSave.setOnClickListener {
            val amount = etBigAmount.text.toString().trim().toLongOrNull()
            if (amount == null || amount <= 0) {
                etBigAmount.error = "Please enter a valid amount"
                etBigAmount.requestFocus()
                return@setOnClickListener
            }

            val isIncome = selectedType == "INCOME"
            val categoryToSave = if (isIncome && selectedCategory == Category.FOOD) Category.INCOME else selectedCategory
            val note = etNote.text.toString().trim()
            val title = when {
                note.isNotEmpty() -> note
                selectedType == "TRANSFER" -> "Transfer (${categoryToSave.label})"
                else -> categoryToSave.label
            }

            if (editTxId > 0L) {
                TransactionRepository.update(
                    context = this,
                    id = editTxId,
                    title = title,
                    category = categoryToSave,
                    amount = amount,
                    isIncome = isIncome,
                    timeMillis = calendar.timeInMillis
                )
                SmartIconResolver.setCustomIconKey(this, editTxId, pendingCustomIconKey)
                NotificationHelper.checkAndNotifyBudget(this)
                Toast.makeText(this, "Updated ${Format.taka(amount)}", Toast.LENGTH_SHORT).show()
            } else {
                val newId = TransactionRepository.add(
                    context = this,
                    title = title,
                    category = categoryToSave,
                    amount = amount,
                    isIncome = isIncome,
                    timeMillis = calendar.timeInMillis
                )
                if (newId > 0L && pendingCustomIconKey != null) {
                    SmartIconResolver.setCustomIconKey(this, newId, pendingCustomIconKey)
                }
                NotificationHelper.checkAndNotifyBudget(this)
                Toast.makeText(this, "Saved ${Format.taka(amount)}", Toast.LENGTH_SHORT).show()
            }
            finish()
        }
    }

    companion object {
        const val EXTRA_INITIAL_TYPE = "extra_initial_type"
        const val EXTRA_EDIT_TX_ID = "extra_edit_tx_id"
    }
}
