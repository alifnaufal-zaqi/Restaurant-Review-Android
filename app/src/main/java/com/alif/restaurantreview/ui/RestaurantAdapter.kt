package com.alif.restaurantreview.ui

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.RecyclerView
import com.alif.restaurantreview.data.response.RestaurantShape
import com.alif.restaurantreview.databinding.ItemRestaurantBinding
import com.bumptech.glide.Glide

class RestaurantAdapter(private val restaurants: List<RestaurantShape>) : RecyclerView.Adapter<RestaurantAdapter.ViewHolder>() {

    private lateinit var onClickDetailCallback: OnClickDetailCallback

    fun setOnClickDetailCallback(onClickDetailCallback: OnClickDetailCallback) {
        this.onClickDetailCallback = onClickDetailCallback
    }

    override fun onCreateViewHolder(
        parent: ViewGroup,
        viewType: Int
    ): ViewHolder {
        val binding = ItemRestaurantBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(
        holder: ViewHolder,
        position: Int
    ) {
        val (id, name, description, pictureId, city, rating) = restaurants[position]

        holder.binding.apply {
            Glide.with(holder.itemView.context)
                .load("https://restaurant-api.dicoding.dev/images/large/$pictureId")
                .into(imgRestaurant)
            tvRestaurantName.text = name
            tvRestaurantDescription.text = description
            tvRestaurantCity.text = city

            btnDetail.setOnClickListener {
                onClickDetailCallback.onDetailRestaurantClicked(id)
            }
        }
    }

    override fun getItemCount(): Int {
        return restaurants.size
    }

    class ViewHolder(var binding: ItemRestaurantBinding) : RecyclerView.ViewHolder(binding.root)

    interface OnClickDetailCallback {
        fun onDetailRestaurantClicked(id: String)
    }
}