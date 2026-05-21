package com.manage.rent.ui.screens.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.manage.rent.data.model.UserProfile
import com.manage.rent.data.repository.RentRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ProfileViewModel @Inject constructor(
    private val auth: FirebaseAuth,
    private val repository: RentRepository
) : ViewModel() {

    private val _userProfile = MutableStateFlow<UserProfile?>(null)
    val userProfile: StateFlow<UserProfile?> = _userProfile.asStateFlow()

    private val _uiEvent = MutableSharedFlow<String>()
    val uiEvent = _uiEvent.asSharedFlow()

    init {
        loadUserProfile()
    }

    private fun loadUserProfile() {
        val uid = auth.currentUser?.uid ?: return
        repository.getUserProfile(uid)
            .onEach { profile ->
                if (profile == null) {
                    val newProfile = UserProfile(
                        id = uid,
                        displayName = auth.currentUser?.displayName ?: "",
                        email = auth.currentUser?.email ?: ""
                    )
                    _userProfile.value = newProfile
                } else {
                    _userProfile.value = profile
                }
            }
            .launchIn(viewModelScope)
    }

    fun updateProfile(name: String, phone: String, imageUrl: String?) {
        viewModelScope.launch {
            val currentProfile = _userProfile.value ?: return@launch
            val updatedProfile = currentProfile.copy(
                displayName = name,
                phoneNumber = phone,
                profileImageUrl = imageUrl
            )
            repository.updateUserProfile(updatedProfile)
            _uiEvent.emit("Profile updated successfully")
        }
    }
}
