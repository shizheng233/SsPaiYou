package com.shihcheeng.sspaiyou.api.data.bullet.single

import androidx.annotation.Keep
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Keep
@Serializable
data class BulletThumbUpBody(
    @SerialName("id_hash")
    val idHash: String,
    val status: Int,
)
