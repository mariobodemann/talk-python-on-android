package de.bodemann.python.hsm

import android.content.Context
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import retrofit2.http.Body
import retrofit2.http.POST

interface PythonService {
    @POST("/connect")
    suspend fun connect(
        @Body host: String
    ): String

    @POST("/select")
    suspend fun selectKey(
        @Body keyId: Int
    ): String

    @POST("/encrypt")
    suspend fun encrypt(
        @Body body: String
    ): String

    @POST("/decrypt")
    suspend fun decrypt(
        @Body body: String
    ): String
}

class WebHsm(
    context: Context
) : Hsm(context) {
    private lateinit var service: PythonService
    private var isSetup: Boolean = false

    private fun setup() {
        if (!isSetup) {
            service = Retrofit
                .Builder()
                .baseUrl("http://localhost:5000")
                .addConverterFactory(
                    Json.asConverterFactory(
                        "application/json".toMediaType(),
                    ),
                ).build()
                .create(PythonService::class.java)

            runBlocking {
                service.connect("http://localhost:12345")
                service.selectKey(1337)
                isSetup = true
            }
        }
    }

    override fun encrypt(message: String): String {
        setup()
        return runBlocking {
            service.encrypt(message).removeSurrounding("\"")
        }
    }

    override fun decrypt(message: String): String {
        setup()
        return runBlocking {
            service.decrypt(message).removeSurrounding("\"")
        }
    }
}
