package de.bodemann.python.hsm

import android.content.Context

abstract class Hsm(
    open val context: Context
) {
    abstract fun encrypt(message: String): String
    abstract fun decrypt(message: String): String
}
