package com.vinay.w10mobile.wallpaper

import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Shader
import android.os.Handler
import android.os.Looper
import android.service.wallpaper.WallpaperService
import android.view.SurfaceHolder
import kotlin.math.sin

class W10LiveWallpaperService : WallpaperService() {
    override fun onCreateEngine(): Engine = AnimatedEngine()

    private inner class AnimatedEngine : Engine() {
        private val handler = Handler(Looper.getMainLooper())
        private val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        private var frame = 0
        private var visible = false
        private val drawFrame = object : Runnable {
            override fun run() {
                if (!visible) return
                drawScene()
                handler.postDelayed(this, 50L)
            }
        }

        override fun onVisibilityChanged(visibleNow: Boolean) {
            visible = visibleNow
            handler.removeCallbacks(drawFrame)
            if (visible) handler.post(drawFrame)
        }

        override fun onSurfaceDestroyed(holder: SurfaceHolder) {
            visible = false
            handler.removeCallbacks(drawFrame)
            super.onSurfaceDestroyed(holder)
        }

        override fun onDestroy() {
            visible = false
            handler.removeCallbacks(drawFrame)
            super.onDestroy()
        }

        private fun drawScene() {
            val holder = surfaceHolder
            var canvas: Canvas? = null
            try {
                canvas = holder.lockCanvas()
                if (canvas != null) {
                    val w = canvas.width.toFloat()
                    val h = canvas.height.toFloat()
                    paint.shader = LinearGradient(
                        0f, 0f, w, h,
                        intArrayOf(Color.rgb(5, 24, 58), Color.rgb(10, 91, 145), Color.rgb(24, 18, 72)),
                        null, Shader.TileMode.CLAMP
                    )
                    canvas.drawRect(0f, 0f, w, h, paint)
                    paint.shader = null
                    for (i in 0 until 24) {
                        val x = ((i * 173f + frame * (0.35f + i % 3 * 0.12f)) % (w + 40f)) - 20f
                        val y = (i * 97f) % h
                        val pulse = (sin((frame + i * 19) / 18.0).toFloat() + 1f) * 0.5f
                        paint.color = Color.argb((70 + pulse * 150).toInt(), 170, 225, 255)
                        paint.style = Paint.Style.FILL
                        canvas.drawCircle(x, y, 1.2f + pulse * 2.2f, paint)
                    }
                    paint.color = Color.argb(34, 80, 190, 255)
                    canvas.drawCircle(w * (0.72f + sin(frame / 90.0).toFloat() * 0.08f), h * 0.38f, w * 0.28f, paint)
                    frame++
                }
            } catch (_: Exception) {
            } finally {
                if (canvas != null) {
                    try { holder.unlockCanvasAndPost(canvas) } catch (_: Exception) { }
                }
            }
        }
    }
}
