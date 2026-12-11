package com.example.paint

import androidx.lifecycle.ViewModel

class PaintViewModel : ViewModel() {
    val strokes = mutableListOf<Stroke>()
    var colorRes = R.color.paint_black
    var brushWidth = 12f
}