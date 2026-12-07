package com.example.expensetracker

import android.app.Dialog
import android.content.Context
import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.text.InputType
import android.view.Gravity
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.CheckBox
import android.widget.EditText
import android.widget.GridLayout
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import androidx.annotation.ColorRes
import androidx.annotation.DrawableRes
import androidx.core.content.ContextCompat
import androidx.core.widget.ImageViewCompat
import com.google.android.material.bottomsheet.BottomSheetDialog

/**
 * Shared styled dialogs and bottom sheets matching the Obsidian & Lime design system.
 */
object AppDialogs {

    private fun createStyledDialog(context: Context, contentView: View): Dialog {
        val dialog = Dialog(context)
        dialog.setContentView(contentView)
        dialog.window?.apply {
            setBackgroundDrawable(ColorDrawable(Color.TRANSPARENT))
            setLayout(
                (context.resources.displayMetrics.widthPixels * 0.88f).toInt(),
                ViewGroup.LayoutParams.WRAP_CONTENT
            )
        }
        return dialog
    }

    private fun styleBadge(
        context: Context,
        badge: ImageView,
        @DrawableRes iconRes: Int,
        @ColorRes iconTintRes: Int,
        @ColorRes bgTintRes: Int
    ) {
        badge.setImageResource(iconRes)
        badge.backgroundTintList = ColorStateList.valueOf(ContextCompat.getColor(context, bgTintRes))
        ImageViewCompat.setImageTintList(
            badge,
            ColorStateList.valueOf(ContextCompat.getColor(context, iconTintRes))
        )
    }

    fun showResetDialog(context: Context, onConfirmReset: () -> Unit) {
        val view = LayoutInflater.from(context).inflate(R.layout.dialog_confirm, null)
        val dialog = createStyledDialog(context, view)

        val ivBadge = view.findViewById<ImageView>(R.id.ivDialogBadge)
        val tvTitle = view.findViewById<TextView>(R.id.tvDialogTitle)
        val tvMessage = view.findViewById<TextView>(R.id.tvDialogMessage)
        val chkUnderstand = view.findViewById<CheckBox>(R.id.chkUnderstand)
        val btnCancel = view.findViewById<TextView>(R.id.btnDialogCancel)
        val btnConfirm = view.findViewById<TextView>(R.id.btnDialogConfirm)

        styleBadge(context, ivBadge, R.drawable.ic_delete, R.color.expense, R.color.chip_expense_bg)
        tvTitle.text = "Reset all data?"
        tvMessage.text = "This will permanently clear your name, photo, and all saved transactions on this device. This can't be undone."

        chkUnderstand.visibility = View.VISIBLE
        btnConfirm.text = "Reset"
        btnConfirm.isEnabled = false
        btnConfirm.alpha = 0.35f

        chkUnderstand.setOnCheckedChangeListener { _, checked ->
            btnConfirm.isEnabled = checked
            btnConfirm.alpha = if (checked) 1f else 0.35f
        }

        btnCancel.setOnClickListener { dialog.dismiss() }
        btnConfirm.setOnClickListener {
            dialog.dismiss()
            onConfirmReset()
        }
        dialog.show()
    }

