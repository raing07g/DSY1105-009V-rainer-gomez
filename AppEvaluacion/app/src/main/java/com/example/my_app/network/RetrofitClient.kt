package com.example.my_app.network

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {
    private const val BASE_URL_MICROSERVICIO = "http://localhost:8080/"
    private const val BASE_URL_EXTERNA = "https://mindicador.cl/"

    val solicitudesApi: SolicitudesApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL_MICROSERVICIO)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(SolicitudesApiService::class.java)
    }

    val externaApi: ExternaApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL_EXTERNA)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(ExternaApiService::class.java)
    }
}