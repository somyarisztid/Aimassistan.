package hu.aimassistant.pro

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.view.Gravity
import android.view.View
import android.widget.Button
import android.widget.LinearLayout
import android.widget.SeekBar
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.camera.core.CameraSelector
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.core.content.ContextCompat
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

class MainActivity : AppCompatActivity() {
    private lateinit var previewView: PreviewView
    private lateinit var aimOverlay: AimOverlay
    private lateinit var cameraExecutor: ExecutorService
    private lateinit var status: TextView

    private val permissionLauncher = registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (granted) startCamera() else status.text = "A kamerahasználat engedélyezése szükséges a Beállításokban."
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        cameraExecutor = Executors.newSingleThreadExecutor()
        buildUi()
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED) startCamera()
        else permissionLauncher.launch(Manifest.permission.CAMERA)
    }

    private fun buildUi() {
        val root = LinearLayout(this).apply { orientation = LinearLayout.VERTICAL; setPadding(18, 18, 18, 12); setBackgroundColor(0xFF0C1713.toInt()) }
        val title = TextView(this).apply { text = "🎱 8 Ball Pool Aim Assistant PRO"; textSize = 21f; setTextColor(0xFFF3F7F4.toInt()); gravity = Gravity.CENTER_VERTICAL; setPadding(0, 4, 0, 12) }
        root.addView(title)
        val subtitle = TextView(this).apply { text = "Kamerás gyakorló-segéd"; textSize = 13f; setTextColor(0xFFA9B9B0.toInt()) }
        root.addView(subtitle)
        val frame = android.widget.FrameLayout(this).apply { setBackgroundColor(0xFF050907.toInt()) }
        previewView = PreviewView(this).apply { scaleType = PreviewView.ScaleType.FILL_CENTER }
        aimOverlay = AimOverlay(this)
        frame.addView(previewView, android.widget.FrameLayout.LayoutParams(-1, -1))
        frame.addView(aimOverlay, android.widget.FrameLayout.LayoutParams(-1, -1))
        root.addView(frame, LinearLayout.LayoutParams(-1, 0, 1f).apply { topMargin = 14; bottomMargin = 12 })
        status = TextView(this).apply { text = "Kamera indítása…"; textSize = 13f; setTextColor(0xFFA9B9B0.toInt()); setPadding(0, 4, 0, 10) }
        root.addView(status)
        addSlider(root, "Célzási szög", -45, 45, 0) { aimOverlay.angle = it.toFloat(); aimOverlay.invalidate() }
        addSlider(root, "Lövés erőssége", 10, 100, 60) { aimOverlay.power = it / 100f; aimOverlay.invalidate() }
        val info = TextView(this).apply {
            text = "Ez az első natív prototípus: élő kameraképet és állítható célzóvonalat mutat. A golyók automatikus felismerése még nincs beépítve. Nem vezérli és nem módosítja a 8 Ball Pool játékot."
            textSize = 12f; setTextColor(0xFFA9B9B0.toInt()); setPadding(0, 12, 0, 0)
        }
        root.addView(info)
        setContentView(root)
    }

    private fun addSlider(root: LinearLayout, label: String, min: Int, max: Int, initial: Int, onValue: (Int) -> Unit) {
        val text = TextView(this).apply { setTextColor(0xFFF3F7F4.toInt()); textSize = 15f; setPadding(0, 8, 0, 0); this.text = "$label: $initial" }
        root.addView(text)
        val bar = SeekBar(this).apply { this.max = max - min; progress = initial - min; progressTintList = android.content.res.ColorStateList.valueOf(0xFFD8F36A.toInt()); thumbTintList = progressTintList }
        bar.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) { val value = progress + min; text.text = "$label: $value${if (label.contains("erőssége")) "%" else "°"}"; onValue(value) }
            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        })
        root.addView(bar)
    }

    private fun startCamera() {
        val future = ProcessCameraProvider.getInstance(this)
        future.addListener({
            try {
                val provider = future.get()
                val preview = Preview.Builder().build().also { it.setSurfaceProvider(previewView.surfaceProvider) }
                provider.unbindAll()
                provider.bindToLifecycle(this, CameraSelector.DEFAULT_BACK_CAMERA, preview)
                status.text = "A kamera működik. Irányítsd egy biliárdasztalra vagy gyakorlóképre."
            } catch (e: Exception) { status.text = "Nem sikerült elindítani a kamerát: ${e.localizedMessage}" }
        }, ContextCompat.getMainExecutor(this))
    }

    override fun onDestroy() { super.onDestroy(); cameraExecutor.shutdown() }
}
