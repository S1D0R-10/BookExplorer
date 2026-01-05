package com.example.bookexplorer.data.api

import com.example.bookexplorer.data.model.BookDetail
import com.example.bookexplorer.data.model.BooksResponse
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface OpenLibraryApi {

    @GET("subjects/fiction.json")
    suspend fun getFictionBooks(
        @Query("limit") limit: Int = 20
    ): BooksResponse

    @GET("works/{id}.json")
    suspend fun getBookDetail(
        @Path("id") id: String
    ): BookDetail
}

