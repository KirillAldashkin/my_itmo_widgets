package ru.nukleer.itmo.widgetapp

import okhttp3.OkHttpClient

fun newHttpClient(): OkHttpClient = OkHttpClient.Builder().addInterceptor {
    val request = it.request().newBuilder()
        .header("User-Agent", "my_itmo_widgets/${BuildConfig.VERSION_NAME} (Android; https://github.com/KirillAldashkin/my_itmo_widgets)")
        .build()
    return@addInterceptor it.proceed(request)
}.build()
