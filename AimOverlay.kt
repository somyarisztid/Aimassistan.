package hu.aimassistant.pro

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.util.AttributeSet
import android.view.View
import kotlin.math.cos
import kotlin.math.sin

class AimOverlay @JvmOverloads constructor(context: Context, attrs: AttributeSet? = null) : View(context, attrs) {
    var angle: Float = 0f
    var power: Float = 0.6f
    private val line = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.rgb(249, 240, 92); strokeWidth = 5f; style = Paint.Style.STROKE; pathEffect = android.graphics.DashPathEffect(floatArrayOf(14f, 10f), 0f) }
    private val ball = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE; style = Paint.Style.FILL }
    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)
        val cx = width * .5f; val cy = height * .72f
        val length = height * (.25f + power * .35f)
        val radians = Math.toRadians(angle.toDouble())
        val ex = cx + sin(radians).toFloat() * length
        val ey = cy - cos(radians).toFloat() * length
        canvas.drawLine(cx, cy, ex, ey, line)
        canvas.drawCircle(cx, cy, 11f, ball)
    }
}
