package com.alif.restaurantreview.data.response

import com.google.gson.annotations.SerializedName

data class RestaurantShape(
    @field: SerializedName("id")
    val id: String,

    @field: SerializedName("name")
    val name: String,

    @field: SerializedName("description")
    val description: String,

    @field:SerializedName("pictureId")
    val pictureId: String,

    @field:SerializedName("city")
    val city: String,

    @field:SerializedName("rating")
    val rating: Double
)

data class RestaurantListResponse(
    @field:SerializedName("error")
    val error: Boolean,

    @field:SerializedName("message")
    val message: String,

    @field:SerializedName("count")
    val count: Int,

    @field:SerializedName("restaurants")
    val restaurants: List<RestaurantShape>
)