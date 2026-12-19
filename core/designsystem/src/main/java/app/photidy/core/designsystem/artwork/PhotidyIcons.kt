package app.photidy.core.designsystem.artwork

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.addPathNodes
import androidx.compose.ui.unit.dp

/**
 * Small set of icons Photidy needs beyond material-icons-core, built as vectors so the app
 * does not pull in the whole extended icon pack.
 */
object PhotidyIcons {
    /** Archive box with a downward slot, used for "move to album". */
    val Archive: ImageVector by lazy {
        ImageVector.Builder(
            name = "Archive",
            defaultWidth = 24.dp,
            defaultHeight = 24.dp,
            viewportWidth = 24f,
            viewportHeight = 24f,
        ).addPath(
            pathData = addPathNodes(
                "M20.54,5.23l-1.39,-1.68C18.88,3.21,18.47,3,18,3H6C5.53,3,5.12,3.21," +
                    "4.85,3.55L3.46,5.23C3.17,5.57,3,6.02,3,6.5V19c0,1.1,0.9,2,2,2h14" +
                    "c1.1,0,2,-0.9,2,-2V6.5C21,6.02,20.83,5.57,20.54,5.23zM12,17.5L6.5,12H10" +
                    "v-2h4v2h3.5L12,17.5zM5.12,5l0.81,-1h12l0.94,1H5.12z",
            ),
            fill = SolidColor(Color.Black),
        ).build()
    }
}
