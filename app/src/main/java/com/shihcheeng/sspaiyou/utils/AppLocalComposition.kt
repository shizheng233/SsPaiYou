package com.shihcheeng.sspaiyou.utils

import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.staticCompositionLocalOf
import com.mikepenz.markdown.model.BulletHandler
import dev.expressive.settings.DataStoreSettingsRepository

val LocalComposeTokenManager = compositionLocalOf<LocalTokenManager> {
    error("致命错误：未能置入本地Token管理器")
}
val LocalComposeSetting =
    compositionLocalOf<DataStoreSettingsRepository> { error("致命错误：未能注入设置中间库") }

val LocalDetailBulletListHandler = staticCompositionLocalOf {
    return@staticCompositionLocalOf BulletHandler { _, _, _, _, _ -> "• " }
}


val LocalDetailOrderedListHandler = staticCompositionLocalOf {
    return@staticCompositionLocalOf BulletHandler { _, _, index, listNumber, _ -> "${listNumber + index}. " }
}
