package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.model.*
import com.example.data.pref.PreferencesManager
import com.example.data.repository.DairyRepository
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = DairyRepository(application)
    private val prefs = PreferencesManager(application)

    // Auth States
    private val _isLoggedIn = MutableStateFlow(prefs.isLoggedIn)
    val isLoggedIn: StateFlow<Boolean> = _isLoggedIn.asStateFlow()

    private val _userRole = MutableStateFlow(prefs.userRole)
    val userRole: StateFlow<String> = _userRole.asStateFlow()

    private val _userName = MutableStateFlow(prefs.userName ?: "Dairy Manager")
    val userName: StateFlow<String> = _userName.asStateFlow()

    // Branch States
    val branches: StateFlow<List<Branch>> = repository.allBranches
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    private val _currentBranch = MutableStateFlow<Branch?>(null)
    val currentBranch: StateFlow<Branch?> = _currentBranch.asStateFlow()

    // Sync state
    private val _syncState = MutableStateFlow<SyncStatus>(SyncStatus.Idle)
    val syncState: StateFlow<SyncStatus> = _syncState.asStateFlow()

    // Settings
    private val _isDarkMode = MutableStateFlow(prefs.isDarkMode)
    val isDarkMode: StateFlow<Boolean> = _isDarkMode.asStateFlow()

    private val _printerSize = MutableStateFlow(prefs.printerSize)
    val printerSize: StateFlow<Int> = _printerSize.asStateFlow()

    // Additional Enterprise Settings
    private val _language = MutableStateFlow("English")
    val language: StateFlow<String> = _language.asStateFlow()

    private val _notificationsEnabled = MutableStateFlow(true)
    val notificationsEnabled: StateFlow<Boolean> = _notificationsEnabled.asStateFlow()

    private val _syncInterval = MutableStateFlow("30s")
    val syncInterval: StateFlow<String> = _syncInterval.asStateFlow()

    private val _offlineCacheSize = MutableStateFlow("50MB")
    val offlineCacheSize: StateFlow<String> = _offlineCacheSize.asStateFlow()

    private val _autoRefreshEnabled = MutableStateFlow(true)
    val autoRefreshEnabled: StateFlow<Boolean> = _autoRefreshEnabled.asStateFlow()

    private val _exportFormat = MutableStateFlow("PDF")
    val exportFormat: StateFlow<String> = _exportFormat.asStateFlow()

    // Notification center logs representing FCM alerts
    private val _notificationLogs = MutableStateFlow<List<SimulatedNotification>>(emptyList())
    val notificationLogs: StateFlow<List<SimulatedNotification>> = _notificationLogs.asStateFlow()

    fun updateLanguage(lang: String) { _language.value = lang }
    fun updateNotificationsEnabled(enabled: Boolean) { _notificationsEnabled.value = enabled }
    fun updateSyncInterval(interval: String) { _syncInterval.value = interval }
    fun updateOfflineCacheSize(size: String) { _offlineCacheSize.value = size }
    fun updateAutoRefreshEnabled(enabled: Boolean) { _autoRefreshEnabled.value = enabled }
    fun updateExportFormat(format: String) { _exportFormat.value = format }
    fun addNotificationLog(title: String, body: String) {
        val newList = listOf(SimulatedNotification(title, body, System.currentTimeMillis())) + _notificationLogs.value
        _notificationLogs.value = newList.take(30) // limit to 30 logs
    }

    // Ganganagar & Jail Chungi Direct comparison streams
    val ganganagarCustomers: StateFlow<List<Customer>> = repository.getCustomers("B01")
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val ganganagarCollections: StateFlow<List<MilkCollection>> = repository.getCollections("B01")
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val ganganagarBills: StateFlow<List<Bill>> = repository.getBills("B01")
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val ganganagarPayments: StateFlow<List<Payment>> = repository.getPayments("B01")
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val ganganagarProducts: StateFlow<List<Product>> = repository.getProducts("B01")
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val jailChungiCustomers: StateFlow<List<Customer>> = repository.getCustomers("B02")
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val jailChungiCollections: StateFlow<List<MilkCollection>> = repository.getCollections("B02")
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val jailChungiBills: StateFlow<List<Bill>> = repository.getBills("B02")
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val jailChungiPayments: StateFlow<List<Payment>> = repository.getPayments("B02")
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val jailChungiProducts: StateFlow<List<Product>> = repository.getProducts("B02")
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Dynamic Lists based on current selected branch
    val customers: StateFlow<List<Customer>> = _currentBranch
        .flatMapLatest { branch ->
            if (branch == null) flowOf(emptyList())
            else repository.getCustomers(branch.id)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val collections: StateFlow<List<MilkCollection>> = _currentBranch
        .flatMapLatest { branch ->
            if (branch == null) flowOf(emptyList())
            else repository.getCollections(branch.id)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val bills: StateFlow<List<Bill>> = _currentBranch
        .flatMapLatest { branch ->
            if (branch == null) flowOf(emptyList())
            else repository.getBills(branch.id)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val payments: StateFlow<List<Payment>> = _currentBranch
        .flatMapLatest { branch ->
            if (branch == null) flowOf(emptyList())
            else repository.getPayments(branch.id)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val products: StateFlow<List<Product>> = _currentBranch
        .flatMapLatest { branch ->
            if (branch == null) flowOf(emptyList())
            else repository.getProducts(branch.id)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val showReports = MutableStateFlow(false)

    init {
        com.example.data.network.ApiClient.initialize(application)
        viewModelScope.launch {
            // Pre-populate data
            repository.prepopulateIfEmpty()
            
            // Re-establish branch context and configure API client if available
            val savedBranchId = prefs.currentBranchId
            val token = prefs.authToken
            if (token != null) {
                com.example.data.network.ApiClient.updateToken(token)
            }
            if (savedBranchId != null) {
                val url = when(savedBranchId) {
                    "B01" -> "https://manish-dairy-backend-app.onrender.com"
                    "B02" -> "https://dairymanish.onrender.com"
                    else -> "https://manish-dairy-backend-app.onrender.com"
                }
                com.example.data.network.ApiClient.updateBaseUrl(url)
                
                val branchList = repository.allBranches.first()
                val matched = branchList.find { it.id == savedBranchId }
                if (matched != null) {
                    _currentBranch.value = matched
                }
            }
        }
    }

    // Auth actions
    fun login(email: String, role: String): Boolean {
        if (email.contains("@")) {
            prefs.isLoggedIn = true
            prefs.userRole = role
            prefs.userEmail = email
            val defaultName = when (role) {
                "Admin" -> "Manish Kansal (Admin)"
                "Manager" -> "Suresh Yadav (Manager)"
                "Staff" -> "Rohan Lal (Collector)"
                "Accountant" -> "Vikas Gupta (Accountant)"
                "Owner" -> "Manish Kansal (Owner)"
                else -> "Dairy Executive"
            }
            prefs.userName = defaultName
            _isLoggedIn.value = true
            _userRole.value = role
            _userName.value = defaultName
            return true
        }
        return false
    }

    private val _loginState = MutableStateFlow<LoginState>(LoginState.Idle)
    val loginState: StateFlow<LoginState> = _loginState.asStateFlow()

    fun loginWithBackend(email: String, password: String, role: String, onComplete: (Boolean, String?) -> Unit) {
        viewModelScope.launch {
            _loginState.value = LoginState.Loading
            try {
                // Default base URL for login
                val defaultUrl = "https://manish-dairy-backend-app.onrender.com"
                com.example.data.network.ApiClient.updateBaseUrl(defaultUrl)
                
                val response = com.example.data.network.ApiClient.getService().login(
                    com.example.data.network.LoginRequest(username = email, password = password)
                )

                // Store credentials in preference manager
                prefs.isLoggedIn = true
                prefs.authToken = response.token
                prefs.userRole = role
                prefs.userEmail = email
                val defaultName = when (role) {
                    "Admin" -> "Manish Kansal (Admin)"
                    "Manager" -> "Suresh Yadav (Manager)"
                    "Staff" -> "Rohan Lal (Collector)"
                    "Accountant" -> "Vikas Gupta (Accountant)"
                    "Owner" -> "Manish Kansal (Owner)"
                    else -> "Dairy Executive"
                }
                prefs.userName = defaultName
                com.example.data.network.ApiClient.updateToken(response.token)

                _isLoggedIn.value = true
                _userRole.value = role
                _userName.value = defaultName
                _loginState.value = LoginState.Success

                // Auto sync if branch is already selected
                val savedBranchId = prefs.currentBranchId
                if (savedBranchId != null) {
                    val url = when(savedBranchId) {
                        "B01" -> "https://manish-dairy-backend-app.onrender.com"
                        "B02" -> "https://dairymanish.onrender.com"
                        else -> "https://manish-dairy-backend-app.onrender.com"
                    }
                    com.example.data.network.ApiClient.updateBaseUrl(url)
                    com.example.data.network.ApiClient.updateToken(response.token)
                }

                onComplete(true, null)
            } catch (e: Exception) {
                _loginState.value = LoginState.Error(e.message ?: "Authentication failed")
                onComplete(false, e.message ?: "Authentication failed")
            }
        }
    }

    fun logout() {
        prefs.logout()
        com.example.data.network.ApiClient.updateToken(null)
        _isLoggedIn.value = false
        _currentBranch.value = null
    }

    fun selectBranch(branch: Branch) {
        prefs.currentBranchId = branch.id
        prefs.currentBranchName = branch.name
        _currentBranch.value = branch
        // Auto trigger sync from the backend of the newly selected branch!
        triggerSync()
    }

    fun toggleDarkMode() {
        val nextVal = !isDarkMode.value
        prefs.isDarkMode = nextVal
        _isDarkMode.value = nextVal
    }

    fun updatePrinterSize(size: Int) {
        prefs.printerSize = size
        _printerSize.value = size
    }

    // Database modifications
    fun addCustomer(name: String, phone: String, email: String, notes: String, outstanding: Double) {
        android.widget.Toast.makeText(getApplication(), "Data not available from server: Write operations not supported by backend", android.widget.Toast.LENGTH_LONG).show()
    }

    fun updateCustomer(customer: Customer) {
        android.widget.Toast.makeText(getApplication(), "Data not available from server: Write operations not supported by backend", android.widget.Toast.LENGTH_LONG).show()
    }

    fun deleteCustomer(id: String) {
        android.widget.Toast.makeText(getApplication(), "Data not available from server: Write operations not supported by backend", android.widget.Toast.LENGTH_LONG).show()
    }

    fun addCollection(customerId: String, customerName: String, date: String, shift: String, quantity: Double, fat: Double, snf: Double) {
        android.widget.Toast.makeText(getApplication(), "Data not available from server: Write operations not supported by backend", android.widget.Toast.LENGTH_LONG).show()
    }

    fun deleteCollection(collection: MilkCollection) {
        android.widget.Toast.makeText(getApplication(), "Data not available from server: Write operations not supported by backend", android.widget.Toast.LENGTH_LONG).show()
    }

    fun addPayment(customerId: String, customerName: String, date: String, amount: Double, method: String) {
        android.widget.Toast.makeText(getApplication(), "Data not available from server: Write operations not supported by backend", android.widget.Toast.LENGTH_LONG).show()
    }

    fun deletePayment(payment: Payment) {
        android.widget.Toast.makeText(getApplication(), "Data not available from server: Write operations not supported by backend", android.widget.Toast.LENGTH_LONG).show()
    }

    fun generateBill(customerId: String, customerName: String, startDate: String, endDate: String, onComplete: (Bill) -> Unit) {
        android.widget.Toast.makeText(getApplication(), "Data not available from server: Write operations not supported by backend", android.widget.Toast.LENGTH_LONG).show()
    }

    fun deleteBill(billId: String) {
        android.widget.Toast.makeText(getApplication(), "Data not available from server: Write operations not supported by backend", android.widget.Toast.LENGTH_LONG).show()
    }

    fun getCalculatedRate(fat: Double, snf: Double): Double {
        return repository.calculateMilkRate(fat, snf)
    }

    fun triggerSync() {
        viewModelScope.launch {
            _syncState.value = SyncStatus.Syncing
            val token = prefs.authToken
            val result = try {
                // Fetch and sync both branches to populate multi-branch metrics
                val resGanganagar = repository.syncDataForBranch("B01", token)
                val resJailChungi = repository.syncDataForBranch("B02", token)

                if (resGanganagar.isSuccess && resJailChungi.isSuccess) {
                    Result.success("Successfully synchronized both Ganganagar & Jail Chungi with backend!")
                } else if (resGanganagar.isSuccess) {
                    Result.success("Synchronized Ganganagar. Jail Chungi failed: ${resJailChungi.exceptionOrNull()?.message}")
                } else if (resJailChungi.isSuccess) {
                    Result.success("Synchronized Jail Chungi. Ganganagar failed: ${resGanganagar.exceptionOrNull()?.message}")
                } else {
                    val errMsg = "Sync failed. Ganganagar: ${resGanganagar.exceptionOrNull()?.message}. Jail Chungi: ${resJailChungi.exceptionOrNull()?.message}"
                    Result.failure(Exception(errMsg))
                }
            } catch (e: Exception) {
                Result.failure(e)
            }

            if (result.isSuccess) {
                val msg = result.getOrNull() ?: "Sync Complete"
                _syncState.value = SyncStatus.Success(msg)
                addNotificationLog("Database Synchronized", msg)
            } else {
                val errorMsg = result.exceptionOrNull()?.message ?: "Sync Failed"
                _syncState.value = SyncStatus.Error(errorMsg)
                addNotificationLog("Sync Failed", errorMsg)
            }
        }
    }

    fun resetSyncState() {
        _syncState.value = SyncStatus.Idle
    }
}

sealed interface LoginState {
    object Idle : LoginState
    object Loading : LoginState
    object Success : LoginState
    data class Error(val message: String) : LoginState
}

sealed interface SyncStatus {
    object Idle : SyncStatus
    object Syncing : SyncStatus
    data class Success(val message: String) : SyncStatus
    data class Error(val message: String) : SyncStatus
}

data class SimulatedNotification(
    val title: String,
    val body: String,
    val timestamp: Long
)