    fun showDeleteTransactionDialog(
        context: Context,
        tx: Transaction,
        onConfirmDelete: () -> Unit
    ) {
        val view = LayoutInflater.from(context).inflate(R.layout.dialog_confirm, null)
        val dialog = createStyledDialog(context, view)

        val ivBadge = view.findViewById<ImageView>(R.id.ivDialogBadge)
        val tvTitle = view.findViewById<TextView>(R.id.tvDialogTitle)
        val tvMessage = view.findViewById<TextView>(R.id.tvDialogMessage)
        val layoutPreview = view.findViewById<View>(R.id.layoutTxPreview)
        val ivCategory = view.findViewById<ImageView>(R.id.ivPreviewCategory)
        val tvPreviewTitle = view.findViewById<TextView>(R.id.tvPreviewTitle)
        val tvPreviewSub = view.findViewById<TextView>(R.id.tvPreviewSubtitle)
        val tvPreviewAmt = view.findViewById<TextView>(R.id.tvPreviewAmount)
        val btnCancel = view.findViewById<TextView>(R.id.btnDialogCancel)
        val btnConfirm = view.findViewById<TextView>(R.id.btnDialogConfirm)

        styleBadge(context, ivBadge, R.drawable.ic_delete, R.color.expense, R.color.chip_expense_bg)
        tvTitle.text = "Delete this transaction?"
        tvMessage.text = "You can undo this right after."

        layoutPreview.visibility = View.VISIBLE
        ivCategory.setImageResource(tx.category.icon)
        ImageViewCompat.setImageTintList(
            ivCategory,
            ColorStateList.valueOf(ContextCompat.getColor(context, R.color.text_primary))
        )
        tvPreviewTitle.text = tx.title.ifEmpty { tx.category.label }
        tvPreviewSub.text = "${Format.dayLabel(tx.timeMillis)}, ${Format.time(tx.timeMillis)}"
        tvPreviewAmt.text = Format.signedTaka(tx)
        tvPreviewAmt.setTextColor(
            ContextCompat.getColor(context, if (tx.isIncome) R.color.income else R.color.expense)
        )

        btnConfirm.text = "Delete"
        btnCancel.setOnClickListener { dialog.dismiss() }
        btnConfirm.setOnClickListener {
            dialog.dismiss()
            onConfirmDelete()
        }
        dialog.show()
    }

    fun showLogOutDialog(context: Context, onConfirmLogOut: () -> Unit) {
        val view = LayoutInflater.from(context).inflate(R.layout.dialog_confirm, null)
        val dialog = createStyledDialog(context, view)

        val ivBadge = view.findViewById<ImageView>(R.id.ivDialogBadge)
        val tvTitle = view.findViewById<TextView>(R.id.tvDialogTitle)
        val tvMessage = view.findViewById<TextView>(R.id.tvDialogMessage)
        val btnCancel = view.findViewById<TextView>(R.id.btnDialogCancel)
        val btnConfirm = view.findViewById<TextView>(R.id.btnDialogConfirm)

        styleBadge(context, ivBadge, R.drawable.ic_logout, R.color.warn, R.color.warn_soft)
        tvTitle.text = "Log out?"
        tvMessage.text = "You will be signed out of Google. Your local transactions will stay on this device."
        btnConfirm.text = "Log out"

        btnCancel.setOnClickListener { dialog.dismiss() }
        btnConfirm.setOnClickListener {
            dialog.dismiss()
            onConfirmLogOut()
        }
        dialog.show()
    }

    fun showPermissionDialog(
        context: Context,
        @DrawableRes iconRes: Int,
        title: String,
        message: String,
        onAllow: () -> Unit
    ) {
        val view = LayoutInflater.from(context).inflate(R.layout.dialog_confirm, null)
        val dialog = createStyledDialog(context, view)

        val ivBadge = view.findViewById<ImageView>(R.id.ivDialogBadge)
        val tvTitle = view.findViewById<TextView>(R.id.tvDialogTitle)
        val tvMessage = view.findViewById<TextView>(R.id.tvDialogMessage)
        val btnCancel = view.findViewById<TextView>(R.id.btnDialogCancel)
        val btnConfirm = view.findViewById<TextView>(R.id.btnDialogConfirm)

        styleBadge(context, ivBadge, iconRes, R.color.info, R.color.info_soft)
        tvTitle.text = title
        tvMessage.text = message

        btnCancel.text = "Not now"
        btnConfirm.text = "Allow"
        btnConfirm.setBackgroundResource(R.drawable.bg_lime_button_14)
        btnConfirm.setTextColor(ContextCompat.getColor(context, R.color.on_lime))

        btnCancel.setOnClickListener { dialog.dismiss() }
        btnConfirm.setOnClickListener {
            dialog.dismiss()
            onAllow()
        }
        dialog.show()
    }

