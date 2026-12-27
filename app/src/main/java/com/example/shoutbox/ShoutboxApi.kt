package com.example.shoutbox

import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query

// Warstwa sieciowa – tak jak w konspekcie 8, tylko metoda zwraca LISTĘ,
// bo serwis odpowiada tablicą obiektów, a nie pojedynczym obiektem.
interface ShoutboxApi {

    @GET("shoutbox/messages")
    suspend fun getMessages(@Query("last") last: Int = 20): List<Message>
}

object RetrofitClient {

    private const val BASE_URL = "https://tgryl.pl/"

    private val json = Json { ignoreUnknownKeys = true }

    val api: ShoutboxApi by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()
            .create(ShoutboxApi::class.java)
    }
}