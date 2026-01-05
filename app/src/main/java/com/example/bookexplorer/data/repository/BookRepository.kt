package com.example.bookexplorer.data.repository

import com.example.bookexplorer.data.api.OpenLibraryApi
import com.example.bookexplorer.data.model.BookDetail
import com.example.bookexplorer.data.model.BookItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class BookRepository(private val api: OpenLibraryApi) {

    suspend fun getFictionBooks(): Result<List<BookItem>> {
        return withContext(Dispatchers.IO) {
            try {
                val response = api.getFictionBooks(limit = 20)
                Result.success(response.works)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }

    suspend fun getBookDetail(workId: String): Result<BookDetail> {
        return withContext(Dispatchers.IO) {
            try {
                val response = api.getBookDetail(workId)
                Result.success(response)
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }
}

