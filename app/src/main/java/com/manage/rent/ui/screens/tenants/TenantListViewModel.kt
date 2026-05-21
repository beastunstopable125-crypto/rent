package com.manage.rent.ui.screens.tenants

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.manage.rent.data.model.Tenant
import com.manage.rent.data.repository.RentRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import javax.inject.Inject

@HiltViewModel
class TenantListViewModel @Inject constructor(
    private val repository: RentRepository
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()

    val tenants: StateFlow<List<Tenant>> = combine(
        repository.getTenants(),
        _searchQuery
    ) { tenants, query ->
        if (query.isBlank()) tenants
        else tenants.filter { it.fullName.contains(query, ignoreCase = true) || it.houseNumber.contains(query, ignoreCase = true) }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
    }
}
