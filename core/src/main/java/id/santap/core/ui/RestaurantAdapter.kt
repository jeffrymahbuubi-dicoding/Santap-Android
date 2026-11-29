package id.santap.core.ui

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.bumptech.glide.Glide
import id.santap.core.R
import id.santap.core.databinding.ItemRestaurantBinding

class RestaurantAdapter(private val onItemClick: (RestaurantItem) -> Unit) :
    ListAdapter<RestaurantItem, RestaurantAdapter.ViewHolder>(DIFF_CALLBACK) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val binding = ItemRestaurantBinding.inflate(LayoutInflater.from(parent.context), parent, false)
        return ViewHolder(binding)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    inner class ViewHolder(private val binding: ItemRestaurantBinding) : RecyclerView.ViewHolder(binding.root) {

        fun bind(item: RestaurantItem) {
            binding.tvItemName.text = item.name
            binding.tvItemCity.text = item.city
            binding.tvItemRating.text = item.rating
            Glide.with(binding.root)
                .load(item.imageUrl)
                .placeholder(R.drawable.bg_image_placeholder)
                .into(binding.ivItemImage)
            binding.root.setOnClickListener { onItemClick(item) }
        }
    }

    private companion object {
        val DIFF_CALLBACK = object : DiffUtil.ItemCallback<RestaurantItem>() {
            override fun areItemsTheSame(oldItem: RestaurantItem, newItem: RestaurantItem): Boolean =
                oldItem.id == newItem.id

            override fun areContentsTheSame(oldItem: RestaurantItem, newItem: RestaurantItem): Boolean =
                oldItem == newItem
        }
    }
}
