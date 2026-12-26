package com.moeosu.volumetile

import android.app.Activity
import android.os.Bundle
import android.view.Gravity
import android.widget.LinearLayout
import android.widget.TextView

class MainActivity : Activity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val padding = (24 * resources.displayMetrics.density).toInt()
        val layout = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(padding, padding, padding, padding)
        }
        layout.addView(TextView(this).apply {
            text = "VolumeTile"
            textSize = 28f
        })
        layout.addView(TextView(this).apply {
            text = "将音量等级磁贴添加到系统控制中心：\n\n1. 从屏幕顶部向下滑动两次，展开快速设置面板。\n2. 点击编辑按钮（铅笔图标）。\n3. 找到“音量等级”磁贴并拖到上方。\n4. 点击磁贴即可显示系统音量面板。\n\n磁贴显示媒体音量的当前等级/最高等级。"
            textSize = 16f
            setPadding(0, padding, 0, 0)
        })
        setContentView(layout)
    }
}
