package com.mydv.bsitest.data.remote

import com.mydv.bsitest.data.model.Post

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET

interface PostsApi {
    @GET("posts")
    suspend fun getPosts(): List<Post>

    companion object {
        val instance: PostsApi by lazy {
            Retrofit.Builder()
                .baseUrl("https://jsonplaceholder.typicode.com/")
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(PostsApi::class.java)
        }
    }
}
