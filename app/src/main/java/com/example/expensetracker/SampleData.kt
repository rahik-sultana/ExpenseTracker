package com.example.expensetracker

import java.util.Calendar

/**
 * Temporary demo data so every screen has something to show.
 * It will be replaced by real saved data (database) in a later phase.
 */
object SampleData {

    fun transactions(): List<Transaction> {
        fun at(daysAgo: Int, hour: Int, minute: Int): Long {
            val cal = Calendar.getInstance()
            cal.add(Calendar.DAY_OF_YEAR, -daysAgo)
            cal.set(Calendar.HOUR_OF_DAY, hour)
            cal.set(Calendar.MINUTE, minute)
            cal.set(Calendar.SECOND, 0)
            cal.set(Calendar.MILLISECOND, 0)
            return cal.timeInMillis
        }
        return listOf(
            Transaction(1, "Lunch – Kacchi, Dhanmondi", Category.FOOD, 450, false, at(0, 13, 20)),
            Transaction(2, "Uber ride", Category.TRANSPORT, 220, false, at(0, 9, 5)),
            Transaction(3, "Freelance Payment", Category.INCOME, 12000, true, at(1, 18, 40)),
            Transaction(4, "Mobile Bill – Grameenphone", Category.BILLS, 399, false, at(1, 14, 15)),
            Transaction(5, "Shopping – Bashundhara", Category.SHOPPING, 1850, false, at(1, 11, 30)),
            Transaction(6, "CNG fare", Category.TRANSPORT, 180, false, at(1, 8, 10)),
            Transaction(7, "Pharmacy", Category.HEALTH, 640, false, at(3, 20, 5)),
            Transaction(8, "Online course", Category.EDUCATION, 2500, false, at(4, 16, 45))
        )
    }
}
