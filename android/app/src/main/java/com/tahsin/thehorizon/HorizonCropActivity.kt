package com.tahsin.thehorizon

import android.app.Activity
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.os.Bundle
import android.view.Gravity
import android.view.ViewGroup
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.ComponentActivity
import androidx.core.content.ContextCompat
import com.canhub.cropper.CropImageView
import java.io.File
import java.io.FileOutputStream

/**
 * In-app crop screen. Uses CropImageView directly instead of launching the
 * deprecated CropImageActivity/contract, which previously caused device crashes.
 */
class HorizonCropActivity : ComponentActivity() {
    private lateinit var cropView: CropImageView
    private var isFinishingCrop = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        val sourceUri = intent.getParcelableExtra<Uri>(EXTRA_SOURCE_URI)
        val target = intent.getStringExtra(EXTRA_TARGET) ?: TARGET_AVATAR
        if (sourceUri == null || (target != TARGET_AVATAR && target != TARGET_COVER)) {
            setResult(Activity.RESULT_CANCELED)
            finish()
            return
        }

        window.statusBarColor = android.graphics.Color.rgb(12, 8, 22)
        window.navigationBarColor = android.graphics.Color.rgb(12, 8, 22)

        val root = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setBackgroundColor(android.graphics.Color.rgb(12, 8, 22))
            setPadding(dp(16), dp(18), dp(16), dp(16))
        }

        val title = TextView(this).apply {
            text = if (target == TARGET_AVATAR) "Crop profile photo" else "Crop cover photo"
            setTextColor(android.graphics.Color.WHITE)
            textSize = 20f
            gravity = Gravity.CENTER_VERTICAL
            setPadding(0, 0, 0, dp(12))
        }
        root.addView(title, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT
        ))

        cropView = CropImageView(this).apply {
            setBackgroundColor(android.graphics.Color.rgb(18, 13, 31))
            setGuidelines(CropImageView.Guidelines.ON)
            setFixedAspectRatio(true)
            if (target == TARGET_AVATAR) {
                setCropShape(CropImageView.CropShape.OVAL)
                setAspectRatio(1, 1)
            } else {
                setCropShape(CropImageView.CropShape.RECTANGLE)
                setAspectRatio(16, 9)
            }
        }
        root.addView(cropView, LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f
        ))

        val actions = LinearLayout(this).apply {
            orientation = LinearLayout.HORIZONTAL
            gravity = Gravity.CENTER
            setPadding(0, dp(14), 0, 0)
        }

        val cancel = Button(this).apply {
            text = "Cancel"
            setOnClickListener {
                setResult(Activity.RESULT_CANCELED)
                finish()
            }
        }
        actions.addView(cancel, LinearLayout.LayoutParams(0, dp(50), 1f).apply {
            marginEnd = dp(8)
        })

        val usePhoto = Button(this).apply {
            text = "Use photo"
            setTextColor(android.graphics.Color.WHITE)
            backgroundTintList = ContextCompat.getColorStateList(this@HorizonCropActivity, android.R.color.holo_purple)
            setOnClickListener {
                if (isFinishingCrop) return@setOnClickListener
                isFinishingCrop = true
                isEnabled = false
                cropView.setOnCropImageCompleteListener { _, result ->
                    val bitmap = result.bitmap
                    if (result.isSuccessful && bitmap != null) {
                        try {
                            val output = File(cacheDir, "horizon_crop_${System.currentTimeMillis()}.jpg")
                            FileOutputStream(output).use { stream ->
                                bitmap.compress(Bitmap.CompressFormat.JPEG, 92, stream)
                                stream.flush()
                            }
                            setResult(
                                Activity.RESULT_OK,
                                Intent().setData(Uri.fromFile(output))
                            )
                            finish()
                        } catch (_: Exception) {
                            isFinishingCrop = false
                            isEnabled = true
                            setResult(Activity.RESULT_CANCELED)
                            finish()
                        }
                    } else {
                        isFinishingCrop = false
                        isEnabled = true
                        setResult(Activity.RESULT_CANCELED)
                        finish()
                    }
                }
                cropView.croppedImageAsync(\n                    saveCompressFormat = Bitmap.CompressFormat.JPEG,\n                    saveCompressQuality = 86,\n                    reqWidth = 1600,\n                    reqHeight = 1600,\n                    options = CropImageView.RequestSizeOptions.RESIZE_INSIDE\n                )
            }
        }
        actions.addView(usePhoto, LinearLayout.LayoutParams(0, dp(50), 1f).apply {
            marginStart = dp(8)
        })
        root.addView(actions)

        setContentView(root)
        usePhoto.isEnabled = false
        cropView.setOnSetImageUriCompleteListener { _, _, error ->
            if (error != null) {
                setResult(Activity.RESULT_CANCELED)
                finish()
            } else {
                usePhoto.isEnabled = true
            }
        }
        cropView.setImageUriAsync(sourceUri)
    }

    private fun dp(value: Int): Int = (value * resources.displayMetrics.density).toInt()

    companion object {
        const val EXTRA_SOURCE_URI = "horizon.crop.source_uri"
        const val EXTRA_TARGET = "horizon.crop.target"
        const val TARGET_AVATAR = "avatar"
        const val TARGET_COVER = "cover"
    }
}
