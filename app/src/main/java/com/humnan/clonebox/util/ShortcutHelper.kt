package com.humnan.clonebox.util

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.drawable.BitmapDrawable
import android.graphics.drawable.Drawable
import androidx.core.content.pm.ShortcutInfoCompat
import androidx.core.content.pm.ShortcutManagerCompat
import androidx.core.graphics.drawable.IconCompat
import com.humnan.clonebox.R
import com.humnan.clonebox.data.model.ClonedApp
import com.humnan.clonebox.ui.launcher.CloneLaunchActivity

object ShortcutHelper {

    fun pinCloneShortcut(context: Context, clone: ClonedApp): Result<String> {
        if (!ShortcutManagerCompat.isRequestPinShortcutSupported(context)) {
            return Result.failure(
                IllegalStateException(
                    "Pinned shortcuts are not supported by your current launcher (or require Android 8.0+)."
                )
            )
        }

        val launchIntent = Intent(context, CloneLaunchActivity::class.java).apply {
            action = Intent.ACTION_VIEW
            putExtra(CloneLaunchActivity.EXTRA_CLONE_ID, clone.id)
            putExtra(CloneLaunchActivity.EXTRA_PACKAGE_NAME, clone.packageName)
            putExtra(CloneLaunchActivity.EXTRA_USER_ID, clone.virtualUserId)
            putExtra(CloneLaunchActivity.EXTRA_CLONE_LABEL, clone.cloneLabel)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP)
        }

        val iconCompat = clone.icon?.let { drawable ->
            IconCompat.createWithBitmap(drawable.toBitmap())
        } ?: IconCompat.createWithResource(context, R.mipmap.ic_launcher)

        val shortcutInfo = ShortcutInfoCompat.Builder(
            context,
            "clone_${clone.packageName}_${clone.virtualUserId}"
        )
            .setShortLabel(clone.cloneLabel.take(25))
            .setLongLabel(clone.cloneLabel)
            .setIcon(iconCompat)
            .setIntent(launchIntent)
            .build()

        val requested = ShortcutManagerCompat.requestPinShortcut(context, shortcutInfo, null)
        return if (requested) {
            Result.success("Shortcut requested for ${clone.cloneLabel}.")
        } else {
            Result.failure(IllegalStateException("Launcher declined the pin shortcut request."))
        }
    }

    private fun Drawable.toBitmap(): Bitmap {
        if (this is BitmapDrawable && bitmap != null) {
            return bitmap
        }
        val width = intrinsicWidth.takeIf { it > 0 } ?: 128
        val height = intrinsicHeight.takeIf { it > 0 } ?: 128
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)
        setBounds(0, 0, canvas.width, canvas.height)
        draw(canvas)
        return bitmap
    }
}
