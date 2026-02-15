package com.alif.restaurantreview.ui

import android.content.Context
import android.os.Bundle
import android.util.Log
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.InputMethodManager
import androidx.recyclerview.widget.DividerItemDecoration
import androidx.recyclerview.widget.LinearLayoutManager
import com.alif.restaurantreview.data.response.CustomerReviewsItem
import com.alif.restaurantreview.data.response.PostReviewResponse
import com.alif.restaurantreview.data.response.Restaurant
import com.alif.restaurantreview.data.response.RestaurantResponse
import com.alif.restaurantreview.data.retrofit.ApiConfig
import com.alif.restaurantreview.databinding.FragmentDetailBinding
import com.bumptech.glide.Glide
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class DetailFragment : Fragment() {

    private var _binding: FragmentDetailBinding? = null
    private val binding get() = _binding!!

    companion object {
        private const val TAG = "DetailFragment"
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        // Inflate the layout for this fragment
        _binding = FragmentDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        val idRestaurant = DetailFragmentArgs.fromBundle(arguments as Bundle).idRestaurant

        binding.btnSend.setOnClickListener { view ->
            val reviewMessage = binding.edReview.text.toString()
            createNewReview(reviewMessage, idRestaurant)

            val imm = requireContext().getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
            imm.hideSoftInputFromWindow(view.windowToken, 0)
        }

        findRestaurant(idRestaurant)
    }

    private fun createNewReview(reviewMessage: String, idRestaurant: String) {
        showLoading(true)

        val client = ApiConfig.getApiService().postNewReview(idRestaurant, "Alif", reviewMessage)
        client.enqueue(object : Callback<PostReviewResponse>  {
            override fun onResponse(
                call: Call<PostReviewResponse>,
                response: Response<PostReviewResponse>
            ) {
                // Running when the request is successful
                showLoading(false)
                val responseBody = response.body()

                if (response.isSuccessful && responseBody != null) {
                    setReviewData(responseBody.customerReviews)
                } else {
                    Log.e(TAG, "onFailure: ${response.message()}")
                }
            }

            override fun onFailure(call: Call<PostReviewResponse>, t: Throwable) {
                // Running when the request failed
                showLoading(false)
                Log.e(TAG, "onFailure: ${t.message}")
            }
        })
    }

    private fun findRestaurant(idRestaurant: String) {
        showLoading(true)

        val client = ApiConfig.getApiService().getRestaurant(idRestaurant)
        client.enqueue(object : Callback<RestaurantResponse> {
            override fun onResponse(
                call: Call<RestaurantResponse>,
                response: Response<RestaurantResponse>
            ) {
                // Running when the request is successful
                showLoading(false)
                if (response.isSuccessful) {
                    val responseBody = response.body()

                    if (responseBody != null) {
                        setRestaurantData(responseBody.restaurant)
                        setReviewData(responseBody.restaurant.customerReviews)
                    }
                } else {
                    Log.e(TAG, "onFailure: ${response.message()}")
                }
            }

            override fun onFailure(call: Call<RestaurantResponse>, t: Throwable) {
                // Running when the request failed
                showLoading(false)
                Log.e(TAG, "onFailure: ${t.message}")
            }
        })
    }

    private fun setRestaurantData(restaurant: Restaurant) {
        binding.tvTitle.text = restaurant.name
        binding.tvDescription.text = restaurant.description
        Glide.with(this)
            .load("https://restaurant-api.dicoding.dev/images/large/${restaurant.pictureId}")
            .into(binding.ivPicture)
    }

    private fun setReviewData(customerReview: List<CustomerReviewsItem>) {
        val adapter = ReviewAdapter()
        adapter.submitList(customerReview)

        binding.apply {
            rvReview.layoutManager = LinearLayoutManager(binding.root.context)
            rvReview.addItemDecoration(DividerItemDecoration(binding.root.context, LinearLayoutManager.VERTICAL))
            rvReview.adapter = adapter
            edReview.setText("")
        }
    }

    private fun showLoading(isLoading: Boolean) {
        if (isLoading) {
            binding.progressBar.visibility = View.VISIBLE
        } else {
            binding.progressBar.visibility = View.GONE
        }
    }
}