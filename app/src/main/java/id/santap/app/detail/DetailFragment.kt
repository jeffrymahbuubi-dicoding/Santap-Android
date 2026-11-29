package id.santap.app.detail

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.bumptech.glide.Glide
import id.santap.app.MainActivity
import id.santap.app.R
import id.santap.app.databinding.FragmentDetailBinding
import id.santap.app.messageRes
import id.santap.core.R as CoreR
import id.santap.core.domain.model.Resource
import org.koin.androidx.viewmodel.ext.android.viewModel
import org.koin.core.parameter.parametersOf

class DetailFragment : Fragment() {

    private var _binding: FragmentDetailBinding? = null
    private val binding get() = _binding!!

    private val viewModel: DetailViewModel by viewModel {
        parametersOf(requireArguments().getString(MainActivity.ARG_RESTAURANT_ID).orEmpty())
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentDetailBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val reviewAdapter = ReviewAdapter()
        binding.rvReview.adapter = reviewAdapter

        binding.toolbar.setNavigationOnClickListener { findNavController().navigateUp() }
        binding.btnFavorite.setOnClickListener { viewModel.toggleFavorite() }
        binding.btnRetry.setOnClickListener { viewModel.retry() }

        viewModel.detail.observe(viewLifecycleOwner) { render(it, reviewAdapter) }
        viewModel.isFavorite.observe(viewLifecycleOwner) { renderFavorite(it) }
    }

    private fun render(state: Resource<RestaurantDetailUi>, reviewAdapter: ReviewAdapter) {
        val detail = (state as? Resource.Success)?.data
        binding.progressBar.isVisible = state is Resource.Loading
        binding.scrollContent.isVisible = detail != null
        binding.btnFavorite.isEnabled = detail != null
        binding.btnFavorite.alpha = if (detail != null) ENABLED_ALPHA else DISABLED_ALPHA

        val error = state as? Resource.Error
        binding.tvMessage.isVisible = error != null
        binding.btnRetry.isVisible = error != null
        error?.let { binding.tvMessage.setText(it.type.messageRes()) }

        detail?.let { bindDetail(it, reviewAdapter) }
    }

    private fun bindDetail(detail: RestaurantDetailUi, reviewAdapter: ReviewAdapter) {
        binding.toolbar.title = detail.name
        binding.tvDetailName.text = detail.name
        binding.tvDetailLocation.text = getString(R.string.detail_location, detail.city, detail.address)
        binding.tvDetailRating.text = detail.rating
        binding.tvDetailCategories.text = detail.categories
        binding.tvDetailDescription.text = detail.description
        binding.tvDetailFoods.text = detail.foods
        binding.tvDetailDrinks.text = detail.drinks
        reviewAdapter.submitList(detail.reviews)
        Glide.with(this)
            .load(detail.imageUrl)
            .placeholder(CoreR.drawable.bg_image_placeholder)
            .into(binding.ivDetailImage)
    }

    private fun renderFavorite(favorite: Boolean) {
        val icon = if (favorite) R.drawable.ic_favorite_24 else R.drawable.ic_favorite_border_24
        val label = if (favorite) R.string.favorite_remove else R.string.favorite_add
        binding.btnFavorite.setImageResource(icon)
        binding.btnFavorite.contentDescription = getString(label)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }

    private companion object {
        const val ENABLED_ALPHA = 1f
        const val DISABLED_ALPHA = 0.38f
    }
}
