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

class MainActivity : Activity() {
    private lateinit var game: GameSurface
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        window.decorView.systemUiVisibility = (View.SYSTEM_UI_FLAG_FULLSCREEN or View.SYSTEM_UI_FLAG_HIDE_NAVIGATION or View.SYSTEM_UI_FLAG_IMMERSIVE_STICKY or View.SYSTEM_UI_FLAG_LAYOUT_STABLE or View.SYSTEM_UI_FLAG_LAYOUT_HIDE_NAVIGATION or View.SYSTEM_UI_FLAG_LAYOUT_FULLSCREEN)
        AppHolder.activity = this
        game = GameSurface()
        val root = FrameLayout(this)
        root.addView(game)
        val title = TextView(this).apply {
            text = "VICE CITY STORIES  •  ANDROID PROTOTYPE"
            setTextColor(Color.WHITE); textSize = 14f; typeface = Typeface.DEFAULT_BOLD
            setPadding(22, 16, 22, 16)
            setShadowLayer(5f, 1f, 2f, Color.BLACK)
        }
        root.addView(title, FrameLayout.LayoutParams(-2, -2, Gravity.TOP or Gravity.START))
        val hint = TextView(this).apply {
            text = "TOUCH: LEFT = MOVE   •   RIGHT = CAMERA"
            setTextColor(Color.WHITE); textSize = 12f
            setPadding(18, 12, 18, 12); setBackgroundColor(0x55000000)
        }
        root.addView(hint, FrameLayout.LayoutParams(-2, -2, Gravity.BOTTOM or Gravity.CENTER_HORIZONTAL))
        setContentView(root)
    }
    override fun onPause() { super.onPause(); game.onPause() }
    override fun onResume() { super.onResume(); game.onResume() }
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

