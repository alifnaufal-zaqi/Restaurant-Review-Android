package com.alif.restaurantreview.ui.view_model

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.alif.restaurantreview.data.response.RestaurantListResponse
import com.alif.restaurantreview.data.response.RestaurantShape
import com.alif.restaurantreview.data.retrofit.ApiConfig
import com.alif.restaurantreview.utils.Event
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class RestaurantViewModel : ViewModel() {

    private val _restaurants = MutableLiveData<List<RestaurantShape>>()
    val restaurants: LiveData<List<RestaurantShape>> = _restaurants

    private val _isLoading = MutableLiveData<Boolean>()
    val isLoading: LiveData<Boolean> = _isLoading

    private val _responseMessage = MutableLiveData<Event<String>>()
    val responseMessage: LiveData<Event<String>> = _responseMessage

    init {
        getRestaurantList()
    }

    private fun getRestaurantList() {
        _isLoading.value = true
        val client = ApiConfig.getApiService().getRestaurantList()

        client.enqueue(object : Callback<RestaurantListResponse> {
            override fun onResponse(
                call: Call<RestaurantListResponse>,
                response: Response<RestaurantListResponse>
            ) {
                _isLoading.value = false
                if (response.isSuccessful) {
                    val responseBody = response.body()

                    if (responseBody != null) {
                        _restaurants.value = responseBody.restaurants
                    }

                    _responseMessage.value = Event("Data success loaded")
                }
            }

            override fun onFailure(call: Call<RestaurantListResponse>, t: Throwable) {
                _isLoading.value = false
                _responseMessage.value = Event("Error ${t.message}")
            }
        })
    }
}