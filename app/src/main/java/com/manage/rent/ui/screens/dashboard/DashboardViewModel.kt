package com.manage.rent.ui.screens.dashboard

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.manage.rent.data.model.Caretaker
import com.manage.rent.data.model.Payment
import com.manage.rent.data.model.Tenant
import com.manage.rent.data.repository.DashboardStats
import com.manage.rent.data.repository.RentRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.*
import javax.inject.Inject

@HiltViewModel
class DashboardViewModel @Inject constructor(
    private val auth: com.google.firebase.auth.FirebaseAuth,
    private val repository: RentRepository
) : ViewModel() {

    val userProfile: StateFlow<com.manage.rent.data.model.UserProfile?> = repository.getUserProfile(auth.currentUser?.uid ?: "")
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val dashboardStats: StateFlow<DashboardStats> = repository.getDashboardStats()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), DashboardStats())

    val caretaker: StateFlow<Caretaker> = repository.getCaretaker()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), Caretaker("Brian Mwangi", "+254 712 345 678"))

    val houses = repository.getHouses()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val tenants = repository.getTenants()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _isEditingCaretaker = MutableStateFlow(false)
    val isEditingCaretaker = _isEditingCaretaker.asStateFlow()

    private val _isRecordingPayment = MutableStateFlow<String?>(null) // tenantId
    val isRecordingPayment = _isRecordingPayment.asStateFlow()

    private val _isAddingTenant = MutableStateFlow(false)
    val isAddingTenant = _isAddingTenant.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery = _searchQuery.asStateFlow()

    private val _uiEvent = MutableSharedFlow<String>()
    val uiEvent = _uiEvent.asSharedFlow()

    val filteredTenants = combine(tenants, searchQuery) { list, query ->
        if (query.isBlank()) list
        else list.filter { it.fullName.contains(query, ignoreCase = true) || it.houseNumber.contains(query, ignoreCase = true) }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun updateSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun toggleEditCaretaker(show: Boolean) {
        _isEditingCaretaker.value = show
    }

    fun updateCaretaker(name: String, phone: String) {
        if (name.isBlank() || phone.isBlank()) return
        viewModelScope.launch {
            try {
                repository.updateCaretaker(Caretaker(name, phone))
                _uiEvent.emit("Caretaker information updated successfully")
                toggleEditCaretaker(false)
            } catch (e: Exception) {
                _uiEvent.emit("Failed to update caretaker: ${e.message}")
            }
        }
    }

    fun toggleAddTenant(show: Boolean) {
        _isAddingTenant.value = show
    }

    fun addTenant(name: String, phone: String, houseNumber: String, monthlyRent: Double) {
        viewModelScope.launch {
            try {
                val house = houses.value.find { it.number == houseNumber }
                if (house != null && !house.isOccupied) {
                    val tenant = Tenant(
                        fullName = name,
                        phoneNumber = phone,
                        houseNumber = houseNumber,
                        monthlyRent = monthlyRent,
                        rentBalance = monthlyRent
                    )
                    repository.addTenant(tenant, house.number) // Use house number as ID
                    _uiEvent.emit("Tenant assigned to $houseNumber successfully")
                    toggleAddTenant(false)
                } else {
                    _uiEvent.emit("This apartment is already occupied")
                }
            } catch (e: Exception) {
                _uiEvent.emit("Error adding tenant: ${e.message}")
            }
        }
    }

    fun removeTenant(tenantId: String, houseId: String) {
        viewModelScope.launch {
            repository.removeTenant(tenantId, houseId)
            _uiEvent.emit("Lease terminated successfully")
        }
    }

    fun startRecordPayment(tenantId: String) {
        _isRecordingPayment.value = tenantId
    }

    fun cancelRecordPayment() {
        _isRecordingPayment.value = null
    }

    fun submitPayment(amount: Double, tenantId: String, tenantName: String, houseNumber: String) {
        viewModelScope.launch {
            val calendar = Calendar.getInstance()
            val payment = Payment(
                tenantId = tenantId,
                tenantName = tenantName,
                houseNumber = houseNumber,
                amount = amount,
                date = System.currentTimeMillis(),
                month = calendar.get(Calendar.MONTH),
                year = calendar.get(Calendar.YEAR),
                status = "SUCCESS"
            )
            repository.addPayment(payment)
            _uiEvent.emit("Payment of KES $amount recorded for $houseNumber")
            cancelRecordPayment()
        }
    }
}
