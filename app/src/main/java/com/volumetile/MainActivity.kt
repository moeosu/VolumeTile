package com.volumetile

import android.app.Activity
import android.content.Context
import android.media.AudioManager
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.view.Gravity
import android.view.ViewTreeObserver
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.TextView
import android.text.Editable
import android.text.TextWatcher
import kotlin.math.roundToInt

class MainActivity : Activity() {
    private lateinit var audio: AudioManager
    private lateinit var volumeInput: EditText
    private lateinit var volumeStatus: TextView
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
        val content = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            gravity = Gravity.CENTER_VERTICAL
            setPadding(padding, padding, padding, padding)
        }
        val root = ScrollView(this).apply {
            isFillViewport = true
            addView(content)
        }

        content.addView(TextView(this).apply {
            text = "音量等级"
            textSize = 26f
        })

        volumeStatus = TextView(this).apply {
            textSize = 18f
            setPadding(0, dp(16), 0, dp(4))
        }
        content.addView(volumeStatus)
        refreshVolumeDisplay()

        val controls = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setPadding(0, dp(12), 0, dp(12))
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
        content.addView(controls)

        content.addView(TextView(this).apply {
            text = "快捷音量比例"
            textSize = 16f
            setPadding(0, dp(8), 0, dp(4))
        })

        fun addPresetRow(labels: List<Pair<String, Pair<Int, Int>?>>) {
            val row = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER
            }
            labels.forEach { (label, fraction) ->
                row.addView(Button(this).apply {
                    text = label
                    isAllCaps = false
                    setOnClickListener {
                        val max = maximumVolume()
                        val target = if (fraction == null) {
                            max
                        } else {
                            (max * fraction.first.toFloat() / fraction.second).roundToInt()
                        }
                        setVolume(target)
                    }
                }, LinearLayout.LayoutParams(0, dp(48), 1f).apply {
                    marginEnd = dp(3)
                })
            }
            content.addView(row)
        }

        addPresetRow(
            listOf(
                "1/5" to (1 to 5),
                "1/4" to (1 to 4),
                "1/3" to (1 to 3),
                "1/2" to (1 to 2)
            )
        )
        addPresetRow(
            listOf(
                "2/3" to (2 to 3),
                "3/4" to (3 to 4),
                "最大" to null
            )
        )

        content.addView(TextView(this).apply {
            text = "输入 0 到系统最高音量等级，数值会自动应用。键盘打开时等待 2 秒；收起键盘后立即应用。比例按钮按系统最高等级计算，并四舍五入到整数。"
            textSize = 14f
            setPadding(0, dp(12), 0, 0)
        })
        content.addView(TextView(this).apply {
            text = "快速设置磁贴：从屏幕顶部向下滑动两次，点击编辑按钮，将“音量等级”添加到控制中心。"
            textSize = 14f
            setPadding(0, dp(16), 0, 0)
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

        content.viewTreeObserver.addOnGlobalLayoutListener(object : ViewTreeObserver.OnGlobalLayoutListener {
            override fun onGlobalLayout() {
                val visibleFrame = android.graphics.Rect()
                content.getWindowVisibleDisplayFrame(visibleFrame)
                val totalHeight = content.rootView.height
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

    override fun onResume() {
        super.onResume()
        if (::audio.isInitialized && ::volumeInput.isInitialized) {
            handler.removeCallbacks(applyRunnable)
            val actual = currentVolume()
            lastLegalValue = actual
            setInputValue(actual)
            refreshVolumeDisplay()
        }
    }

    override fun onDestroy() {
        handler.removeCallbacks(applyRunnable)
        super.onDestroy()
    }

    private fun currentVolume(): Int =
        audio.getStreamVolume(AudioManager.STREAM_MUSIC)

    private fun maximumVolume(): Int =
        audio.getStreamMaxVolume(AudioManager.STREAM_MUSIC)

    private fun refreshVolumeDisplay() {
        if (!::volumeStatus.isInitialized) return
        volumeStatus.text = "当前音量：${currentVolume()}\n最大音量：${maximumVolume()}"
    }

    private fun changeVolume(delta: Int) {
        setVolume((currentVolume() + delta).coerceIn(0, maximumVolume()))
    }

    private fun setVolume(value: Int) {
        val safeValue = value.coerceIn(0, maximumVolume())
        audio.setStreamVolume(AudioManager.STREAM_MUSIC, safeValue, 0)
        setInputValue(safeValue)
        refreshVolumeDisplay()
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
        refreshVolumeDisplay()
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
