@file:OptIn(ExperimentalUnsignedTypes::class)

package de.bodemann.python.hsm

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import com.chaquo.python.PyObject
import com.chaquo.python.Python
import com.chaquo.python.android.AndroidPlatform
import java.io.File

class DirectHsm(
    context: Context
) : Hsm(context) {
    private var python: Python? = null
    private var hsm: PyObject? = null

    private var isSetup: Boolean = false
    private fun setup() {
        if (!isSetup) {
            if (python == null) {
                Python.start(AndroidPlatform(context))
                python = Python.getInstance()
            }

            python?.let { py ->
                val hsmClass = py.getModule("PyHsm")
                hsm = hsmClass.callAttr("PyHsm")
                hsm?.callAttr("connect", "http://10.0.2.2:12345")
                hsm?.callAttr("locate_key", 1337)

                isSetup = hsm != null
            }
        }

        if (python == null || hsm == null) {
            throw IllegalStateException("python or the hsm could not be setup.")
        }
    }

    override fun encrypt(message: String): String {
        setup()
        val result = hsm?.callAttr("encrypt", message.toByteArray())

        val stringResult = result?.callAttr("hex")
        return stringResult.toString()
    }

    override fun decrypt(message: String): String {
        setup()
        val bytes = message.hexToByteArray()
        val result = hsm?.callAttr("decrypt", bytes)

        val stringResult = result?.callAttr("decode").toString()
        return stringResult
    }

    fun matplot(): Bitmap? {
        setup()

        return python?.let { py ->
            val plotter = py.getModule("Plotter")
            val path = plotter.callAttr("plot")?.toString()

            BitmapFactory.decodeFile(path)
        }
    }
}
