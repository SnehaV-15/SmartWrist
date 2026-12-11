package com.example.smartwristdemo

import android.annotation.SuppressLint
import android.app.Application
import android.bluetooth.BluetoothAdapter
import android.bluetooth.BluetoothDevice
import android.bluetooth.BluetoothManager
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch

class BluetoothViewModel(application: Application) : AndroidViewModel(application) {

    private val bluetoothManager =
        application.getSystemService(BluetoothManager::class.java)
    private val adapter: BluetoothAdapter? = bluetoothManager?.adapter

    private val connectionManager = BluetoothConnectionManager()

    val connectionState = connectionManager.connectionState
    val latestReading = connectionManager.latestReading

    private val bpmWindow = mutableListOf<Pair<Long, Int>>()
    private val tempWindow = mutableListOf<Pair<Long, Double>>()
    private val _averagedReading = MutableStateFlow(VitalsReading())
    val averagedReading: StateFlow<VitalsReading> = _averagedReading.asStateFlow()

    private val database = AppDatabase.getDatabase(application)
    private val profileDao = database.userProfileDao()
    val userProfile: StateFlow<UserProfile?> = profileDao.getProfile()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    private val _pairedDevices = MutableStateFlow<List<BluetoothDevice>>(emptyList())
    val pairedDevices: StateFlow<List<BluetoothDevice>> = _pairedDevices.asStateFlow()

    val isBluetoothEnabled: Boolean
        get() = adapter?.isEnabled == true

    init {
        viewModelScope.launch {
            latestReading.collect { reading ->
                val now = System.currentTimeMillis()
                reading.bpm?.let { bpmWindow.add(now to it) }
                reading.temperatureC?.let { tempWindow.add(now to it) }

                // Keep last 30 seconds
                val cutoff = now - 30_000
                bpmWindow.removeAll { it.first < cutoff }
                tempWindow.removeAll { it.first < cutoff }

                val avgBpm = if (bpmWindow.isNotEmpty()) bpmWindow.map { it.second }.average().toInt() else null
                val avgTemp = if (tempWindow.isNotEmpty()) tempWindow.map { it.second }.average() else null

                _averagedReading.value = VitalsReading(avgBpm, avgTemp)
            }
        }
    }

    fun saveProfile(profile: UserProfile) {
        viewModelScope.launch(kotlinx.coroutines.Dispatchers.IO) {
            profileDao.insertProfile(profile)
        }
    }

    @SuppressLint("MissingPermission")
    fun refreshPairedDevices() {
        _pairedDevices.value = adapter?.bondedDevices?.toList() ?: emptyList()
    }

    @SuppressLint("MissingPermission")
    fun connect(device: BluetoothDevice) {
        connectionManager.connect(device)
    }

    fun disconnect() {
        connectionManager.disconnect()
    }

    override fun onCleared() {
        super.onCleared()
        connectionManager.disconnect()
    }
}