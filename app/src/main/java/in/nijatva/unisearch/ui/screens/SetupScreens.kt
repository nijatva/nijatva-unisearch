package `in`.nijatva.unisearch.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.KeyboardArrowRight
import androidx.compose.material.icons.outlined.People
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Widgets
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import `in`.nijatva.unisearch.ui.theme.AmoledBlack
import `in`.nijatva.unisearch.ui.theme.TextPrimaryLight
import `in`.nijatva.unisearch.ui.theme.TextSecondaryMuted

/** The deep blue of the setup screens; nothing else in the app uses it. */
private val SetupBlue = Color(0xFF0B4EA2)

private data class Step(
    val title: String,
    val caption: String,
    val icon: ImageVector,
)

private val STEPS = listOf(
    Step("Apps & Shortcuts", "Searches your installed apps and their shortcuts", Icons.Outlined.Widgets),
    Step("Contacts & People", "Requires Contact permission for search…", Icons.Outlined.People),
    Step("Files & Folders", "Requires Storage permission for search…", Icons.Outlined.Folder),
)

/**
 * The first run: a welcome page and three permission pages.
 *
 * Every step can be skipped, and skipping leaves the app completely usable — the permission
 * only decides whether that one source answers.
 */
@Composable
fun SetupScreen(
    onFinish: () -> Unit,
    onRequestContacts: () -> Unit,
    onRequestFiles: () -> Unit,
) {
    var page by remember { mutableIntStateOf(0) }

    Box(modifier = Modifier.fillMaxSize().background(AmoledBlack)) {
        BlobBackground()

        when (page) {
            0 -> WelcomePage(onStart = { page = 1 })
            else -> {
                val step = STEPS[page - 1]
                StepPage(
                    step = step,
                    index = page,
                    onAllow = {
                        when (page) {
                            2 -> onRequestContacts()
                            3 -> onRequestFiles()
                        }
                        advance(page, onFinish) { page = it }
                    },
                    onSkip = { advance(page, onFinish) { page = it } }
                )
            }
        }
    }
}

private fun advance(page: Int, onFinish: () -> Unit, move: (Int) -> Unit) {
    if (page >= STEPS.size) onFinish() else move(page + 1)
}

@Composable
private fun WelcomePage(onStart: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 34.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Welcome to",
            color = TextPrimaryLight,
            fontSize = 19.sp,
            fontWeight = FontWeight.Medium
        )
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "Nijatva UniSearch",
                color = TextPrimaryLight,
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.width(8.dp))
            Icon(
                imageVector = Icons.Outlined.Search,
                contentDescription = null,
                tint = TextPrimaryLight,
                modifier = Modifier.size(26.dp)
            )
        }

        Spacer(modifier = Modifier.height(48.dp))

        SetupButton(label = "START SETUP", onClick = onStart)
    }
}

@Composable
private fun StepPage(
    step: Step,
    index: Int,
    onAllow: () -> Unit,
    onSkip: () -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 34.dp),
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = step.icon,
            contentDescription = null,
            tint = TextPrimaryLight,
            modifier = Modifier.size(64.dp)
        )

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "Step $index of ${STEPS.size}",
            color = TextPrimaryLight,
            fontSize = 16.sp,
            fontWeight = FontWeight.Medium
        )
        Text(
            text = step.title,
            color = TextPrimaryLight,
            fontSize = 28.sp,
            lineHeight = 34.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 2,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = step.caption,
            color = TextSecondaryMuted,
            fontSize = 13.5.sp,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(22.dp))

        // Progress through the three permission steps.
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(4.dp)
                .background(TextPrimaryLight.copy(alpha = 0.20f), RoundedCornerShape(2.dp))
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(index.toFloat() / STEPS.size)
                    .height(4.dp)
                    .background(TextPrimaryLight, RoundedCornerShape(2.dp))
            )
        }

        Spacer(modifier = Modifier.height(40.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            SetupButton(label = "ALLOW", withArrow = true, onClick = onAllow)
            SetupButton(label = "Skip", onClick = onSkip)
        }
    }
}

/** Outlined pill with a thin white border, as on the reference setup screens. */
@Composable
private fun SetupButton(
    label: String,
    withArrow: Boolean = false,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .height(54.dp)
            .border(1.5.dp, TextPrimaryLight, RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 26.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        Text(
            text = label,
            color = TextPrimaryLight,
            fontSize = 15.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 1.sp
        )
        if (withArrow) {
            Spacer(modifier = Modifier.width(10.dp))
            Icon(
                imageVector = Icons.Outlined.KeyboardArrowRight,
                contentDescription = null,
                tint = TextPrimaryLight,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

/** Three soft blue shapes behind the content, drawn rather than shipped as an image. */
@Composable
private fun BlobBackground() {
    Canvas(modifier = Modifier.fillMaxSize()) {
        val w = size.width
        val h = size.height

        // top-left
        drawPath(
            path = blob(
                centre = Offset(w * 0.16f, h * 0.17f),
                radiusX = w * 0.42f,
                radiusY = h * 0.13f,
            ),
            color = SetupBlue,
        )
        // right
        drawPath(
            path = blob(
                centre = Offset(w * 0.92f, h * 0.47f),
                radiusX = w * 0.30f,
                radiusY = h * 0.11f,
            ),
            color = SetupBlue,
        )
        // bottom
        drawPath(
            path = blob(
                centre = Offset(w * 0.22f, h * 0.88f),
                radiusX = w * 0.46f,
                radiusY = h * 0.12f,
            ),
            color = SetupBlue,
        )
    }
}

/** A rounded, slightly lopsided shape — a blob, not an ellipse. */
private fun blob(centre: Offset, radiusX: Float, radiusY: Float): Path {
    val path = Path()
    val left = centre.x - radiusX
    val right = centre.x + radiusX
    val top = centre.y - radiusY
    val bottom = centre.y + radiusY
    val c = radiusX * 0.55f

    path.moveTo(centre.x, top)
    path.cubicTo(centre.x + c, top, right, centre.y - radiusY * 0.5f, right, centre.y)
    path.cubicTo(right, centre.y + radiusY * 0.5f, centre.x + c, bottom, centre.x, bottom)
    path.cubicTo(centre.x - c, bottom, left, centre.y + radiusY * 0.5f, left, centre.y)
    path.cubicTo(left, centre.y - radiusY * 0.5f, centre.x - c, top, centre.x, top)
    path.close()
    return path
}
