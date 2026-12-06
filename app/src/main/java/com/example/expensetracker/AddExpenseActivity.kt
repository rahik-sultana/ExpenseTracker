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
    private var selectedCategory: String = "Food"
    private val calendar: Calendar = Calendar.getInstance()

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

        // Category 4x2 Grid
        val categories = listOf(
            Triple(findViewById<LinearLayout>(R.id.catFood), findViewById<ImageView>(R.id.iconFood), findViewById<TextView>(R.id.tvCatFood) to "Food"),
            Triple(findViewById<LinearLayout>(R.id.catTransport), findViewById<ImageView>(R.id.iconTransport), findViewById<TextView>(R.id.tvCatTransport) to "Transport"),
            Triple(findViewById<LinearLayout>(R.id.catShopping), findViewById<ImageView>(R.id.iconShopping), findViewById<TextView>(R.id.tvCatShopping) to "Shopping"),
            Triple(findViewById<LinearLayout>(R.id.catBills), findViewById<ImageView>(R.id.iconBills), findViewById<TextView>(R.id.tvCatBills) to "Bills"),
            Triple(findViewById<LinearLayout>(R.id.catLeisure), findViewById<ImageView>(R.id.iconLeisure), findViewById<TextView>(R.id.tvCatLeisure) to "Leisure"),
            Triple(findViewById<LinearLayout>(R.id.catEducation), findViewById<ImageView>(R.id.iconEducation), findViewById<TextView>(R.id.tvCatEducation) to "Education"),
            Triple(findViewById<LinearLayout>(R.id.catHealth), findViewById<ImageView>(R.id.iconHealth), findViewById<TextView>(R.id.tvCatHealth) to "Health"),
            Triple(findViewById<LinearLayout>(R.id.catOther), findViewById<ImageView>(R.id.iconOther), findViewById<TextView>(R.id.tvCatOther) to "Other")
        )

        fun selectCategory(catName: String) {
            selectedCategory = catName
            val activeColor = ContextCompat.getColor(this, R.color.text_primary)
            val inactiveColor = ContextCompat.getColor(this, R.color.text_secondary)
            categories.forEach { (tile, icon, textPair) ->
                val (label, name) = textPair
                val isSelected = name == catName
                tile.setBackgroundResource(if (isSelected) R.drawable.bg_tag_selected else R.drawable.bg_tag_unselected)
                icon.setColorFilter(if (isSelected) activeColor else inactiveColor)
                label.setTextColor(if (isSelected) activeColor else inactiveColor)
            }
        }
        categories.forEach { (tile, _, textPair) -> tile.setOnClickListener { selectCategory(textPair.second) } }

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

        // Save Button
        val etBigAmount = findViewById<EditText>(R.id.etBigAmount)
        findViewById<MaterialButton>(R.id.btnSaveTransaction).setOnClickListener {
            val amountStr = etBigAmount.text.toString().trim()
            val amount = amountStr.toLongOrNull()
            if (amount == null || amount <= 0) {
                etBigAmount.error = "Please enter a valid amount"
                etBigAmount.requestFocus()
                return@setOnClickListener
            }

            Toast.makeText(
                this,
                "Saved $selectedType: ${Format.taka(amount)} ($selectedCategory)",
                Toast.LENGTH_SHORT
            ).show()
            finish()
        }
    }
}
