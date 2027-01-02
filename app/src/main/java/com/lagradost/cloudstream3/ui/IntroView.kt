package com.lagradost.cloudstream3.ui

import android.annotation.SuppressLint
import android.app.Activity
import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RadialGradient
import android.graphics.Shader
import android.graphics.Typeface
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.MediaPlayer
import android.os.SystemClock
import android.view.KeyEvent
import android.view.MotionEvent
import android.view.View
import android.view.ViewGroup
import androidx.core.content.getSystemService
import androidx.core.content.res.ResourcesCompat
import androidx.core.graphics.withSave
import androidx.core.graphics.withTranslation
import androidx.preference.PreferenceManager
import com.lagradost.cloudstream3.R
import com.lagradost.cloudstream3.mvvm.logError
import com.lagradost.cloudstream3.ui.settings.Globals.PHONE
import com.lagradost.cloudstream3.ui.settings.Globals.isLayout

/**
 * The animated logo with sound, shown above the homepage when the app is started.
 * The homepage loads below it, and any button or a touch skips it.
 */
@SuppressLint("ViewConstructor")
class IntroView(context: Context, private val withSound: Boolean) : View(context) {
    private val logoFont: Typeface =
        ResourcesCompat.getFont(context, R.font.productsans_black) ?: Typeface.DEFAULT_BOLD
    private val textFont: Typeface =
        ResourcesCompat.getFont(context, R.font.productsans_regular) ?: Typeface.DEFAULT

