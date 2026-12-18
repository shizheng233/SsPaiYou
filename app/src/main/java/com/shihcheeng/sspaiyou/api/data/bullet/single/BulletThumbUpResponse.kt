package com.shihcheeng.sspaiyou.api.data.bullet.single

import androidx.annotation.Keep
import kotlinx.serialization.Serializable

@Keep
@Serializable
data class BulletThumbUpResponse(
    val error: Int,
    val msg: String = "",
)
