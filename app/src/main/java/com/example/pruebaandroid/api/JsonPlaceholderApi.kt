package com.example.pruebaandroid.api

import com.example.pruebaandroid.model.Post
import com.example.pruebaandroid.model.PostRequest
import com.example.pruebaandroid.model.User
import retrofit2.http.*

interface JsonPlaceholderApi {
    @GET("users")
    suspend fun getUsers(): List<User>

    @GET("posts")
    suspend fun getPostsByUserId(@Query("userId") userId: Int): List<Post>

    @POST("posts")
    suspend fun createPost(@Body post: PostRequest): Post

    @PUT("posts/{id}")
    suspend fun updatePost(@Path("id") postId: Int, @Body post: PostRequest): Post

    @DELETE("posts/{id}")
    suspend fun deletePost(@Path("id") postId: Int)
}

