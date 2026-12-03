package com.hayday.planner

import android.os.Bundle
import android.view.Gravity
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import android.graphics.Color
import android.content.Context

class MainActivity : AppCompatActivity() {
    private val crops = listOf("گندم" to "۲ دقیقه", "ذرت" to "۵ دقیقه", "هویج" to "۱۰ دقیقه",
        "سویا" to "۲۰ دقیقه", "نیشکر" to "۳۰ دقیقه", "پنبه" to "۲ ساعت و ۳۰ دقیقه",
        "کدو تنبل" to "۳ ساعت", "فلفل قرمز" to "۴ ساعت")
    private val selected = linkedSetOf("گندم", "ذرت")
    private lateinit var summary: TextView
    private lateinit var plots: SeekBar
    private lateinit var goal: Spinner
    private lateinit var strategy: Spinner
    private lateinit var repeat: CheckBox
    private val taskChecks = mutableListOf<CheckBox>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = getSharedPreferences("planner", Context.MODE_PRIVATE)
        selected.clear()
        selected.addAll(prefs.getStringSet("crops", setOf("گندم", "ذرت")) ?: setOf("گندم", "ذرت"))

        val scroll = ScrollView(this)
        val page = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(36, 28, 36, 36)
            setBackgroundColor(Color.rgb(245, 248, 244))
        }
        scroll.addView(page)
        setContentView(scroll)

        page.addView(text("🌾 HAY DAY PLANNER", 25, Color.rgb(36,94,61), true))
        page.addView(text("برنامه‌ریز و دستیار مدیریت مزرعه • نسخه ۱.۰", 14))
        page.addView(section("۱. هدف برنامه"))
        goal = spinner(listOf("مدیریت کامل مزرعه", "درآمدزایی و جمع‌آوری سکه", "افزایش سطح بازی", "تولید و انبار محصولات", "توسعه مزرعه"))
        page.addView(goal)
        page.addView(section("۲. اولویت"))
        val priority = spinner(listOf("اقتصادی", "متعادل", "سریع"))
        page.addView(priority)
        page.addView(section("۳. وظایف مورد پیگیری"))
        listOf("کاشت و برداشت محصولات", "رسیدگی به حیوانات", "تولید کارخانه‌ها", "بررسی سفارش‌ها").forEachIndexed { i, label ->
            val cb = CheckBox(this).apply { text = label; isChecked = i < 3; textSize = 15f }
            taskChecks.add(cb); page.addView(cb)
        }
        page.addView(section("۴. محصولات موردنظر"))
        crops.forEach { (name, time) ->
            val cb = CheckBox(this).apply {
                text = "$name  •  زمان رشد مرجع: $time"
                isChecked = selected.contains(name)
                textSize = 14f
                setOnCheckedChangeListener { _, checked ->
                    if (checked) selected.add(name) else selected.remove(name)
                    updateSummary()
                }
            }
            page.addView(cb)
        }
        page.addView(section("۵. تعداد زمین‌های برنامه‌ریزی‌شده"))
        plots = SeekBar(this).apply { max = 99; progress = prefs.getInt("plots", 19) }
        page.addView(plots)
        val plotLabel = text("۲۰ قطعه", 14)
        page.addView(plotLabel)
        plots.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(s: SeekBar?, p: Int, user: Boolean) {
                plotLabel.text = "${p + 1} قطعه"; updateSummary()
            }
            override fun onStartTrackingTouch(s: SeekBar?) {}
            override fun onStopTrackingTouch(s: SeekBar?) {}
        })
        page.addView(section("۶. روش برنامه‌ریزی کاشت"))
        strategy = spinner(listOf("متعادل؛ ترکیب محصولات", "سریع‌ترین برداشت", "اولویت درآمدزایی", "مطابق سفارش‌ها", "فقط انتخاب‌های دستی"))
        page.addView(strategy)
        repeat = CheckBox(this).apply { text = "یادآوری کاشت مجدد پس از برداشت"; isChecked = true }
        page.addView(repeat)
        page.addView(section("۷. خلاصه برنامه"))
        summary = text("", 14)
        page.addView(summary)
        val save = Button(this).apply {
            text = "ذخیره برنامه"
            setOnClickListener {
                prefs.edit().putStringSet("crops", selected.toSet()).putInt("plots", plots.progress).apply()
                Toast.makeText(this@MainActivity, "تنظیمات روی گوشی ذخیره شد.", Toast.LENGTH_SHORT).show()
                updateSummary()
            }
        }
        page.addView(save)
        page.addView(text("این برنامه فقط برنامه‌ریزی و یادآوری انجام می‌دهد؛ بازی را کنترل نمی‌کند و به حساب Supercell متصل نیست.", 12, Color.DKGRAY))
        updateSummary()
    }

    private fun updateSummary() {
        if (!::summary.isInitialized) return
        val activeTasks = taskChecks.count { it.isChecked }
        summary.text = "هدف: ${goal.selectedItem}\nاولویت: ${if (::goal.isInitialized) "انتخاب‌شده" else ""}\nمحصولات: ${selected.joinToString("، ").ifBlank { "هیچ‌کدام" }}\nزمین‌ها: ${plots.progress + 1} قطعه\nوظایف پیگیری: $activeTasks از ۴\nکاشت مجدد: ${if (repeat.isChecked) "یادآوری فعال" else "خاموش"}"
    }

    private fun section(value: String) = text(value, 18, Color.rgb(36,94,61), true).apply {
        setPadding(0, 28, 0, 10)
    }
    private fun text(value: String, size: Int, color: Int = Color.DKGRAY, bold: Boolean = false) =
        TextView(this).apply {
            text = value; textSize = size.toFloat(); setTextColor(color)
            if (bold) setTypeface(typeface, android.graphics.Typeface.BOLD)
            setPadding(0, 8, 0, 8)
        }
    private fun spinner(items: List<String>) = Spinner(this).apply {
        adapter = ArrayAdapter(this@MainActivity, android.R.layout.simple_spinner_dropdown_item, items)
    }
}
