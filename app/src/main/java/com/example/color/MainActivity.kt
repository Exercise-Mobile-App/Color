package com.example.color

import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.View
import android.widget.Button
import androidx.appcompat.app.AppCompatActivity
import androidx.constraintlayout.widget.ConstraintLayout
import androidx.core.content.ContextCompat
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import android.widget.TextView

class MainActivity : AppCompatActivity() {

    private lateinit var rootLayout: ConstraintLayout
    private lateinit var btnApply: Button
    private lateinit var colorPreferences: ColorPreferences // Giữ nguyên ColorPreferences.kt

    // Các View đại diện cho các lựa chọn màu
    private lateinit var viewColorBlue: View
    private lateinit var viewColorPink: View
    private lateinit var viewColorDark: View

    // Biến để theo dõi View đang được chọn
    private var selectedView: View? = null

    // Ánh xạ tên màu trong DataStore với mã màu Hex/Int của Android
    private val colorMap = mapOf(
        "BLUE" to Color.rgb(89, 165, 226),  // #59A5E2
        "PINK" to Color.rgb(201, 24, 113),  // #C91871
        "DARK" to Color.rgb(44, 44, 44),    // #2C2C2C
        "WHITE" to Color.WHITE // Mặc định là Trắng
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        // Ánh xạ View
        rootLayout = findViewById(R.id.root_layout)
        btnApply = findViewById(R.id.btn_apply)
        viewColorBlue = findViewById(R.id.view_color_blue)
        viewColorPink = findViewById(R.id.view_color_pink)
        viewColorDark = findViewById(R.id.view_color_dark)

        // Khởi tạo DataStore
        colorPreferences = ColorPreferences(applicationContext)

        // 1. Tải và áp dụng màu đã lưu
        loadSavedColor()

        // 2. Thiết lập Listener cho các View chọn màu
        val colorViews = listOf(viewColorBlue, viewColorPink, viewColorDark)
        colorViews.forEach { view ->
            view.setOnClickListener {
                setSelectedColor(it)
            }
        }

        // 3. Xử lý nút Apply
        btnApply.setOnClickListener {
            // Lấy tên màu từ tag của View được chọn (hoặc màu đã lưu nếu chưa chọn)
            val colorName = selectedView?.tag?.toString() ?: "WHITE"
            saveAndApplyColor(colorName)
        }
    }

    // MARK: - Core Logic

    /**
     * Xử lý việc chọn View (thay đổi trạng thái viền).
     */
    private fun setSelectedColor(view: View) {
        // Bỏ chọn View cũ
        selectedView?.let { removeBorder(it) }

        // Chọn View mới
        selectedView = view
        addBorder(view)
    }

    /**
     * Thêm viền (border) màu xanh nhạt cho View được chọn.
     */
    private fun addBorder(view: View) {
        // Lấy Drawable hiện tại của View
        val drawable = view.background as? GradientDrawable
        // Nếu không phải GradientDrawable (hoặc Shape), cần tạo một Drawable mới.

        // Cập nhật viền cho Drawable.
        drawable?.mutate() // Đảm bảo chỉ thay đổi Drawable này
        drawable?.setStroke(5, ContextCompat.getColor(this, android.R.color.holo_blue_light))
    }

    /**
     * Loại bỏ viền khỏi View.
     */
    private fun removeBorder(view: View) {
        val drawable = view.background as? GradientDrawable
        drawable?.mutate()
        drawable?.setStroke(0, Color.TRANSPARENT) // Đặt độ dày viền về 0
    }


    /**
     * Tải màu đã lưu từ DataStore và áp dụng.
     */
    private fun loadSavedColor() {
        lifecycleScope.launch {
            val colorName = colorPreferences.savedColor.first()
            applyColorToBackground(colorName)

            // Đặt View được chọn ban đầu dựa trên màu đã tải
            val initialView = when (colorName) {
                "BLUE" -> viewColorBlue
                "PINK" -> viewColorPink
                "DARK" -> viewColorDark
                else -> null
            }
            initialView?.let {
                selectedView = it
                addBorder(it) // Thêm viền cho View đã lưu
            }
        }
    }

    /**
     * Lưu màu mới vào DataStore và áp dụng lên giao diện.
     */
    private fun saveAndApplyColor(colorName: String) {
        lifecycleScope.launch {
            colorPreferences.saveColor(colorName)
            applyColorToBackground(colorName)
            // Đồng thời cập nhật trạng thái text (ví dụ: đổi màu text)
            updateTextViewColors(colorName)
        }
    }

    /**
     * Chuyển tên màu String thành giá trị màu và áp dụng cho View.
     */
    private fun applyColorToBackground(colorName: String) {
        val colorInt = colorMap[colorName] ?: Color.WHITE
        rootLayout.setBackgroundColor(colorInt)
    }

    /**
     * Cập nhật màu của TextView cho phù hợp với màu nền
     */
    private fun updateTextViewColors(colorName: String) {
        // Khi màu nền là Đen/Dark, Text nên là Trắng
        val textColor = if (colorName == "DARK") {
            Color.WHITE
        } else {
            Color.BLACK
        }

        findViewById<TextView>(R.id.tv_title_setting).setTextColor(textColor)
        findViewById<TextView>(R.id.tv_description).setTextColor(if (colorName == "DARK") Color.LTGRAY else Color.GRAY)
    }
}