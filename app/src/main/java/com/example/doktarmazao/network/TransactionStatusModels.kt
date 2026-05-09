package com.example.doktamazao.network

data class TransactionStatusRequest(
    val Initiator: String,
    val SecurityCredential: String,
    val CommandID: String = "TransactionStatusQuery",
    val TransactionID: String,
    val PartyA: String,
    val IdentifierType: String = "4",
    val ResultURL: String,
    val QueueTimeOutURL: String,
    val Remarks: String,
    val Occasion: String
)

data class TransactionStatusResponse(
    val ResponseCode: String,
    val ResponseDescription: String,
    val ResultCode: String?,
    val ResultDesc: String?
)