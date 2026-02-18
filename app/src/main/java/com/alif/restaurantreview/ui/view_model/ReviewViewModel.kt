package com.alif.restaurantreview.ui.view_model

import android.util.Log
import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.alif.restaurantreview.data.response.CustomerReviewsItem
import com.alif.restaurantreview.data.response.PostReviewResponse
import com.alif.restaurantreview.data.response.Restaurant
import com.alif.restaurantreview.data.response.RestaurantResponse
import com.alif.restaurantreview.data.retrofit.ApiConfig
import com.alif.restaurantreview.utils.Event
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class ReviewViewModel() : ViewModel() {

    private val _restaurant = MutableLiveData<Restaurant>()
    val restaurant: LiveData<Restaurant> = _restaurant

    private val _reviews = MutableLiveData<List<CustomerReviewsItem>>()
    val reviews: LiveData<List<CustomerReviewsItem>> = _reviews

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    private val _idRestaurant: MutableLiveData<String> = MutableLiveData<String>()
    val idRestaurant: LiveData<String> = _idRestaurant

    private val _snackbartext = MutableLiveData<Event<String>>()
    val snackbarText: LiveData<Event<String>> = _snackbartext

    companion object {
        private const val TAG = "ReviewViewModel"
    }

    fun setIdRestaurant(idRestaurant: String) {
        if (idRestaurant == _idRestaurant.value && _restaurant.value != null) {
            return
        }

        _idRestaurant.value = idRestaurant
        findRestaurant(this.idRestaurant.value!!)
    }

    private fun findRestaurant(idRestaurant: String) {
        _isLoading.value = true

        val client = ApiConfig.getApiService().getRestaurant(idRestaurant)
        client.enqueue(object : Callback<RestaurantResponse> {
            override fun onResponse(
                call: Call<RestaurantResponse>,
                response: Response<RestaurantResponse>
            ) {
                // Running when the request is successful
                _isLoading.value = false
                if (response.isSuccessful) {
                    val responseBody = response.body()

                    if (responseBody != null) {
                        _restaurant.value = responseBody.restaurant
                        _reviews.value = responseBody.restaurant.customerReviews
                    }
                } else {
                    Log.e(TAG, "onFailure: ${response.message()}")
                }
            }

            override fun onFailure(call: Call<RestaurantResponse>, t: Throwable) {
                // Running when the request failed
                _isLoading.value = false
                Log.e(TAG, "onFailure: ${t.message}")
            }
        })
    }

    fun createNewReview(reviewMessage: String, idRestaurant: String) {
        _isLoading.value = true

        val client = ApiConfig.getApiService().postNewReview(idRestaurant, "Alif", reviewMessage)
        client.enqueue(object : Callback<PostReviewResponse>  {
            override fun onResponse(
                call: Call<PostReviewResponse>,
                response: Response<PostReviewResponse>
            ) {
                // Running when the request is successful
                _isLoading.value = false
                val responseBody = response.body()

                if (response.isSuccessful && responseBody != null) {
                    _reviews.value = responseBody.customerReviews
                    _snackbartext.value = Event(responseBody.message)
                } else {
                    Log.e(TAG, "onFailure: ${response.message()}")
                }
            }

            override fun onFailure(call: Call<PostReviewResponse>, t: Throwable) {
                // Running when the request failed
                _isLoading.value = false
                Log.e(TAG, "onFailure: ${t.message}")
            }
        })
    }
}