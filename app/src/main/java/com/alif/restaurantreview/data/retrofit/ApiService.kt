package com.alif.restaurantreview.data.retrofit

import com.alif.restaurantreview.data.response.*
import retrofit2.Call
import retrofit2.http.*

interface ApiService {
    @GET("detail/{id}")
    fun getRestaurant(
        @Path("id") id: String
    ) : Call<RestaurantResponse>

    @FormUrlEncoded
    @POST("review")
    fun postNewReview(
        @Field("id") id: String,
        @Field("name") name: String,
        @Field("review") review: String
    ) : Call<PostReviewResponse>

    @GET("list")
    fun getRestaurantList() : Call<RestaurantListResponse>
}