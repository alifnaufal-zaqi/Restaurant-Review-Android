package com.alif.restaurantreview.ui

import android.content.Context
import android.os.Bundle
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.InputMethodManager
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.DividerItemDecoration
import androidx.recyclerview.widget.LinearLayoutManager
import com.alif.restaurantreview.data.response.CustomerReviewsItem
import com.alif.restaurantreview.data.response.Restaurant
import com.alif.restaurantreview.databinding.FragmentDetailBinding
import com.alif.restaurantreview.ui.view_model.ReviewViewModel
import com.bumptech.glide.Glide
import com.google.android.material.snackbar.Snackbar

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

        val reviewViewModel = ViewModelProvider(this)[ReviewViewModel::class.java]
        val idRestaurant = DetailFragmentArgs.fromBundle(arguments as Bundle).idRestaurant

        reviewViewModel.apply {
            setIdRestaurant(idRestaurant)

            restaurant.observe(requireActivity()) { restaurant ->
                setRestaurantData(restaurant)
            }

            reviews.observe(requireActivity()) { reviews ->
                setReviewData(reviews)
            }

            isLoading.observe(requireActivity()) {
                showLoading(it)
            }
        }

        binding.btnSend.setOnClickListener { view ->
            val reviewMessage = binding.edReview.text.toString()
            reviewViewModel.createNewReview(reviewMessage, idRestaurant)

            reviewViewModel.snackbarText.observe(requireActivity()) {
                it.getContentIfNotHandled()?.let { snackbarText ->
                    Snackbar.make(view, snackbarText, Snackbar.LENGTH_SHORT).show()
                }
            }

            val imm = requireContext().getSystemService(Context.INPUT_METHOD_SERVICE) as InputMethodManager
            imm.hideSoftInputFromWindow(view.windowToken, 0)
        }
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
        binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
    }

    override fun onDestroy() {
        super.onDestroy()
        _binding = null
    }
}