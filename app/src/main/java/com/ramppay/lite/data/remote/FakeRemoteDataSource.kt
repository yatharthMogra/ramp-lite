package com.ramppay.lite.data.remote

import kotlinx.coroutines.delay

class FakeRemoteDataSource {
    suspend fun pushOperation(operation: String, targetId: String, payload: String): Boolean {
        delay(150)
        return operation.isNotBlank() && targetId.isNotBlank() && payload.isNotBlank()
    }
}
