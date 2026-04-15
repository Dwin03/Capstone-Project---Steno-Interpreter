package com.example.myapp

import android.content.Context
import android.graphics.Bitmap
import android.graphics.drawable.BitmapDrawable
import androidx.core.content.ContextCompat

object BitmapUtils {
    fun getBitmapFromDrawable(context: Context, drawableId: Int): Bitmap {
        val drawable = ContextCompat.getDrawable(context, drawableId) as BitmapDrawable
        return drawable.bitmap
    }
}
