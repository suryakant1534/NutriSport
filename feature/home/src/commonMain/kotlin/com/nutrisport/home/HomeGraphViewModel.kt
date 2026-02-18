package com.nutrisport.home

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.nutrisport.data.domain.CustomerRepository
import com.nutrisport.shared.util.RequestState
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class HomeGraphViewModel(
    private val customerRepository: CustomerRepository,
) : ViewModel() {
    var isAdmin by mutableStateOf(false)
        private set

    var hasCartItems by mutableStateOf(false)
        private set

    var cartItemsIds by mutableStateOf(emptyList<String>())
        private set

    fun signOut(
        onSuccess: () -> Unit,
        onError: (message: String) -> Unit,
    ) {
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) {
                customerRepository.signOut()
            }
            result.getSuccessDataOrNull()?.let { onSuccess() }
            result.getErrorMessageOrNull()?.let(onError)
        }
    }

    init {
        viewModelScope.launch {
            initialize()
        }

        customerRepository.readCustomerFlow().onEach { state ->
            if (state is RequestState.Success) {
                val customer = state.data
                hasCartItems = customer.cart.isNotEmpty()
                cartItemsIds = customer.cart.map { it.id }
            }
        }.launchIn(viewModelScope)
    }

    suspend fun initialize() {
        val isAdminResult = customerRepository.isAdmin()
        if (isAdmin != isAdminResult) isAdmin = isAdminResult
    }
}