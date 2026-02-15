package com.alif.restaurantreview.ui

import android.content.Context
import android.os.Bundle
import android.util.Log
import android.view.View
import android.view.inputmethod.InputMethodManager
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.DividerItemDecoration
import androidx.recyclerview.widget.LinearLayoutManager
import com.alif.restaurantreview.data.response.CustomerReviewsItem
import com.alif.restaurantreview.data.response.PostReviewResponse
import com.alif.restaurantreview.data.response.Restaurant
import com.alif.restaurantreview.data.response.RestaurantResponse
import com.alif.restaurantreview.data.retrofit.ApiConfig
import com.alif.restaurantreview.databinding.ActivityMainBinding
import com.bumptech.glide.Glide
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
    }
}