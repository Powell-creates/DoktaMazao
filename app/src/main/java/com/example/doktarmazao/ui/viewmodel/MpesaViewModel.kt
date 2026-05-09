package com.example.doktamazao.ui.viewmodel

import android.util.Base64
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.doktamazao.network.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.text.SimpleDateFormat
import java.util.*

class MpesaViewModel : ViewModel() {
    // Sandbox credentials – replace with your real keys
    private val consumerKey = "IXnDB8ewqmk1bThifdzSJe3v2rkpbIhGdqAetdUhu3wxvVDG"
    private val consumerSecret = "5XoGGs8ds6gJMp9DNSbUtTFGAxprV4mxXCWpvCW5QMMMNJKN2ZfXiLGyAXDdICUn"
    private val passkey = "bfb279f9aa9bdbcf158e97dd71a467cd2e0c893059b10f78e6b72ada1ed2c919"
    private val shortCode = "174379"
    private val baseUrl = "https://sandbox.safaricom.co.ke/"

    private val api = Retrofit.Builder()
        .baseUrl(baseUrl)
        .addConverterFactory(GsonConverterFactory.create())
        .build()
        .create(DarajaApiService::class.java)

    private val _paymentResult = MutableStateFlow<PaymentState>(PaymentState.Idle)
    val paymentResult: StateFlow<PaymentState> = _paymentResult.asStateFlow()

    private fun generatePassword(): Pair<String, String> {
        val timestamp = SimpleDateFormat("yyyyMMddHHmmss", Locale.getDefault()).format(Date())
        val password = Base64.encodeToString("$shortCode$passkey$timestamp".toByteArray(), Base64.NO_WRAP)
        return Pair(password, timestamp)
    }

    fun initiatePayment(phoneNumber: String, amount: String = "100") {
        viewModelScope.launch {
            _paymentResult.value = PaymentState.Loading
            try {
                // 1. Get OAuth token
                val credentials = Base64.encodeToString("$consumerKey:$consumerSecret".toByteArray(), Base64.NO_WRAP)
                val tokenResponse = api.getAccessToken("Basic $credentials")
                val accessToken = "Bearer ${tokenResponse.access_token}"

                // 2. Prepare STK push
                val (password, timestamp) = generatePassword()
                val request = StkPushRequest(
                    BusinessShortCode = shortCode,
                    Password = password,
                    Timestamp = timestamp,
                    Amount = amount,
                    PartyA = phoneNumber,
                    PartyB = shortCode,
                    PhoneNumber = phoneNumber,
                    CallBackURL = "https://mydomain.com/callback",
                    AccountReference = "DoktaMazao",
                    TransactionDesc = "Camera premium"
                )

                val pushResponse = api.sendStkPush(accessToken, request)

                // 3. Poll for transaction status
                pollTransactionStatus(accessToken, pushResponse.CheckoutRequestID)
            } catch (e: Exception) {
                _paymentResult.value = PaymentState.Error(e.message ?: "Payment failed")
            }
        }
    }

    private suspend fun pollTransactionStatus(accessToken: String, checkoutRequestID: String) {
        for (i in 1..10) {
            kotlinx.coroutines.delay(3000)
            val statusRequest = TransactionStatusRequest(
                Initiator = "testapi",
                SecurityCredential = "Safaricom123!",
                TransactionID = checkoutRequestID,
                PartyA = shortCode,
                ResultURL = "https://mydomain.com/result",
                QueueTimeOutURL = "https://mydomain.com/timeout",
                Remarks = "Status",
                Occasion = " "
            )

            val statusResponse = api.queryTransactionStatus(accessToken, statusRequest)
            if (statusResponse.ResultCode == "0") {
                _paymentResult.value = PaymentState.Success
                return
            } else if (statusResponse.ResultCode != null) {
                _paymentResult.value = PaymentState.Error(statusResponse.ResultDesc ?: "Payment failed")
                return
            }
        }
        _paymentResult.value = PaymentState.Error("Payment timed out")
    }

    fun resetState() { _paymentResult.value = PaymentState.Idle }
}

sealed class PaymentState {
    data object Idle : PaymentState()
    data object Loading : PaymentState()
    data object Success : PaymentState()
    data class Error(val message: String) : PaymentState()
}