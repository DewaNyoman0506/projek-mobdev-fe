package com.leksin.app.data.mapper

import androidx.annotation.DrawableRes
import com.leksin.app.R

object GameImageMapper {

    private val imageResources = mapOf(
        "apel" to R.drawable.apel,
        "buku" to R.drawable.buku,
        "cumi" to R.drawable.cumi,
        "domba" to R.drawable.domba
    )

    @DrawableRes
    fun getImageResource(imageName: String?): Int {
        return imageResources[imageName] ?: R.drawable.unknowncat
    }

    fun isSupported(imageName: String): Boolean {
        return imageName in imageResources
    }
}