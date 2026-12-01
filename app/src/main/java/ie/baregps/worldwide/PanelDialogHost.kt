package ie.baregps.worldwide

import android.app.AlertDialog
import android.graphics.Color
import android.graphics.Typeface
import android.view.Gravity
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import androidx.activity.ComponentActivity
import androidx.core.view.setPadding

data class PanelDialogAction(
    val title: String,
    val role: PanelDialogActionRole = PanelDialogActionRole.Normal,
    val dismissesDialog: Boolean = true,
    val onClick: () -> Unit,
)

enum class PanelDialogActionRole {
    Normal,
    Destructive,
    Cancel,
}

class PanelDialogHost(
    private val activity: ComponentActivity,
    private val blue: Int,
    private val dp: (Int) -> Int,
) {
    private val dialogTextBuilder = DialogTextBuilder(activity, dp)

    fun showPanelDialog(
        title: String,
        bottomActions: List<PanelDialogAction> = emptyList(),
        build: LinearLayout.() -> Unit,
    ): AlertDialog {
        lateinit var dialog: AlertDialog
        val content = panelContent(title).apply {
            build()
        }
        val shell = panelShell(
            content = content,
            includeDone = true,
            bottomActions = bottomActions,
            onDone = { dialog.dismiss() },
            dismiss = { dialog.dismiss() },
        )
        dialog = AlertDialog.Builder(activity)
            .setView(shell)
            .create()
        dialog.show()
        applyIosWindowStyle(dialog)
        return dialog
    }

    fun showMessageDialog(title: String, message: String, body: List<String> = emptyList()): AlertDialog {
        lateinit var dialog: AlertDialog
        val content = panelContent(title).apply {
            sectionText(message)
            body.forEach { sectionText(it) }
        }
        val shell = panelShell(content, includeDone = true, onDone = { dialog.dismiss() }, dismiss = { dialog.dismiss() })
        dialog = AlertDialog.Builder(activity)
            .setView(shell)
            .create()
        dialog.show()
        applyIosWindowStyle(dialog)
        return dialog
    }

    fun showLoadingDialog(title: String, message: String): AlertDialog {
        lateinit var dialog: AlertDialog
        val content = panelContent(title).apply {
            sectionText(message)
        }
        val shell = panelShell(content, includeDone = true, onDone = { dialog.dismiss() }, dismiss = { dialog.dismiss() })
        dialog = AlertDialog.Builder(activity)
            .setView(shell)
            .create()
        dialog.show()
        applyIosWindowStyle(dialog)
        return dialog
    }

    fun showInputDialog(
        title: String,
        message: String? = null,
        input: View,
        primaryTitle: String,
        cancelTitle: String = "Cancel",
        extraActions: List<PanelDialogAction> = emptyList(),
        onPrimary: () -> Unit,
    ): AlertDialog {
        lateinit var dialog: AlertDialog
        val content = panelContent(title).apply {
            message?.let { sectionText(it) }
            addView(input, LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
            actionLink(primaryTitle) {
                dialog.dismiss()
                onPrimary()
            }
            extraActions.forEach { action ->
                actionLink(action.title, action.role) {
                    if (action.dismissesDialog) dialog.dismiss()
                    action.onClick()
                }
            }
            actionLink(cancelTitle, PanelDialogActionRole.Cancel) { dialog.dismiss() }
        }
        dialog = AlertDialog.Builder(activity)
            .setView(panelShell(content, includeDone = false, onDone = { dialog.dismiss() }, dismiss = { dialog.dismiss() }))
            .create()
        dialog.show()
        applyIosWindowStyle(dialog)
        return dialog
    }

    fun showActionDialog(title: String, message: String? = null, actions: List<PanelDialogAction>): AlertDialog {
        lateinit var dialog: AlertDialog
        val content = panelContent(title).apply {
            message?.let { sectionText(it) }
            actions.forEach { action ->
                actionLink(action.title, action.role) {
                    if (action.dismissesDialog) dialog.dismiss()
                    action.onClick()
                }
            }
        }
        dialog = AlertDialog.Builder(activity)
            .setView(panelShell(content, includeDone = false, onDone = { dialog.dismiss() }, dismiss = { dialog.dismiss() }))
            .create()
        dialog.show()
        applyIosWindowStyle(dialog)
        return dialog
    }

    private fun panelContent(title: String): LinearLayout =
        LinearLayout(activity).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(20), dp(20), dp(10))
            addView(LinearLayout(context).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                val logo = ImageView(context).apply {
                    setImageResource(R.drawable.baregps_logo)
                    scaleType = ImageView.ScaleType.CENTER_CROP
                    background = AppDrawables.roundedRect(Color.TRANSPARENT, dp(5).toFloat())
                    foreground = AppDrawables.borderRect(Color.TRANSPARENT, Color.rgb(198, 198, 202), 0.5f, dp(5).toFloat())
                    clipToOutline = true
                }
                addView(logo, LinearLayout.LayoutParams(dp(24), dp(24)))
                addView(TextView(context).apply {
                    text = title
                    textSize = 20f
                    typeface = Typeface.DEFAULT_BOLD
                    gravity = Gravity.CENTER
                    setTextColor(Color.BLACK)
                }, LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f).apply {
                    leftMargin = dp(10)
                    rightMargin = dp(10)
                })
                addView(View(context), LinearLayout.LayoutParams(dp(24), dp(24)))
            }, LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
        }

    private fun panelShell(
        content: LinearLayout,
        includeDone: Boolean,
        bottomActions: List<PanelDialogAction> = emptyList(),
        onDone: () -> Unit,
        dismiss: () -> Unit,
    ): LinearLayout {
        val scroll = ScrollView(activity).apply { addView(content) }
        return LinearLayout(activity).apply {
            orientation = LinearLayout.VERTICAL
            addView(scroll, LinearLayout.LayoutParams(LinearLayout.LayoutParams.MATCH_PARENT, 0, 1f))
            if (includeDone) {
                addView(LinearLayout(context).apply {
                    orientation = LinearLayout.HORIZONTAL
                    gravity = Gravity.CENTER
                    bottomActions.forEach { action ->
                        addView(bottomActionText(action.title, action.role) {
                            if (action.dismissesDialog) dismiss()
                            action.onClick()
                        }, LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply {
                            leftMargin = dp(16)
                            rightMargin = dp(16)
                        })
                    }
                    addView(bottomActionText("Done", PanelDialogActionRole.Normal, onDone), LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT).apply {
                        leftMargin = dp(16)
                        rightMargin = dp(16)
                    })
                }, LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
            }
        }
    }

    private fun bottomActionText(text: String, role: PanelDialogActionRole, onClick: () -> Unit): TextView =
        TextView(activity).apply {
            this.text = text
            textSize = 16f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(if (role == PanelDialogActionRole.Destructive) Color.rgb(218, 55, 48) else blue)
            gravity = Gravity.CENTER
            setPadding(0, dp(12), 0, dp(16))
            setOnClickListener { onClick() }
        }

    private fun LinearLayout.sectionText(text: String) {
        dialogTextBuilder.sectionText(this, text)
    }

    private fun LinearLayout.actionLink(text: String, role: PanelDialogActionRole = PanelDialogActionRole.Normal, onClick: () -> Unit) {
        val color = when (role) {
            PanelDialogActionRole.Normal -> blue
            PanelDialogActionRole.Destructive -> Color.rgb(218, 55, 48)
            PanelDialogActionRole.Cancel -> Color.rgb(92, 92, 98)
        }
        addView(TextView(context).apply {
            this.text = text
            textSize = 16f
            typeface = Typeface.DEFAULT_BOLD
            setTextColor(color)
            gravity = Gravity.CENTER
            setPadding(0, dp(12), 0, dp(12))
            setOnClickListener { onClick() }
        }, LinearLayout.LayoutParams.MATCH_PARENT, LinearLayout.LayoutParams.WRAP_CONTENT)
    }

    fun showWithCenteredDone(dialog: AlertDialog): AlertDialog {
        dialog.setOnShowListener {
            centerDoneButton(dialog, AlertDialog.BUTTON_POSITIVE)
            centerDoneButton(dialog, AlertDialog.BUTTON_NEGATIVE)
            centerDoneButton(dialog, AlertDialog.BUTTON_NEUTRAL)
        }
        dialog.show()
        return dialog
    }

    private fun centerDoneButton(dialog: AlertDialog, whichButton: Int) {
        val button = dialog.getButton(whichButton) ?: return
        if (!button.text.toString().equals("Done", ignoreCase = true)) return
        val parent = button.parent as? LinearLayout ?: return
        parent.gravity = Gravity.CENTER
        button.gravity = Gravity.CENTER
        button.setTextColor(blue)
        (button.layoutParams as? LinearLayout.LayoutParams)?.let { params ->
            params.width = ViewGroup.LayoutParams.WRAP_CONTENT
            params.weight = 0f
            params.leftMargin = dp(16)
            params.rightMargin = dp(16)
            button.layoutParams = params
        }
    }

    private fun applyIosWindowStyle(dialog: AlertDialog) {
        dialog.window?.apply {
            setDimAmount(0.35f)
            addFlags(android.view.WindowManager.LayoutParams.FLAG_DIM_BEHIND)
        }
    }
}
