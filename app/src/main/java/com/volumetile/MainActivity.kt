package com.volumetile

import android.app.Activity
import android.content.Context
import android.media.AudioManager
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.View
import android.view.ViewTreeObserver
import android.view.inputmethod.InputMethodManager
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import android.text.Editable
import android.text.TextWatcher

class MainActivity : Activity() {
    private lateinit var audio: AudioManager
    private lateinit var volumeInput: EditText
    private val handler = Handler(Looper.getMainLooper())
    private var lastLegalValue = 0
    private var keyboardVisible = false
    private var applyingText = false
    private val applyRunnable = Runnable { applyInputValue() }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        audio = getSystemService(Context.AUDIO_SERVICE) as AudioManager
        lastLegalValue = currentVolume()

        val padding = dp(20)
        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(padding, padding, padding, padding)
            isFocusableInTouchMode = true
        }

        root.addView(TextView(this).apply {
            text = "音量等级"
            textSize = 26f
        })

        val controls = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setPadding(0, dp(24), 0, dp(16))
        }

        fun addVolumeButton(label: String, delta: Int) {
            controls.addView(Button(this).apply {
                text = label
                isAllCaps = false
                setOnClickListener { changeVolume(delta) }
            }, LinearLayout.LayoutParams(0, dp(52), 1f).apply {
                marginEnd = dp(3)
            })
        }

        addVolumeButton("-10", -10)
        addVolumeButton("-1", -1)

        volumeInput = EditText(this).apply {
            setSingleLine(true)
            textSize = 20f
            gravity = Gravity.CENTER
            inputType = android.text.InputType.TYPE_CLASS_NUMBER
            setText(lastLegalValue.toString())
            selectAll()
        }
        controls.addView(volumeInput, LinearLayout.LayoutParams(0, dp(52), 1.5f).apply {
            marginStart = dp(3)
            marginEnd = dp(3)
        })

        addVolumeButton("+1", 1)
        addVolumeButton("+10", 10)
        root.addView(controls)

        root.addView(TextView(this).apply {
            text = "输入 0 到系统最高音量等级，数值会自动应用。键盘打开时等待 2 秒；收起键盘后立即应用。"
            textSize = 14f
        })
        root.addView(TextView(this).apply {
            text = "快速设置磁贴：从屏幕顶部向下滑动两次，点击编辑按钮，将“音量等级”添加到控制中心。"
            textSize = 14f
            setPadding(0, dp(20), 0, 0)
        })

        volumeInput.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                if (applyingText) return
                handler.removeCallbacks(applyRunnable)
                if (keyboardVisible) {
                    handler.postDelayed(applyRunnable, 2_000)
                } else {
                    handler.post(applyRunnable)
                }
            }
            override fun afterTextChanged(s: Editable?) = Unit
        })

        root.viewTreeObserver.addOnGlobalLayoutListener(object : ViewTreeObserver.OnGlobalLayoutListener {
            override fun onGlobalLayout() {
                val visibleFrame = android.graphics.Rect()
                root.getWindowVisibleDisplayFrame(visibleFrame)
                val totalHeight = root.rootView.height
                val obscuredHeight = totalHeight - visibleFrame.bottom
                val nowVisible = obscuredHeight > dp(180)
                if (keyboardVisible && !nowVisible) {
                    keyboardVisible = false
                    handler.removeCallbacks(applyRunnable)
                    applyInputValue()
                } else {
                    keyboardVisible = nowVisible
                }
            }
        })

        setContentView(root)
    }

    private fun currentVolume(): Int =
        audio.getStreamVolume(AudioManager.STREAM_MUSIC)

    private fun maximumVolume(): Int =
        audio.getStreamMaxVolume(AudioManager.STREAM_MUSIC)

    private fun changeVolume(delta: Int) {
        val next = (currentVolume() + delta).coerceIn(0, maximumVolume())
        audio.setStreamVolume(AudioManager.STREAM_MUSIC, next, 0)
        setInputValue(next)
    }

    private fun applyInputValue() {
        if (!::volumeInput.isInitialized) return
        val raw = volumeInput.text.toString()
        val parsed = raw.toIntOrNull()
        if (raw.isEmpty() || parsed == null || parsed !in 0..maximumVolume()) {
            setInputValue(lastLegalValue.coerceIn(0, maximumVolume()))
            return
        }
        audio.setStreamVolume(AudioManager.STREAM_MUSIC, parsed, 0)
        lastLegalValue = parsed
    }

    private fun setInputValue(value: Int) {
        lastLegalValue = value
        if (!::volumeInput.isInitialized) return
        if (volumeInput.text.toString() != value.toString()) {
            applyingText = true
            volumeInput.setText(value.toString())
            volumeInput.setSelection(volumeInput.text.length)
            applyingText = false
        }
    }

    private fun dp(value: Int): Int =
        (value * resources.displayMetrics.density).toInt()
}
