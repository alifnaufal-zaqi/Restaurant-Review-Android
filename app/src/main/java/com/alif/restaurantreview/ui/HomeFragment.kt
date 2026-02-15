package com.alif.restaurantreview.ui

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.GridLayoutManager
import com.alif.restaurantreview.data.response.RestaurantListResponse
import com.alif.restaurantreview.data.response.RestaurantShape
import com.alif.restaurantreview.data.retrofit.ApiConfig
import com.alif.restaurantreview.databinding.FragmentHomeBinding
import retrofit2.Call
import retrofit2.Callback
import retrofit2.Response

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        // Inflate the layout for this fragment
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        with(binding) {
            searchView.setupWithSearchBar(binding.searchBar)
        }

        getRestaurantList()
    }

    override fun onDestroy() {
        super.onDestroy()
        _binding = null
    }

    private fun getRestaurantList() {
        showLoading(true)
        val client = ApiConfig.getApiService().getRestaurantList()

        client.enqueue(object : Callback<RestaurantListResponse> {
            override fun onResponse(
                call: Call<RestaurantListResponse>,
                response: Response<RestaurantListResponse>
            ) {
                showLoading(false)
                if (response.isSuccessful) {
                    val responseBody = response.body()
                    binding.tvEmptyRestaurant.visibility = View.GONE

                    if (responseBody != null) {
                        setRestaurantData(responseBody.restaurants)
                    }
                }
            }

            override fun onFailure(call: Call<RestaurantListResponse>, t: Throwable) {
                showLoading(false)
                binding.tvEmptyRestaurant.visibility = View.VISIBLE

                Toast.makeText(binding.root.context, "Error: ${t.message}", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun showLoading(isLoading: Boolean) {
        if (isLoading) {
            binding.progressBar.visibility = View.VISIBLE
        } else {
            binding.progressBar.visibility = View.GONE
        }
    }

    private fun setRestaurantData(restaurants: List<RestaurantShape>) {
        val adapter = RestaurantAdapter(restaurants)

        adapter.setOnClickDetailCallback(object : RestaurantAdapter.OnClickDetailCallback {
            override fun onDetailRestaurantClicked(id: String) {
                val toDetailFragment = HomeFragmentDirections.actionHomeFragmentToDetailFragment()
                toDetailFragment.idRestaurant = id

                findNavController().navigate(toDetailFragment)
            }
        })

        binding.apply {
            rvRestaurant.layoutManager = GridLayoutManager(binding.root.context, 2)
            rvRestaurant.adapter = adapter
        }
    }
}