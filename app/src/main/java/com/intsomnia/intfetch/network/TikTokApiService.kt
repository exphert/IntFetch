package com.intsomnia.intfetch.network

import com.intsomnia.intfetch.model.TikTokApiResponse
import retrofit2.http.GET
import retrofit2.http.Query

interface TikTokApiService {
    @GET("api/d/tiktok/v2")
    suspend fun fetchVideoDetails(@Query("url") url: String): TikTokApiResponse
}
