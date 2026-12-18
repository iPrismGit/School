package com.iprism.school.viewModels

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.iprism.school.model.trainingsessions.TrainingSessionsApiResponse
import com.iprism.school.model.trainingsessions.TrainingSessionsRequest
import com.iprism.school.repositories.TrainingSessionsRepository
import com.iprism.school.utils.UiState
import kotlinx.coroutines.launch

class TrainingSessionViewModel(private val repository: TrainingSessionsRepository) : ViewModel() {

    private val _response = MutableLiveData<UiState<TrainingSessionsApiResponse>>()
    val response: LiveData<UiState<TrainingSessionsApiResponse>> = _response

    fun fetchTrainingSessions(request : TrainingSessionsRequest) {
        viewModelScope.launch {
            _response.value = UiState.Loading
            try {
                val response = repository.fetchTrainingSessions(request)
                if (response.status) {
                    _response.value = UiState.Success(response)
                } else {
                    _response.value = UiState.Error(response.message)
                }
            } catch (e: Exception) {
                _response.value = UiState.Error(e.localizedMessage ?: "Unknown error")
            }
        }
    }
}