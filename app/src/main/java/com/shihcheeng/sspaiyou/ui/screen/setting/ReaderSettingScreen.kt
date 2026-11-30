package com.shihcheeng.sspaiyou.ui.screen.setting

import android.content.res.Resources
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.shihcheeng.sspaiyou.R
import com.shihcheeng.sspaiyou.utils.LocalComposeSetting
import com.shihcheeng.sspaiyou.utils.icons.SSPaiPack
import com.shihcheeng.sspaiyou.utils.icons.planner_banner_ad_pt
import com.shihcheeng.sspaiyou.utils.icons.tapas
import com.shihcheeng.sspaiyou.utils.settingdata.SettingData
import dev.expressive.settings.SettingsContent
import dev.expressive.settings.SettingsRepository
import dev.expressive.settings.settingsSpec

@Composable
fun ReaderSettingScreen(
    context: Resources = LocalResources.current,
    repository: SettingsRepository = LocalComposeSetting.current,
    onBack: () -> Unit
) {

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.reader)
                    )
                },
                navigationIcon = {
                    IconButton(
                        onClick = onBack
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.baseline_arrow_back_24),
                            contentDescription = stringResource(R.string.back_to_up)
                        )
                    }
                }
            )
        }
    ) { paddingValues ->
        SettingsContent(
            contentPadding = PaddingValues(
                top = paddingValues.calculateTopPadding(),
                bottom = paddingValues.calculateBottomPadding(),
                start = 16.dp,
                end = 16.dp
            ),
            spec = settingsSpec {
                group {
                    toggle(
                        key = SettingData.readerBanner,
                        title = context.getString(R.string.enable_top_banner),
                        description = context.getString(R.string.top_banner_desc),
                        icon = SSPaiPack.planner_banner_ad_pt
                    )
                    toggle(
                        key = SettingData.readerFace,
                        title = context.getString(R.string.interface_enable),
                        description = context.getString(R.string.interface_enable_desc),
                        icon = SSPaiPack.tapas
                    )
                }
            },
            repository = repository,
            bottomContent = {
                val showBanner by repository.observe(SettingData.readerBanner)
                    .collectAsStateWithLifecycle(initialValue = SettingData.readerBanner.defaultValue)
                val readerNewFace by repository.observe(SettingData.readerFace)
                    .collectAsStateWithLifecycle(initialValue = SettingData.readerFace.defaultValue)

                ReaderPreviewSkeleton(
                    showBanner = showBanner,
                    readerNewFace = readerNewFace,
                )
            },
        )
    }
}
