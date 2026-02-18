package com.nutrisport.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nutrisport.data.domain.CustomerRepository
import com.nutrisport.shared.domain.Customer
import com.surya.firebase.authentication.data.FirebaseUser
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.launch

class AuthViewModel(
    private val customerRepository: CustomerRepository,
) : ViewModel() {
    fun createCustomer(
        user: FirebaseUser?,
        onSuccess: (newCustomer: Customer?) -> Unit,
        onError: (message: String) -> Unit,
    ) = viewModelScope.launch(Dispatchers.IO) {
        customerRepository.createCustomer(user, onSuccess, onError)
    }

    fun signIn(
        onSuccess: ((FirebaseUser?) -> Unit)? = null,
        onFailure: ((Exception) -> Unit)? = null,
    ) {
        viewModelScope.launch(Dispatchers.IO) {
            customerRepository.signIn(onSuccess, onFailure)
        }
    }
}