    fun showBudgetDialog(
        context: Context,
        currentBudget: Long,
        onSave: (Long) -> Unit
    ) {
        val view = LayoutInflater.from(context).inflate(R.layout.dialog_input, null)
        val dialog = createStyledDialog(context, view)

        val ivBadge = view.findViewById<ImageView>(R.id.ivInputBadge)
        styleBadge(context, ivBadge, R.drawable.ic_quick_budget, R.color.accent_text, R.color.lime_soft)

        val etInput = view.findViewById<EditText>(R.id.etDialogInput)
        val btnCancel = view.findViewById<TextView>(R.id.btnInputCancel)
        val btnSave = view.findViewById<TextView>(R.id.btnInputSave)

        etInput.inputType = InputType.TYPE_CLASS_NUMBER
        etInput.setText(currentBudget.toString())
        etInput.setSelection(etInput.text.length)

        view.findViewById<TextView>(R.id.chip20k).setOnClickListener {
            etInput.setText("20000")
            etInput.setSelection(etInput.text.length)
        }
        view.findViewById<TextView>(R.id.chip30k).setOnClickListener {
            etInput.setText("30000")
            etInput.setSelection(etInput.text.length)
        }
        view.findViewById<TextView>(R.id.chip40k).setOnClickListener {
            etInput.setText("40000")
            etInput.setSelection(etInput.text.length)
        }

        btnCancel.setOnClickListener { dialog.dismiss() }
        btnSave.setOnClickListener {
            val amount = etInput.text.toString().trim().replace(",", "").toLongOrNull()
            if (amount != null && amount > 0) {
                dialog.dismiss()
                onSave(amount)
            } else {
                etInput.error = "Enter a valid amount"
            }
        }
        dialog.show()
    }

    fun showEditNameDialog(
        context: Context,
        currentName: String,
        onSave: (String) -> Unit
    ) {
        val view = LayoutInflater.from(context).inflate(R.layout.dialog_input, null)
        val dialog = createStyledDialog(context, view)

        val ivBadge = view.findViewById<ImageView>(R.id.ivInputBadge)
        styleBadge(context, ivBadge, R.drawable.ic_edit, R.color.accent_text, R.color.lime_soft)
        view.findViewById<TextView>(R.id.tvInputTitle).text = "Display name"
        view.findViewById<TextView>(R.id.tvInputSubtitle).text = "Shown on your dashboard and profile."
        view.findViewById<TextView>(R.id.tvInputPrefix).visibility = View.GONE
        view.findViewById<LinearLayout>(R.id.layoutBudgetChips).visibility = View.GONE

        val etInput = view.findViewById<EditText>(R.id.etDialogInput)
        val params = etInput.layoutParams as LinearLayout.LayoutParams
        params.marginStart = 0
        etInput.layoutParams = params
        etInput.inputType = InputType.TYPE_CLASS_TEXT or InputType.TYPE_TEXT_FLAG_CAP_WORDS
        etInput.textSize = 18f
        etInput.hint = "Enter your name"
        etInput.setText(currentName)
        etInput.setSelection(etInput.text.length)

        view.findViewById<TextView>(R.id.btnInputCancel).setOnClickListener { dialog.dismiss() }
        view.findViewById<TextView>(R.id.btnInputSave).setOnClickListener {
            val name = etInput.text.toString().trim()
            if (name.isEmpty()) {
                etInput.error = "Name cannot be empty"
            } else {
                dialog.dismiss()
                onSave(name)
            }
        }
        dialog.show()
    }

    fun showPhotoOptionsSheet(
        context: Context,
        hasPhoto: Boolean,
        onTakePhoto: () -> Unit,
        onChooseGallery: () -> Unit,
        onRemovePhoto: () -> Unit
    ) {
        val sheet = BottomSheetDialog(context)
        val view = LayoutInflater.from(context).inflate(R.layout.dialog_photo_sheet, null)
        sheet.setContentView(view)

        (view.parent as? View)?.setBackgroundColor(Color.TRANSPARENT)

        view.findViewById<View>(R.id.optTakePhoto).setOnClickListener {
            sheet.dismiss()
            onTakePhoto()
        }
        view.findViewById<View>(R.id.optChooseGallery).setOnClickListener {
            sheet.dismiss()
            onChooseGallery()
        }

        val removeRow = view.findViewById<View>(R.id.optRemovePhoto)
        if (hasPhoto) {
            removeRow.visibility = View.VISIBLE
            removeRow.setOnClickListener {
                sheet.dismiss()
                onRemovePhoto()
            }
        }
        sheet.show()
    }

