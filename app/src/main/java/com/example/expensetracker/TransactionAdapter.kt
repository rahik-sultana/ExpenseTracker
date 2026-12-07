package com.example.expensetracker

import android.content.res.ColorStateList
import android.graphics.Color
import android.view.LayoutInflater
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.core.widget.ImageViewCompat
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView

/** One line in a transaction list: either a day heading or a transaction. */
sealed class TransactionListItem {
    data class Header(val text: String) : TransactionListItem()
    data class Row(val transaction: Transaction) : TransactionListItem()
}

/**
 * Shows transactions in a RecyclerView (used by Dashboard "Recent" and the History screen).
 *
 * @param showDay true  -> subtitle is "Today, 1:20 PM" (Dashboard)
 *                false -> subtitle is only the time, because a day heading is shown above (History)
 */
class TransactionAdapter(
    private val showDay: Boolean,
    private val onLongClick: ((Transaction) -> Unit)? = null
) : ListAdapter<TransactionListItem, RecyclerView.ViewHolder>(DIFF) {

    override fun getItemViewType(position: Int) = when (getItem(position)) {
        is TransactionListItem.Header -> TYPE_HEADER
        is TransactionListItem.Row -> TYPE_ROW
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RecyclerView.ViewHolder {
        val inflater = LayoutInflater.from(parent.context)
        return if (viewType == TYPE_HEADER) {
            HeaderHolder(inflater.inflate(R.layout.item_transaction_header, parent, false) as TextView)
        } else {
            RowHolder(inflater.inflate(R.layout.item_transaction, parent, false))
        }
    }

    override fun onBindViewHolder(holder: RecyclerView.ViewHolder, position: Int) {
        when (val item = getItem(position)) {
            is TransactionListItem.Header -> (holder as HeaderHolder).text.text = item.text
            is TransactionListItem.Row -> (holder as RowHolder).bind(item.transaction, showDay, onLongClick)
        }
    }

    private class HeaderHolder(val text: TextView) : RecyclerView.ViewHolder(text)

    private class RowHolder(view: android.view.View) : RecyclerView.ViewHolder(view) {
        private val icon: ImageView = view.findViewById(R.id.ivIcon)
        private val title: TextView = view.findViewById(R.id.tvTitle)
        private val subtitle: TextView = view.findViewById(R.id.tvSubtitle)
        private val amount: TextView = view.findViewById(R.id.tvAmount)

        fun bind(tx: Transaction, showDay: Boolean, onLongClick: ((Transaction) -> Unit)?) {
            val context = itemView.context
            icon.setImageResource(tx.category.icon)
            val colorRes = when (tx.category) {
                Category.FOOD -> R.color.accent_text
                Category.TRANSPORT -> R.color.sky
                Category.SHOPPING -> R.color.amber
                Category.BILLS -> R.color.cat_violet
                Category.HEALTH, Category.INCOME -> R.color.income
                Category.EDUCATION -> R.color.cat_teal
                Category.LEISURE -> R.color.expense
                Category.OTHER -> R.color.text_secondary
            }
            val fgColor = ContextCompat.getColor(context, colorRes)
            val softBg = Color.argb(38, Color.red(fgColor), Color.green(fgColor), Color.blue(fgColor))
            ImageViewCompat.setImageTintList(icon, ColorStateList.valueOf(fgColor))
            icon.backgroundTintList = ColorStateList.valueOf(softBg)
            title.text = tx.title
            subtitle.text = if (showDay) {
                "${Format.dayLabel(tx.timeMillis)}, ${Format.time(tx.timeMillis)}"
            } else {
                "${tx.category.label} · ${Format.time(tx.timeMillis)}"
            }
            amount.text = Format.signedTaka(tx)
            amount.setTextColor(
                ContextCompat.getColor(context, if (tx.isIncome) R.color.income else R.color.expense)
            )
            itemView.setOnLongClickListener(
                onLongClick?.let { cb ->
                    android.view.View.OnLongClickListener {
                        cb(tx)
                        true
                    }
                }
            )
        }
    }

    private companion object {
        const val TYPE_HEADER = 0
        const val TYPE_ROW = 1

        val DIFF = object : DiffUtil.ItemCallback<TransactionListItem>() {
            override fun areItemsTheSame(a: TransactionListItem, b: TransactionListItem): Boolean {
                return when {
                    a is TransactionListItem.Header && b is TransactionListItem.Header -> a.text == b.text
                    a is TransactionListItem.Row && b is TransactionListItem.Row ->
                        a.transaction.id == b.transaction.id
                    else -> false
                }
            }

            override fun areContentsTheSame(a: TransactionListItem, b: TransactionListItem) = a == b
        }
    }
}
