package org.bangkkuser.bakafy.data.repository

sealed interface ScanState {
    data object Idle : ScanState
    data object Scanning : ScanState
    data class Success(val trackCount: Int) : ScanState
    data class Error(val message: String?) : ScanState
}
