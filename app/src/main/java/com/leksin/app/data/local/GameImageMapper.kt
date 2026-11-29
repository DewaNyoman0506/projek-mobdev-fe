package com.leksin.app.data.local

import androidx.annotation.DrawableRes
import com.leksin.app.R

object GameImageMapper {
    @DrawableRes
    fun getImageResource(imageName: String?): Int {
        return when (imageName) {
            "apel" -> R.drawable.apel
            "buku" -> R.drawable.buku
            "cumi" -> R.drawable.cumi
            "domba" -> R.drawable.domba
            else -> R.drawable.apel
        }
    }
}