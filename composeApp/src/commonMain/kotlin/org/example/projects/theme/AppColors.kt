import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

/** Theme colors for the admin screens, which still use Material 2. New screens use MaterialTheme directly. */
object AppColors {
    val black: Color @Composable get() = MaterialTheme.colorScheme.onBackground
    val darkGrey: Color @Composable get() = MaterialTheme.colorScheme.onSurfaceVariant
    val grey: Color @Composable get() = MaterialTheme.colorScheme.onSurfaceVariant
    val lightGrey: Color @Composable get() = MaterialTheme.colorScheme.outlineVariant
    val greyBlue: Color @Composable get() = MaterialTheme.colorScheme.outlineVariant
    val silver: Color @Composable get() = MaterialTheme.colorScheme.background

    /** Cards, and also the text on top of primary, error and warning. */
    val white: Color @Composable get() = MaterialTheme.colorScheme.surface

    val primary: Color @Composable get() = MaterialTheme.colorScheme.primary
    val secondary: Color @Composable get() = MaterialTheme.colorScheme.secondaryContainer
    val warning: Color @Composable get() = MaterialTheme.colorScheme.tertiary
    val error: Color @Composable get() = MaterialTheme.colorScheme.error
    val success: Color @Composable get() = MaterialTheme.colorScheme.primary
}
