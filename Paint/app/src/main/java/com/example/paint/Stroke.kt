package com.example.paint

import android.graphics.Path

data class Stroke(
    val path: Path,
    val color: Int,
    val width: Float
)
