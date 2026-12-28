package com.kibork.gta6mobile

import android.app.Activity
import android.os.Bundle
import android.opengl.GLSurfaceView
import android.view.Gravity
import android.view.MotionEvent
import android.widget.FrameLayout
import android.widget.TextView
import android.graphics.Color
import android.graphics.Typeface
import android.view.View
import android.view.ViewGroup
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.LinearGradient
import android.graphics.Shader
import android.os.Handler
import android.os.Looper
import kotlin.math.sin

class MainActivity : Activity() {
    private lateinit var game: GameSurface
    private lateinit var root: FrameLayout
    private val handler = Handler(Looper.getMainLooper())
    private var splash: LoadingScreen? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.decorView.systemUiVisibility = (View.SYSTEM_UI_FLAG_FULLSCREEN or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY or View.SYSTEM_UI_FLAG_LAYOUT_STABLE or View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN)
        AppHolder.activity = this
        game = GameSurface()
        root = FrameLayout(this)
        root.addView(game)

        val title = TextView(this).apply {
            text = "VICE CITY STORIES  •  ANDROID PROTOTYPE"
            setTextColor(Color.WHITE); textSize = 14f; typeface = Typeface.DEFAULT_BOLD
            setPadding(22, 16, 22, 16); setShadowLayer(5f, 1f, 2f, Color.BLACK)
        }
        root.addView(title, FrameLayout.LayoutParams(-2, -2, Gravity.TOP or Gravity.START))
        val hint = TextView(this).apply {
            text = "TOUCH: LEFT = MOVE   •   RIGHT = CAMERA"
            setTextColor(Color.WHITE); textSize = 12f
            setPadding(18, 12, 18, 12); setBackgroundColor(0x55000000)
        }
        root.addView(hint, FrameLayout.LayoutParams(-2, -2, Gravity.BOTTOM or Gravity.CENTER_HORIZONTAL))

        // Intro/loading screen is shown first; tap anywhere to skip.
        splash = LoadingScreen(this) { closeSplash() }
        root.addView(splash, FrameLayout.LayoutParams(-1, -1))
        setContentView(root)
        handler.postDelayed({ closeSplash() }, 6500L)
    }

    private fun closeSplash() {
        val screen = splash ?: return
        splash = null
        screen.animate().alpha(0f).setDuration(450L).withEndAction {
            root.removeView(screen)
        }.start()
        handler.removeCallbacksAndMessages(null)
    }

    override fun onPause() { super.onPause(); game.onPause() }
    override fun onResume() { super.onResume(); if (::game.isInitialized) game.onResume() }
}

private class LoadingScreen(context: Activity, val onSkip: () -> Unit) : View(context) {
    private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val start = System.currentTimeMillis()
    private val handler = Handler(Looper.getMainLooper())
    private val tick = object : Runnable {
        override fun run() { invalidate(); handler.postDelayed(this, 32L) }
    }
    init {
        setLayerType(View.LAYER_TYPE_SOFTWARE, null)
        setOnClickListener { onSkip() }
        handler.post(tick)
    }
    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val w=width.toFloat(); val h=height.toFloat()
        paint.shader=LinearGradient(0f,0f,w,h, intArrayOf(0xFF171521.toInt(),0xFF29213D.toInt(),0xFF75466D.toInt()), null, Shader.TileMode.CLAMP)
        canvas.drawRect(0f,0f,w,h,paint); paint.shader=null
        // Soft horizon glow and a stylized neon star, matching the supplied intro's purple mood.
        paint.color=0x334FC6E8; paint.maskFilter=android.graphics.BlurMaskFilter(55f,android.graphics.BlurMaskFilter.Blur.NORMAL)
        canvas.drawCircle(w*0.27f,h*0.66f,w*0.12f,paint); paint.maskFilter=null
        val elapsed=(System.currentTimeMillis()-start)/1000f
        val pulse=(0.72f+0.28f*sin(elapsed*3.2f))
        val sx=w*0.28f; val sy=h*0.67f; val radius=h*0.075f
        paint.color=0x887D5BFF.toInt(); paint.strokeWidth=4f*pulse; paint.style=Paint.Style.STROKE
        canvas.drawLine(sx-radius,sy,sx+radius,sy,paint)
        canvas.drawLine(sx,sy-radius,sx,sy+radius,paint)
        canvas.drawLine(sx-radius*.7f,sy-radius*.7f,sx+radius*.7f,sy+radius*.7f,paint)
        canvas.drawLine(sx-radius*.7f,sy+radius*.7f,sx+radius*.7f,sy-radius*.7f,paint)
        paint.style=Paint.Style.FILL
        paint.color=Color.WHITE; paint.textAlign=Paint.Align.LEFT; paint.typeface=Typeface.create("sans-serif-condensed",Typeface.BOLD)
        paint.textSize=h*0.055f; paint.setShadowLayer(8f,0f,2f,0xAA000000.toInt())
        canvas.drawText("VICE CITY STORIES",w*0.07f,h*0.19f,paint)
        paint.clearShadowLayer(); paint.textSize=h*0.019f; paint.typeface=Typeface.create("sans-serif",Typeface.NORMAL)
        paint.color=0xFFDDD6E8.toInt()
        canvas.drawText("MOBILE EDITION",w*0.073f,h*0.235f,paint)
        paint.textSize=h*0.018f; paint.color=0xFFE9E3F2.toInt()
        canvas.drawText("LOADING",w*0.73f,h*0.82f,paint)
        val progress=((System.currentTimeMillis()-start)/6500f).coerceIn(0f,1f)
        val left=w*0.73f; val top=h*0.85f; val right=w*0.93f
        paint.color=0x55FFFFFF; canvas.drawRoundRect(left,top,right,top+7f,6f,6f,paint)
        paint.color=0xFFE6C6FF.toInt(); canvas.drawRoundRect(left,top,left+(right-left)*progress,top+7f,6f,6f,paint)
        paint.textSize=h*0.014f; paint.color=0xFFBDB5C8.toInt()
        canvas.drawText("TAP TO CONTINUE",w*0.73f,h*0.91f,paint)
    }
    override fun onDetachedFromWindow() { handler.removeCallbacks(tick); super.onDetachedFromWindow() }
}

private class GameSurface : GLSurfaceView {
    private val renderer: CityRenderer
    constructor() : super(AppHolder.activity) { renderer = CityRenderer(); setEGLContextClientVersion(2); setRenderer(renderer); renderMode = RENDERMODE_CONTINUOUSLY }
    override fun onTouchEvent(e: MotionEvent): Boolean {
        when (e.actionMasked) {
            MotionEvent.ACTION_DOWN, MotionEvent.ACTION_POINTER_DOWN -> renderer.touch(e.getX(e.actionIndex), e.getY(e.actionIndex), width, height, true)
            MotionEvent.ACTION_MOVE -> renderer.drag(e.x, e.y, width, height)
            MotionEvent.ACTION_UP, MotionEvent.ACTION_CANCEL -> renderer.touch(0f, 0f, width, height, false)
        }
        return true
    }
}

private object AppHolder { lateinit var activity: Activity }