    fun showTransactionActionsSheet(
        context: Context,
        tx: Transaction,
        onEdit: () -> Unit,
        onChangeIcon: () -> Unit,
        onDelete: () -> Unit
    ) {
        val sheet = BottomSheetDialog(context)
        val view = LayoutInflater.from(context).inflate(R.layout.dialog_tx_actions_sheet, null)
        sheet.setContentView(view)
        (view.parent as? View)?.setBackgroundColor(Color.TRANSPARENT)

        val ivIcon = view.findViewById<ImageView>(R.id.ivSheetTxIcon)
        SmartIconResolver.bindTransactionIcon(ivIcon, tx)
        view.findViewById<TextView>(R.id.tvSheetTxTitle).text = tx.title.ifEmpty { tx.category.label }
        view.findViewById<TextView>(R.id.tvSheetTxSubtitle).text =
            "${Format.dayLabel(tx.timeMillis)}, ${Format.time(tx.timeMillis)}"
        val tvAmt = view.findViewById<TextView>(R.id.tvSheetTxAmount)
        tvAmt.text = Format.signedTaka(tx)
        tvAmt.setTextColor(
            ContextCompat.getColor(context, if (tx.isIncome) R.color.income else R.color.expense)
        )

        view.findViewById<View>(R.id.optTxEdit).setOnClickListener {
            sheet.dismiss()
            onEdit()
        }
        view.findViewById<View>(R.id.optTxChangeIcon).setOnClickListener {
            sheet.dismiss()
            onChangeIcon()
        }
        view.findViewById<View>(R.id.optTxDelete).setOnClickListener {
            sheet.dismiss()
            onDelete()
        }
        sheet.show()
    }

    fun showIconPickerSheet(
        context: Context,
        onSelectIconKey: (String) -> Unit
    ) {
        val sheet = BottomSheetDialog(context)
        val view = LayoutInflater.from(context).inflate(R.layout.dialog_icon_picker_sheet, null)
        sheet.setContentView(view)
        (view.parent as? View)?.setBackgroundColor(Color.TRANSPARENT)

        val grid = view.findViewById<GridLayout>(R.id.gridIconChoices)
        val density = context.resources.displayMetrics.density

        SmartIconResolver.ICON_CHOICES.forEach { choice ->
            val tile = LinearLayout(context).apply {
                layoutParams = GridLayout.LayoutParams().apply {
                    width = 0
                    columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f)
                    setMargins(
                        (4 * density).toInt(),
                        (4 * density).toInt(),
                        (4 * density).toInt(),
                        (8 * density).toInt()
                    )
                }
                orientation = LinearLayout.VERTICAL
                gravity = Gravity.CENTER
                setPadding(
                    (6 * density).toInt(),
                    (10 * density).toInt(),
                    (6 * density).toInt(),
                    (10 * density).toInt()
                )
                setBackgroundResource(R.drawable.bg_tag_unselected)
                isClickable = true
                isFocusable = true
                setOnClickListener {
                    sheet.dismiss()
                    onSelectIconKey(choice.key)
                }
            }

            val fgColor = ContextCompat.getColor(context, choice.colorRes)
            val icon = ImageView(context).apply {
                layoutParams = LinearLayout.LayoutParams((36 * density).toInt(), (36 * density).toInt())
                setImageResource(choice.iconRes)
                setPadding((7 * density).toInt(), (7 * density).toInt(), (7 * density).toInt(), (7 * density).toInt())
                setBackgroundResource(R.drawable.bg_icon_soft)
                backgroundTintList = ColorStateList.valueOf(
                    Color.argb(38, Color.red(fgColor), Color.green(fgColor), Color.blue(fgColor))
                )
                if (!choice.preserveOriginalColors) {
                    ImageViewCompat.setImageTintList(this, ColorStateList.valueOf(fgColor))
                }
            }

            val label = TextView(context).apply {
                layoutParams = LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT
                ).apply { topMargin = (6 * density).toInt() }
                text = choice.label
                textSize = 11f
                maxLines = 1
                setTextColor(ContextCompat.getColor(context, R.color.text_secondary))
            }

            tile.addView(icon)
            tile.addView(label)
            grid.addView(tile)
        }

        sheet.show()
    }
}