    private val logoPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { typeface = logoFont }
    private val creditPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        typeface = textFont
        textAlign = Paint.Align.CENTER
        letterSpacing = 0.2f
    }
    private val beamPaint = Paint()
    private val glowPaint = Paint()
    private val letterX = FloatArray(LOGO.length)
    private var logoWidth = 0f

    private var player: MediaPlayer? = null
    private var startedAt = 0L
    private var isFinished = false

    init {
        contentDescription = "$LOGO $CREDIT"
        if (withSound) try {
            val audioManager = context.getSystemService<AudioManager>()
            player = MediaPlayer.create(
                context,
                R.raw.intro,
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_MOVIE)
                    .build(),
                audioManager?.generateAudioSessionId() ?: 0
            )
        } catch (t: Throwable) {
            logError(t) // The animation also works without the sound
        }
    }

    override fun onSizeChanged(w: Int, h: Int, oldw: Int, oldh: Int) {
        super.onSizeChanged(w, h, oldw, oldh)
        if (w <= 0 || h <= 0) return
        logoPaint.textSize = 100f
        logoPaint.textSize = minOf(100f * w * 0.66f / logoPaint.measureText(LOGO), h * 0.3f)
        creditPaint.textSize = logoPaint.textSize * 0.24f

        LOGO.indices.forEach { letterX[it] = logoPaint.measureText(LOGO, 0, it) }
        logoWidth = logoPaint.measureText(LOGO)
        beamPaint.shader = LinearGradient(
            0f, 0f, 0f, h.toFloat(),
            intArrayOf(Color.TRANSPARENT, BEAM, Color.WHITE, BEAM, Color.TRANSPARENT),
            floatArrayOf(0f, 0.3f, 0.5f, 0.7f, 1f),
            Shader.TileMode.CLAMP
        )
        glowPaint.shader = RadialGradient(
            w / 2f, h / 2f, w * 0.5f, GLOW, Color.TRANSPARENT, Shader.TileMode.CLAMP
        )
    }

    override fun onDraw(canvas: Canvas) {
        if (isFinished) return
        // The app is still starting, so count from when it is visible to stay in sync with the sound
        if (startedAt == 0L) {
            startedAt = SystemClock.uptimeMillis()
            startSound()
        }
        val time = SystemClock.uptimeMillis() - startedAt
        drawFrame(canvas, time)
        if (time >= DURATION_MS) post(::finish) else postInvalidateOnAnimation()
    }

    private fun startSound() {
        try {
            player?.start()
        } catch (t: Throwable) {
            logError(t)
        }
    }

    private fun drawFrame(canvas: Canvas, time: Long) {
        // 1 until the end, where the homepage shows through
        val visible = 1f - progress(time, DURATION_MS - FADE_MS, FADE_MS)
        canvas.drawColor(Color.argb((visible * 255).toInt(), 0, 0, 0))

        glowPaint.alpha = (progress(time, 600, 1400) * visible * 255).toInt()
        canvas.drawPaint(glowPaint)

        // Slowly moves closer, then flies towards the user
        val scale = 0.94f + 0.06f * progress(time, 0, DURATION_MS) + 0.5f * (1f - visible)
        canvas.withSave {
            scale(scale, scale, width / 2f, height / 2f)
            translate((width - logoWidth) / 2f, height / 2f + logoPaint.textSize * 0.25f)
            LOGO.indices.forEach { drawLetter(this, it, time, visible) }
        }

        val credit = progress(time, CREDIT_MS, 900)
        creditPaint.color = Color.WHITE
        creditPaint.alpha = (credit * visible * 220).toInt()
        canvas.drawText(
            CREDIT, width / 2f,
            height / 2f + logoPaint.textSize * (0.85f + 0.1f * (1f - credit)), creditPaint
        )
    }

    private fun drawLetter(canvas: Canvas, index: Int, time: Long, visible: Float) {
        val char = LOGO[index]
        if (char == ' ') return
        val start = index * LETTER_MS
        val shown = progress(time, start, 450)
        if (shown <= 0f) return

        // A beam of light that becomes the letter
        val beam = 1f - progress(time, start, 700)
        if (beam > 0f) {
            val center = letterX[index] + logoPaint.measureText(LOGO, index, index + 1) / 2f
            val half = logoPaint.textSize * 0.22f * beam * beam
            canvas.withTranslation(y = -(height / 2f + logoPaint.textSize * 0.25f)) {
                beamPaint.alpha = (beam * visible * 255).toInt()
                drawRect(center - half, 0f, center + half, height.toFloat(), beamPaint)
            }
        }
        logoPaint.color = if (index < BRAND_LENGTH) RED else Color.WHITE
        logoPaint.alpha = (shown * visible * 255).toInt()
        canvas.drawText(
            LOGO, index, index + 1,
            letterX[index], logoPaint.textSize * 0.2f * (1f - shown), logoPaint
        )
    }

    /** From 0 to 1, slowing down at the end */
    private fun progress(time: Long, start: Long, duration: Long): Float {
        val linear = ((time - start).toFloat() / duration).coerceIn(0f, 1f)
        return 1f - (1f - linear) * (1f - linear)
    }

    /** Also used to skip it */
    fun finish() {
        if (isFinished) return
        isFinished = true
        releaseSound()
        (parent as? ViewGroup)?.removeView(this)
    }

    private fun releaseSound() {
        player?.release()
        player = null
    }

    @SuppressLint("ClickableViewAccessibility")
    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (event.action == MotionEvent.ACTION_UP) finish()
        return true // Nothing below it should be pressed
    }

    override fun onDetachedFromWindow() {
        super.onDetachedFromWindow()
        isFinished = true
        releaseSound()
    }

    companion object {
        private const val LOGO = "DE FLIX GPR"
        private const val BRAND_LENGTH = 7
        private const val CREDIT = "by PVUL"

        const val DURATION_MS = 7000L
        private const val FADE_MS = 600L
        private const val LETTER_MS = 110L
        private const val CREDIT_MS = 1500L

        private const val RED = 0xFFE50914.toInt()
        private const val BEAM = 0xFFFF2A2A.toInt()
        private const val GLOW = 0x55B00010

        /** Only when opened from the launcher, and not when opened with a link or recreated */
        fun shouldShow(activity: Activity, isRecreated: Boolean): Boolean =
            !isRecreated && activity.intent?.action == Intent.ACTION_MAIN &&
                    PreferenceManager.getDefaultSharedPreferences(activity)
                        .getBoolean(activity.getString(R.string.show_intro_key), true)

        fun show(activity: Activity): IntroView? = try {
            val ringer = activity.getSystemService<AudioManager>()?.ringerMode
            // Do not whisper out of a silenced phone
            val withSound = !isLayout(PHONE) || ringer == AudioManager.RINGER_MODE_NORMAL
            IntroView(activity, withSound).also {
                (activity.window.decorView as ViewGroup).addView(
                    it, ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT
                )
            }
        } catch (t: Throwable) {
            logError(t) // Never stop the app from starting
            null
        }

        /** Volume buttons should still work */
        fun isSkipKey(event: KeyEvent): Boolean = when (event.keyCode) {
            KeyEvent.KEYCODE_VOLUME_UP,
            KeyEvent.KEYCODE_VOLUME_DOWN,
            KeyEvent.KEYCODE_VOLUME_MUTE -> false

            else -> true
        }
    }
}
