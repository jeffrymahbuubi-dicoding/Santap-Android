package id.santap.app.home

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.inputmethod.EditorInfo
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.isVisible
import androidx.core.widget.doAfterTextChanged
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import com.google.android.material.snackbar.Snackbar
import id.santap.app.MainNavigationDirections
import id.santap.app.R
import id.santap.app.databinding.FragmentHomeBinding
import id.santap.app.messageRes
import id.santap.app.navigation.navigateFrom
import id.santap.core.domain.model.Resource
import id.santap.core.ui.RestaurantAdapter
import id.santap.core.ui.RestaurantItem
import org.koin.androidx.viewmodel.ext.android.viewModel

class HomeFragment : Fragment() {

    private var _binding: FragmentHomeBinding? = null
    private val binding get() = _binding!!

    private val viewModel: HomeViewModel by viewModel()

    override fun onCreateView(inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?): View {
        _binding = FragmentHomeBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        val adapter = RestaurantAdapter(::openDetail)
        binding.rvRestaurant.layoutManager = LinearLayoutManager(requireContext())
        binding.rvRestaurant.adapter = adapter

        binding.etSearch.doAfterTextChanged { viewModel.onQueryChanged(it?.toString().orEmpty()) }
        binding.etSearch.setOnEditorActionListener { field, actionId, _ ->
            if (actionId == EditorInfo.IME_ACTION_SEARCH) {
                WindowCompat.getInsetsController(requireActivity().window, field).hide(WindowInsetsCompat.Type.ime())
                true
            } else {
                false
            }
        }
        binding.swipeRefresh.setOnRefreshListener { viewModel.refresh() }
        binding.btnRetry.setOnClickListener { viewModel.refresh() }

        viewModel.restaurants.observe(viewLifecycleOwner) { render(it, adapter) }
    }

    private fun render(state: Resource<List<RestaurantItem>>, adapter: RestaurantAdapter) {
        when (state) {
            is Resource.Loading -> {
                val hasRows = adapter.currentList.isNotEmpty()
                binding.progressBar.isVisible = !hasRows
                binding.swipeRefresh.isRefreshing = hasRows
                showMessage(null)
            }

            is Resource.Success -> {
                finishLoading()
                adapter.submitList(state.data)
                showMessage(if (state.data.isEmpty()) emptyMessageRes() else null)
            }

            is Resource.Error -> {
                finishLoading()
                val rows = state.data.orEmpty()
                adapter.submitList(rows)
                if (rows.isEmpty()) {
                    showMessage(state.type.messageRes(), retry = true)
                } else {
                    showMessage(null)
                    Snackbar.make(binding.root, state.type.messageRes(), Snackbar.LENGTH_LONG).show()
                }
            }
        }
    }

    private fun finishLoading() {
        binding.progressBar.isVisible = false
        binding.swipeRefresh.isRefreshing = false
    }

    private fun emptyMessageRes(): Int =
        if (binding.etSearch.text.isNullOrBlank()) R.string.message_empty else R.string.message_search_empty

    private fun showMessage(messageRes: Int?, retry: Boolean = false) {
        binding.tvMessage.isVisible = messageRes != null
        binding.btnRetry.isVisible = messageRes != null && retry
        messageRes?.let { binding.tvMessage.setText(it) }
    }

    private fun openDetail(item: RestaurantItem) {
        findNavController().navigateFrom(R.id.navigation_home, MainNavigationDirections.actionGlobalDetail(item.id))
    }

    override fun onDestroyView() {
        binding.rvRestaurant.adapter = null
        _binding = null
        super.onDestroyView()
    }
}
