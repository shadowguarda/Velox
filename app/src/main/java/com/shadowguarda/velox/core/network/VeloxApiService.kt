package com.shadowguarda.velox.core.network

import com.shadowguarda.velox.core.model.CatalogPageResponse
import com.shadowguarda.velox.core.model.MediaItem
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface VeloxApiService {
    @GET("catalog")
    suspend fun getCatalog(
        @Query("page") page: Int = 1,
        @Query("genre") genre: String? = null,
        @Query("sort") sort: String? = null
    ): CatalogPageResponse

    @GET("catalog/{id}")
    suspend fun getMediaDetail(
        @Path("id") id: String
    ): MediaItem

    @GET("search")
    suspend fun search(
        @Query("q") query: String
    ): CatalogPageResponse
}
