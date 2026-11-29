package id.santap.favorite

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.os.bundleOf
import androidx.core.view.isVisible
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import id.santap.app.MainActivity
import id.santap.app.R as AppR
import id.santap.core.ui.RestaurantAdapter
import id.santap.favorite.databinding.FragmentFavoriteBinding
import id.santap.favorite.di.favoriteModule
import org.koin.androidx.viewmodel.ext.android.viewModel
import org.koin.core.context.loadKoinModules

class FavoriteFragment : Fragment() {

    private var _binding: FragmentFavoriteBinding? = null
    private val binding get() = _binding!!

    private val viewModel: FavoriteViewModel by viewModel()

    override fun onAttach(context: Context) {
        super.onAttach(context)
        loadKoinModules(favoriteModule)
    }

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentFavoriteBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val adapter = RestaurantAdapter { item ->
            findNavController().navigate(
                AppR.id.navigation_detail,
                bundleOf(MainActivity.ARG_RESTAURANT_ID to item.id)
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
