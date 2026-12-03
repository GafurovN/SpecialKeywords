package com.example.specialkeywords

import android.app.Activity
import android.app.AlertDialog
import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.graphics.Typeface
import android.os.Build
import android.os.Bundle
import android.view.View
import android.view.WindowInsets
import android.view.WindowInsetsController
import android.widget.Button
import android.widget.EditText
import android.widget.HorizontalScrollView
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView

class MainActivity : Activity() {
    private var selected = Example.Inline
    private var hasRun = false
    private lateinit var selector: Button
    private lateinit var description: TextView
    private lateinit var code: TextView
    private lateinit var codeScroll: HorizontalScrollView
    private lateinit var output: TextView
    private lateinit var prediction: EditText
    private lateinit var progress: TextView
    private lateinit var topicTitle: TextView
    private lateinit var next: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val savedIndex = savedInstanceState?.getInt("example", 0) ?: 0
        selected = Example.entries.getOrElse(savedIndex) { Example.Inline }
        hasRun = savedInstanceState?.getBoolean("hasRun") ?: false

        val root = ScrollView(this).apply {
            setBackgroundColor(Color.rgb(250, 246, 233))
            clipToPadding = false
            setOnApplyWindowInsetsListener { view, insets ->
                if (Build.VERSION.SDK_INT >= 30) {
                    val bars = insets.getInsets(
                        WindowInsets.Type.systemBars() or WindowInsets.Type.displayCutout()
                    )
                    view.setPadding(bars.left, bars.top, bars.right, bars.bottom)
                }
                insets
            }
        }
        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(dp(20), dp(20), dp(20), dp(24))
        }
        root.addView(content)

        val header = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            background = panel(Color.rgb(41, 67, 53))
            setPadding(dp(18), dp(16), dp(18), dp(16))
        }
        progress = text("", 14f).apply { setTextColor(Color.rgb(219, 236, 207)) }
        topicTitle = text("", 32f).apply {
            setTextColor(Color.WHITE)
            setTypeface(typeface, Typeface.BOLD)
        }
        header.addView(progress)
        header.addView(topicTitle)
        content.addView(header)

        selector = Button(this).apply {
            text = "Choose a challenge"
            isAllCaps = false
            setOnClickListener { showTopics() }
        }
        content.addView(selector)

        code = text("", 14f).apply {
            typeface = Typeface.MONOSPACE
            setTextColor(Color.rgb(238, 247, 235))
            setTextIsSelectable(true)
            setPadding(dp(14), dp(14), dp(14), dp(14))
        }
        codeScroll = HorizontalScrollView(this).apply {
            background = panel(Color.rgb(36, 49, 41))
            addView(code)
        }
        content.addView(codeScroll)
        content.addView(text("What will this code output?", 18f).apply {
            setTypeface(typeface, Typeface.BOLD)
            setPadding(0, dp(18), 0, 0)
        })

        prediction = EditText(this).apply {
            hint = "Type your prediction (optional)"
            setText(savedInstanceState?.getString("prediction"))
            maxLines = 3
        }
        content.addView(prediction)

        val actions = LinearLayout(this)
        actions.addView(Button(this).apply {
            text = "Reveal output"
            isAllCaps = false
            backgroundTintList = ColorStateList.valueOf(Color.rgb(41, 67, 53))
            setTextColor(Color.WHITE)
            setOnClickListener {
                hasRun = true
                showOutput()
            }
        }, LinearLayout.LayoutParams(0, -2, 1f))
        next = Button(this).apply {
            text = "Next challenge"
            isAllCaps = false
            setOnClickListener { select(Example.entries[selected.ordinal + 1]) }
        }
        actions.addView(next, LinearLayout.LayoutParams(0, -2, 1f))
        content.addView(actions)

        output = text("", 17f).apply {
            background = panel(Color.rgb(222, 236, 212))
            setPadding(dp(14), dp(12), dp(14), dp(12))
            accessibilityLiveRegion = View.ACCESSIBILITY_LIVE_REGION_POLITE
            setTextIsSelectable(true)
        }
        description = text("", 16f).apply { setPadding(0, dp(10), 0, 0) }
        content.addView(output)
        content.addView(description)
        setContentView(root)
        if (Build.VERSION.SDK_INT >= 30) {
            val lightBars = WindowInsetsController.APPEARANCE_LIGHT_STATUS_BARS or
                WindowInsetsController.APPEARANCE_LIGHT_NAVIGATION_BARS
            window.insetsController?.setSystemBarsAppearance(lightBars, lightBars)
        }
        renderExample()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putInt("example", selected.ordinal)
        outState.putBoolean("hasRun", hasRun)
        outState.putString("prediction", prediction.text.toString())
    }

    private fun showTopics() {
        val topics = Example.entries.map { it.title }.toTypedArray()
        AlertDialog.Builder(this)
            .setTitle("Choose an example")
            .setSingleChoiceItems(topics, selected.ordinal) { dialog, index ->
                dialog.dismiss()
                select(Example.entries[index])
            }
            .show()
    }

    private fun select(example: Example) {
        selected = example
        hasRun = false
        prediction.text.clear()
        renderExample()
    }

    private fun renderExample() {
        progress.text = "Challenge ${selected.ordinal + 1} of ${Example.entries.size}"
        topicTitle.text = selected.title
        description.text = selected.description
        next.visibility = if (selected.ordinal < Example.entries.lastIndex) View.VISIBLE else View.GONE
        code.text = selected.code
        codeScroll.scrollTo(0, 0)
        showOutput()
    }

    private fun showOutput() {
        output.text = if (hasRun) selected.run() else ""
        val visibility = if (hasRun) View.VISIBLE else View.GONE
        output.visibility = visibility
        description.visibility = visibility
    }

    private fun text(value: String, size: Float) = TextView(this).apply {
        text = value
        textSize = size
        setTextColor(Color.rgb(29, 47, 37))
    }

    private fun panel(color: Int) = GradientDrawable().apply {
        setColor(color)
        cornerRadius = dp(16).toFloat()
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density + 0.5f).toInt()
}
