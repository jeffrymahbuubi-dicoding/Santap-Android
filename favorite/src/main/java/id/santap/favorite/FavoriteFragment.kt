package id.santap.favorite

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import id.santap.app.MainNavigationDirections
import id.santap.app.R as AppR
import id.santap.app.navigation.navigateFrom
import id.santap.core.ui.RestaurantAdapter
import id.santap.favorite.databinding.FragmentFavoriteBinding
import id.santap.favorite.di.FavoriteFeature
import org.koin.androidx.viewmodel.ext.android.viewModel

class FavoriteFragment : Fragment() {

    private var _binding: FragmentFavoriteBinding? = null
    private val binding get() = _binding!!

    private val viewModel: FavoriteViewModel by viewModel()

    override fun onAttach(context: Context) {
        super.onAttach(context)
        FavoriteFeature.load()
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentFavoriteBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val adapter = RestaurantAdapter { item ->
            findNavController().navigateFrom(
                AppR.id.navigation_favorite,
                MainNavigationDirections.actionGlobalDetail(item.id)
            )
        }
        binding.rvFavorite.adapter = adapter
        viewModel.favorites.observe(viewLifecycleOwner) { items ->
            adapter.submitList(items)
            val isEmpty = items.isEmpty()
            binding.rvFavorite.isVisible = !isEmpty
            binding.ivEmpty.isVisible = isEmpty
            binding.tvEmpty.isVisible = isEmpty
        }
    }

    override fun onDestroyView() {
        binding.rvFavorite.adapter = null
        _binding = null
        super.onDestroyView()
    }
}
