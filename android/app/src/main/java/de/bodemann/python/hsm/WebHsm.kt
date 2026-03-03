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
    private val service: PythonService =
        Retrofit
            .Builder()
            .baseUrl("http://localhost:49374")
            .addConverterFactory(
                Json.asConverterFactory(
                    "application/json".toMediaType(),
                ),
            ).build()
            .create(PythonService::class.java)


    override fun encrypt(message: String): String = runBlocking {
        val encrypt = service
            .encrypt(message)
        encrypt
            .removeSurrounding("\"")
    }

    override fun decrypt(message: String): String = runBlocking {
        service
            .decrypt(message)
            .removeSurrounding("\"")
    }
}
