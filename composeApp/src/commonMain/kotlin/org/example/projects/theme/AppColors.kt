// commonMain/src/commonMain/kotlin/your/package/theme/AppColors.kt
import androidx.compose.ui.graphics.Color
import org.example.projects.theme.LeafReadLightColors

object AppColors {
    // Neutral Colors
    val black = LeafReadLightColors.onBackground
    val darkGrey = LeafReadLightColors.onSurfaceVariant
    val grey = LeafReadLightColors.onSurfaceVariant
    val lightGrey = LeafReadLightColors.outlineVariant
    val greyBlue = Color(0xFFABBED1)
    val silver = LeafReadLightColors.background
    val white = Color(0xFFFFFFFF)

    // Primary Colors
    val primary = LeafReadLightColors.primary
    val secondary = Color(0xFFA5D6A7)
    val info = Color(0xFF219413)


    // Action Colors
    val warning = Color(0xFFFBC02D)
    val error = LeafReadLightColors.error
    val success = LeafReadLightColors.primary
}