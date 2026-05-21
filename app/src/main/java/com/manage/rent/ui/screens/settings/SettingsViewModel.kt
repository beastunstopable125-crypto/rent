package com.manage.rent.ui.screens.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.firebase.auth.FirebaseAuth
import com.manage.rent.data.model.UserProfile
import com.manage.rent.data.repository.RentRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val auth: FirebaseAuth,
    private val repository: RentRepository
) : ViewModel() {

    val userProfile: StateFlow<UserProfile?> = repository.getUserProfile(auth.currentUser?.uid ?: "")
        .stateIn(
            viewModelScope,
            SharingStarted.WhileSubscribed(5000),
            auth.currentUser?.let { 
                UserProfile(id = it.uid, displayName = it.displayName ?: "Property Owner", email = it.email ?: "")
            }
        )

    fun logout() {
        auth.signOut()
    }
}
