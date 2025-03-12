package com.puzzle.piece

import android.app.Application
import android.content.Context
import androidx.test.runner.AndroidJUnitRunner

class PieceTestRunner : AndroidJUnitRunner() {

    override fun newApplication(cl: ClassLoader?, name: String?, context: Context?): Application {
        return super.newApplication(cl, PieceApplication::class.java.name, context)
    }
}
