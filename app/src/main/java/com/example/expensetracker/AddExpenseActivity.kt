package com.example.expensetracker

import android.app.DatePickerDialog
import android.os.Bundle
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

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge()
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_expense)
        findViewById<View>(R.id.addExpenseRoot).applySystemBarInsets()

        findViewById<ImageView>(R.id.btnClose).setOnClickListener { finish() }

        // Category 4x2 Grid (reused dynamically for Expense/Transfer vs Income)
        val categoryTiles = listOf(
            Triple(findViewById<LinearLayout>(R.id.catFood), findViewById<ImageView>(R.id.iconFood), findViewById<TextView>(R.id.tvCatFood)),
            Triple(findViewById<LinearLayout>(R.id.catTransport), findViewById<ImageView>(R.id.iconTransport), findViewById<TextView>(R.id.tvCatTransport)),
            Triple(findViewById<LinearLayout>(R.id.catShopping), findViewById<ImageView>(R.id.iconShopping), findViewById<TextView>(R.id.tvCatShopping)),
            Triple(findViewById<LinearLayout>(R.id.catBills), findViewById<ImageView>(R.id.iconBills), findViewById<TextView>(R.id.tvCatBills)),
            Triple(findViewById<LinearLayout>(R.id.catLeisure), findViewById<ImageView>(R.id.iconLeisure), findViewById<TextView>(R.id.tvCatLeisure)),
            Triple(findViewById<LinearLayout>(R.id.catEducation), findViewById<ImageView>(R.id.iconEducation), findViewById<TextView>(R.id.tvCatEducation)),
            Triple(findViewById<LinearLayout>(R.id.catHealth), findViewById<ImageView>(R.id.iconHealth), findViewById<TextView>(R.id.tvCatHealth)),
            Triple(findViewById<LinearLayout>(R.id.catOther), findViewById<ImageView>(R.id.iconOther), findViewById<TextView>(R.id.tvCatOther))
        )

        val expenseCategories = listOf(
            Category.FOOD, Category.TRANSPORT, Category.SHOPPING, Category.BILLS,
            Category.LEISURE, Category.EDUCATION, Category.HEALTH, Category.OTHER
        )
        val incomeCategories = listOf(
            Category.SALARY, Category.TUITION, Category.LOAN_RETURN, Category.FREELANCE,
            Category.BUSINESS, Category.BONUS, Category.ALLOWANCE, Category.OTHER
        )
        var displayedCategories = expenseCategories

        fun selectCategory(category: Category) {
            selectedCategory = category
            val activeColor = ContextCompat.getColor(this, R.color.text_primary)
            val inactiveColor = ContextCompat.getColor(this, R.color.text_secondary)
            categoryTiles.forEachIndexed { index, (tile, icon, label) ->
                val isSelected = displayedCategories[index] == category
                tile.setBackgroundResource(if (isSelected) R.drawable.bg_tag_selected else R.drawable.bg_tag_unselected)
                icon.setColorFilter(if (isSelected) activeColor else inactiveColor)
                label.setTextColor(if (isSelected) activeColor else inactiveColor)
            }
        }

        fun bindCategoryGrid(type: String) {
            displayedCategories = if (type == "INCOME") incomeCategories else expenseCategories
            categoryTiles.forEachIndexed { index, (tile, icon, label) ->
                val category = displayedCategories[index]
                icon.setImageResource(category.icon)
                label.text = category.label
                tile.setOnClickListener { selectCategory(category) }
            }
            val nextSelected = if (selectedCategory in displayedCategories) selectedCategory else displayedCategories.first()
            selectCategory(nextSelected)
        }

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
            bindCategoryGrid(type)
        }
        typeTabs.forEach { (tab, tabType) -> tab.setOnClickListener { updateTypeSelection(tabType) } }
        bindCategoryGrid(selectedType)
        intent.getStringExtra(EXTRA_INITIAL_TYPE)?.let { initial ->
            if (initial == "INCOME" || initial == "EXPENSE" || initial == "TRANSFER") {
                updateTypeSelection(initial)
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

        // Save Button -> Persist to SQLite database
        val etBigAmount = findViewById<EditText>(R.id.etBigAmount)
        val etNote = findViewById<EditText>(R.id.etNote)
        findViewById<MaterialButton>(R.id.btnSaveTransaction).setOnClickListener {
            val amount = etBigAmount.text.toString().trim().toLongOrNull()
            if (amount == null || amount <= 0) {
                etBigAmount.error = "Please enter a valid amount"
                etBigAmount.requestFocus()
                return@setOnClickListener
            }

            val isIncome = selectedType == "INCOME"
            val categoryToSave = selectedCategory
            val note = etNote.text.toString().trim()
            val title = when {
                note.isNotEmpty() -> note
                selectedType == "TRANSFER" -> "Transfer (${categoryToSave.label})"
                else -> categoryToSave.label
            }

            TransactionRepository.add(
                context = this,
                title = title,
                category = categoryToSave,
                amount = amount,
                isIncome = isIncome,
                timeMillis = calendar.timeInMillis
            )

            NotificationHelper.checkAndNotifyBudget(this)
            Toast.makeText(this, "Saved ${Format.taka(amount)}", Toast.LENGTH_SHORT).show()
            finish()
        }
    }

    companion object {
        const val EXTRA_INITIAL_TYPE = "extra_initial_type"
    }
}
