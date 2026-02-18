package com.alif.restaurantreview.ui

import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.lifecycle.ViewModelProvider
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.GridLayoutManager
import com.alif.restaurantreview.data.response.RestaurantListResponse
import com.alif.restaurantreview.data.response.RestaurantShape
import com.alif.restaurantreview.data.retrofit.ApiConfig
import com.alif.restaurantreview.databinding.FragmentHomeBinding
import com.alif.restaurantreview.ui.view_model.RestaurantViewModel
import com.google.android.material.snackbar.Snackbar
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
        val restaurantViewModel = ViewModelProvider(requireActivity())[RestaurantViewModel::class.java]

        with(binding) {
            searchView.setupWithSearchBar(binding.searchBar)
        }

        restaurantViewModel.apply {
            restaurants.observe(requireActivity()) { restaurants ->
                setRestaurantData(restaurants)
            }

            isLoading.observe(requireActivity()) {
                showLoading(it)
            }

            responseMessage.observe(requireActivity()) {
                it.getContentIfNotHandled()?.let { responseMessage ->
                    Snackbar.make(binding.root, responseMessage, Snackbar.LENGTH_SHORT).show()
                }
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        _binding = null
    }

    private fun showLoading(isLoading: Boolean) {
        if (isLoading) {
            binding.apply {
                progressBar.visibility = View.VISIBLE
                tvEmptyRestaurant.visibility = View.VISIBLE
            }
        } else {
            binding.apply {
                progressBar.visibility = View.GONE
                tvEmptyRestaurant.visibility = View.GONE
            }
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