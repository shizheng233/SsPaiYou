package com.shihcheeng.sspaiyou.utils.icons

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.path
import androidx.compose.ui.unit.dp

@Suppress("CheckReturnValue")
val SSPaiPack.planner_banner_ad_pt: ImageVector
  get() {
    if (_planner_banner_ad_pt != null) {
      return _planner_banner_ad_pt!!
    }
    _planner_banner_ad_pt =
      ImageVector.Builder(
          name = "planner_banner_ad_pt",
          defaultWidth = 24.dp,
          defaultHeight = 24.dp,
          viewportWidth = 24f,
          viewportHeight = 24f,
        )
        .apply {
          path(
            fill = SolidColor(Color.Black),
            fillAlpha = 1f,
            stroke = null,
            strokeAlpha = 1f,
            strokeLineWidth = 1f,
            strokeLineCap = StrokeCap.Butt,
            strokeLineJoin = StrokeJoin.Bevel,
            strokeLineMiter = 1f,
            pathFillType = PathFillType.NonZero,
          ) {
            moveTo(6f, 22f)
            quadTo(5.18f, 22f, 4.59f, 21.41f)
            reflectiveQuadTo(4f, 20f)
            verticalLineTo(4f)
            quadTo(4f, 3.17f, 4.59f, 2.59f)
            reflectiveQuadTo(6f, 2f)
            horizontalLineTo(18f)
            quadToRelative(0.82f, 0f, 1.41f, 0.59f)
            reflectiveQuadTo(20f, 4f)
            verticalLineTo(20f)
            quadToRelative(0f, 0.82f, -0.59f, 1.41f)
            reflectiveQuadTo(18f, 22f)
            horizontalLineTo(6f)
            close()
            moveTo(6f, 20f)
            horizontalLineTo(18f)
            verticalLineTo(4f)
            horizontalLineTo(6f)
            verticalLineTo(20f)
            close()
            moveTo(7f, 18f)
            horizontalLineTo(17f)
            lineTo(13.55f, 13.5f)
            lineToRelative(-2.3f, 3f)
            lineTo(9.7f, 14.5f)
            lineTo(7f, 18f)
            close()
            moveTo(6f, 20f)
            verticalLineTo(4f)
            verticalLineTo(20f)
            close()
          }
        }
        .build()
    return _planner_banner_ad_pt!!
  }

private var _planner_banner_ad_pt: ImageVector? = null
