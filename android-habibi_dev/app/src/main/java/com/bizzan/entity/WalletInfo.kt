package com.bizzan.entity

import com.google.gson.annotations.SerializedName

data class WalletInfo(
        @SerializedName("id")
        var id: Int,
        @SerializedName("balance")
        var balance: Double,
        @SerializedName("memberId")
        var memberId: Long,
        @SerializedName("frozenBalance")
        var frozenBalance: Double,
        @SerializedName("coinId")
        var coinId: String,
)
