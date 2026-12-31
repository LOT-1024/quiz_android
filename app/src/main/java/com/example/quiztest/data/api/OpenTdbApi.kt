package com.example.quiztest.data.api

import com.example.quiztest.data.model.CategoryListResponse
import com.example.quiztest.data.model.OpenTdbResponse
import retrofit2.http.GET
import retrofit2.http.Query

interface OpenTdbApi {
    @GET("api_category.php")
    suspend fun getCategories(): CategoryListResponse

    @GET("api.php")
    suspend fun getQuestions(
        @Query("amount") amount: Int,
        @Query("category") categoryId: Int? = null,
        @Query("difficulty") difficulty: String? = null,
        @Query("type") type: String = "multiple"
    ): OpenTdbResponse
}
