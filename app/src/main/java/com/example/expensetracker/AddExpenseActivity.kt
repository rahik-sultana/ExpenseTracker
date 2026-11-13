package com.example.expensetracker

import android.app.DatePickerDialog
import android.os.Bundle
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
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
        UserManager.applyTheme(this)
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_expense)

        // 1. Close Button
        val btnClose = findViewById<ImageView>(R.id.btnClose)
        btnClose.setOnClickListener {
            finish()
        }

        // 2. Type Selector (Expense, Income, Transfer)
        val toggleExpense = findViewById<TextView>(R.id.toggleExpense)
        val toggleIncome = findViewById<TextView>(R.id.toggleIncome)
        val toggleTransfer = findViewById<TextView>(R.id.toggleTransfer)

        fun updateTypeSelection(type: String) {
            selectedType = type
            // Reset all
            toggleExpense.setBackgroundResource(R.drawable.bg_segment_unselected)
            toggleExpense.setTextColor(ContextCompat.getColor(this, R.color.text_secondary))

            toggleIncome.setBackgroundResource(R.drawable.bg_segment_unselected)
            toggleIncome.setTextColor(ContextCompat.getColor(this, R.color.text_secondary))

            toggleTransfer.setBackgroundResource(R.drawable.bg_segment_unselected)
            toggleTransfer.setTextColor(ContextCompat.getColor(this, R.color.text_secondary))

            when (type) {
                "EXPENSE" -> {
                    toggleExpense.setBackgroundResource(R.drawable.bg_segment_expense_selected)
                    toggleExpense.setTextColor(ContextCompat.getColor(this, R.color.brand_expense))
                }
                "INCOME" -> {
                    toggleIncome.setBackgroundResource(R.drawable.bg_segment_income_selected)
                    toggleIncome.setTextColor(ContextCompat.getColor(this, R.color.brand_income))
                }
                "TRANSFER" -> {
                    toggleTransfer.setBackgroundResource(R.drawable.bg_segment_income_selected)
                    toggleTransfer.setTextColor(ContextCompat.getColor(this, R.color.brand_primary))
                }
            }
        }

        toggleExpense.setOnClickListener { updateTypeSelection("EXPENSE") }
        toggleIncome.setOnClickListener { updateTypeSelection("INCOME") }
        toggleTransfer.setOnClickListener { updateTypeSelection("TRANSFER") }

        // 3. Category Grid Selection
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
            categories.forEach { (layout, icon, textPair) ->
                val (textView, name) = textPair
                if (name == catName) {
                    icon.setBackgroundResource(R.drawable.bg_tag_selected)
                    icon.setColorFilter(ContextCompat.getColor(this, R.color.brand_primary))
                    textView.setTextColor(ContextCompat.getColor(this, R.color.brand_primary))
                } else {
                    icon.setBackgroundResource(R.drawable.bg_tag_unselected)
                    icon.setColorFilter(ContextCompat.getColor(this, R.color.text_secondary))
                    textView.setTextColor(ContextCompat.getColor(this, R.color.text_secondary))
                }
            }
        }

        categories.forEach { (layout, _, textPair) ->
            layout.setOnClickListener {
                selectCategory(textPair.second)
            }
        }

        // 4. Date Picker
        val layoutDateSelect = findViewById<LinearLayout>(R.id.layoutDateSelect)
        val tvSelectedDate = findViewById<TextView>(R.id.tvSelectedDate)
        val dateFormat = SimpleDateFormat("EEEE, dd MMM yyyy", Locale.getDefault())
        tvSelectedDate.text = dateFormat.format(calendar.time)

        layoutDateSelect.setOnClickListener {
            val datePickerDialog = DatePickerDialog(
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
            )
            datePickerDialog.show()
        }

        // 5. Amount & Note Inputs + Save
        val etBigAmount = findViewById<EditText>(R.id.etBigAmount)
        val etNote = findViewById<EditText>(R.id.etNote)
        val btnSaveTransaction = findViewById<MaterialButton>(R.id.btnSaveTransaction)

        btnSaveTransaction.setOnClickListener {
            val amountStr = etBigAmount.text.toString().trim()
            if (amountStr.isEmpty() || amountStr.toDoubleOrNull() == null || amountStr.toDouble() <= 0) {
                etBigAmount.error = "Please enter a valid amount"
                etBigAmount.requestFocus()
                return@setOnClickListener
            }

            val note = etNote.text.toString().trim()
            val message = "Saved $selectedType: ৳$amountStr ($selectedCategory)"
            Toast.makeText(this, message, Toast.LENGTH_SHORT).show()
            finish()
        }
    }
}
