package com.asylan.techhub.ui.home

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.asylan.techhub.data.model.ProductEntity
import com.asylan.techhub.data.repository.TechHubRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

enum class SortOption {
    DEFAULT, PRICE_LOW_TO_HIGH, PRICE_HIGH_TO_LOW, RATING
}

class HomeViewModel(application: Application) : AndroidViewModel(application) {

    val repository: TechHubRepository = TechHubRepository.getInstance(application)

    private val _selectedCategory = MutableStateFlow("Все")
    val selectedCategory: StateFlow<String> = _selectedCategory.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _sortOption = MutableStateFlow(SortOption.DEFAULT)
    val sortOption: StateFlow<SortOption> = _sortOption.asStateFlow()

    @OptIn(ExperimentalCoroutinesApi::class)
    val products: StateFlow<List<ProductEntity>> = combine(
        _selectedCategory,
        _searchQuery,
        _sortOption
    ) { category, query, sort ->
        Triple(category, query, sort)
    }.flatMapLatest { (category, query, sort) ->
        val flow = if (query.isNotBlank()) {
            repository.searchProducts(query)
        } else {
            repository.getProductsByCategory(category)
        }
        flow.map { list ->
            when (sort) {
                SortOption.PRICE_LOW_TO_HIGH -> list.sortedBy { it.price }
                SortOption.PRICE_HIGH_TO_LOW -> list.sortedByDescending { it.price }
                SortOption.RATING -> list.sortedByDescending { it.rating }
                SortOption.DEFAULT -> list
            }
        }
    }.stateIn(viewModelScope, SharingStarted.Lazily, emptyList())

    fun setCategory(category: String) {
        _selectedCategory.value = category
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setSortOption(option: SortOption) {
        _sortOption.value = option
    }

    fun toggleFavorite(productId: Int) {
        viewModelScope.launch {
            repository.toggleFavorite(productId)
        }
    }

    fun addToCart(product: ProductEntity) {
        viewModelScope.launch {
            repository.addToCart(product)
        }
    }
}
