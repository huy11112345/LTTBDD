package com.example.myapplication

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.myapplication.ui.theme.MyApplicationTheme

internal val PrimaryBlue = Color(0xFF2196F3)
internal val CardLightBlue = Color(0xFFCCE4FB)
internal val CardLightPink = Color(0xFFF6C2C4)

sealed interface ScreenRoute {
    data object Welcome : ScreenRoute
    data object ComponentsList : ScreenRoute
    data object ExploreAll : ScreenRoute
    data class Detail(val id: String, val title: String) : ScreenRoute
}

data class ComponentEntry(
    val id: String,
    val title: String,
    val subtitle: String,
    val detailTitle: String = title
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MyApplicationTheme(darkTheme = false, dynamicColor = false) {
                UiComponentsApp()
            }
        }
    }
}

@Composable
fun UiComponentsApp() {
    val backStack = remember { mutableStateListOf<ScreenRoute>(ScreenRoute.Welcome) }
    val currentRoute = backStack.last()

    val navigateTo: (ScreenRoute) -> Unit = { route ->
        backStack.add(route)
    }
    val navigateBack: () -> Unit = {
        if (backStack.size > 1) {
            backStack.removeAt(backStack.lastIndex)
        }
    }

    BackHandler(enabled = backStack.size > 1) {
        navigateBack()
    }

    when (val route = currentRoute) {
        ScreenRoute.Welcome -> WelcomeScreen(
            onReadyClick = { navigateTo(ScreenRoute.ComponentsList) }
        )

        ScreenRoute.ComponentsList -> MainComponentsListScreen(
            onSelectComponent = { item ->
                navigateTo(ScreenRoute.Detail(id = item.id, title = item.detailTitle))
            },
            onExploreAllClick = {
                navigateTo(ScreenRoute.ExploreAll)
            }
        )

        ScreenRoute.ExploreAll -> ExploreAllComponentsScreen(
            onBack = navigateBack,
            onSelectComponent = { item ->
                navigateTo(ScreenRoute.Detail(id = item.id, title = item.detailTitle))
            }
        )

        is ScreenRoute.Detail -> DetailScreenContainer(
            title = route.title,
            onBack = navigateBack
        ) {
            RenderComponentDetail(componentId = route.id)
        }
    }
}

@Composable
private fun WelcomeScreen(onReadyClick: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .statusBarsPadding()
            .padding(horizontal = 28.dp, vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Spacer(modifier = Modifier.height(24.dp))

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            modifier = Modifier.fillMaxWidth()
        ) {
            JetpackComposeCubeLogo(modifier = Modifier.size(165.dp))

            Spacer(modifier = Modifier.height(32.dp))

            Text(
                text = "Jetpack Compose",
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold,
                color = Color(0xFF1E293B)
            )

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "Jetpack Compose is a modern UI toolkit for building native Android applications using a declarative programming approach.",
                fontSize = 13.sp,
                lineHeight = 19.sp,
                color = Color(0xFF64748B),
                textAlign = TextAlign.Center
            )
        }

        Button(
            onClick = onReadyClick,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            shape = RoundedCornerShape(25.dp),
            colors = ButtonDefaults.buttonColors(containerColor = PrimaryBlue)
        ) {
            Text(
                text = "I'm ready",
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color.White
            )
        }
    }
}

@Composable
private fun JetpackComposeCubeLogo(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val cx = w / 2f
        val cy = h / 2f
        val r = w * 0.46f
        val dx = r * 0.866f
        val dy = r * 0.5f

        val top = Offset(cx, cy - r)
        val topRight = Offset(cx + dx, cy - dy)
        val bottomRight = Offset(cx + dx, cy + dy)
        val bottom = Offset(cx, cy + r)
        val bottomLeft = Offset(cx - dx, cy + dy)
        val topLeft = Offset(cx - dx, cy - dy)
        val center = Offset(cx, cy)

        // Mặt trên màu xanh lá (#3DDC84)
        val greenFace = Path().apply {
            moveTo(top.x, top.y)
            lineTo(topRight.x, topRight.y)
            lineTo(center.x, center.y)
            lineTo(topLeft.x, topLeft.y)
            close()
        }
        drawPath(greenFace, color = Color(0xFF3DDC84))

        // Mặt trái màu xanh đen đậm (#073042)
        val darkFace = Path().apply {
            moveTo(topLeft.x, topLeft.y)
            lineTo(center.x, center.y)
            lineTo(bottom.x, bottom.y)
            lineTo(bottomLeft.x, bottomLeft.y)
            close()
        }
        drawPath(darkFace, color = Color(0xFF073042))

        // Mặt phải màu xanh dương (#4285F4)
        val blueFace = Path().apply {
            moveTo(center.x, center.y)
            lineTo(topRight.x, topRight.y)
            lineTo(bottomRight.x, bottomRight.y)
            lineTo(bottom.x, bottom.y)
            close()
        }
        drawPath(blueFace, color = Color(0xFF4285F4))

        // Khối lập phương trắng bên trong tạo hiệu ứng 3D
        val ir = r * 0.45f
        val idx = ir * 0.866f
        val idy = ir * 0.5f
        val iTop = Offset(cx, cy - ir)
        val iTopRight = Offset(cx + idx, cy - idy)
        val iBottomRight = Offset(cx + idx, cy + idy)
        val iBottom = Offset(cx, cy + ir)
        val iBottomLeft = Offset(cx - idx, cy + idy)
        val iTopLeft = Offset(cx - idx, cy - idy)

        val innerTop = Path().apply {
            moveTo(iTop.x, iTop.y)
            lineTo(iTopRight.x, iTopRight.y)
            lineTo(center.x, center.y)
            lineTo(iTopLeft.x, iTopLeft.y)
            close()
        }
        drawPath(innerTop, color = Color(0xFFE8F5E9))

        val innerLeft = Path().apply {
            moveTo(iTopLeft.x, iTopLeft.y)
            lineTo(center.x, center.y)
            lineTo(iBottom.x, iBottom.y)
            lineTo(iBottomLeft.x, iBottomLeft.y)
            close()
        }
        drawPath(innerLeft, color = Color.White)

        val innerRight = Path().apply {
            moveTo(center.x, center.y)
            lineTo(iTopRight.x, iTopRight.y)
            lineTo(iBottomRight.x, iBottomRight.y)
            lineTo(iBottom.x, iBottom.y)
            close()
        }
        drawPath(innerRight, color = Color(0xFFBBDEFB))
    }
}

@Composable
private fun MainComponentsListScreen(
    onSelectComponent: (ComponentEntry) -> Unit,
    onExploreAllClick: () -> Unit
) {
    val displayItems = listOf(
        ComponentEntry("Text", "Text", "Displays text", "Text Detail"),
        ComponentEntry("Image", "Image", "Displays an image", "Images")
    )
    val inputItems = listOf(
        ComponentEntry("TextField", "TextField", "Input field for text", "TextField"),
        ComponentEntry("PasswordField", "PasswordField", "Input field for passwords", "PasswordField")
    )
    val layoutItems = listOf(
        ComponentEntry("Column", "Column", "Arranges elements vertically", "Column Layout"),
        ComponentEntry("Row", "Row", "Arranges elements horizontally", "Row Layout")
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .statusBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 18.dp, vertical = 14.dp)
    ) {
        Text(
            text = "UI Components List",
            modifier = Modifier.fillMaxWidth(),
            textAlign = TextAlign.Center,
            color = PrimaryBlue,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(18.dp))

        ComponentSection(
            sectionTitle = "Display",
            items = displayItems,
            onSelect = onSelectComponent
        )

        Spacer(modifier = Modifier.height(14.dp))

        ComponentSection(
            sectionTitle = "Input",
            items = inputItems,
            onSelect = onSelectComponent
        )

        Spacer(modifier = Modifier.height(14.dp))

        ComponentSection(
            sectionTitle = "Layout",
            items = layoutItems,
            onSelect = onSelectComponent
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Thẻ màu hồng "Tự tìm hiểu" theo mẫu Slide 63 -> mở toàn bộ thành phần UI cơ bản (Slide 64)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(10.dp))
                .background(CardLightPink)
                .clickable { onExploreAllClick() }
                .padding(horizontal = 14.dp, vertical = 12.dp)
        ) {
            Column {
                Text(
                    text = "Tự tìm hiểu",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1E293B)
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Tìm ra tất cả các thành phần UI Cơ bản",
                    fontSize = 13.sp,
                    color = Color(0xFF334155)
                )
            }
        }

        Spacer(modifier = Modifier.height(16.dp))
    }
}

@Composable
private fun ExploreAllComponentsScreen(
    onBack: () -> Unit,
    onSelectComponent: (ComponentEntry) -> Unit
) {
    val sections = listOf(
        "Display" to listOf(
            ComponentEntry("Text", "Text", "Displays text", "Text Detail"),
            ComponentEntry("Image", "Image", "Displays an image", "Images")
        ),
        "Input" to listOf(
            ComponentEntry("TextField", "TextField", "Input field for text", "TextField"),
            ComponentEntry("PasswordField", "PasswordField", "Input field for passwords", "PasswordField"),
            ComponentEntry("Toggle", "Toggle", "On/off switch", "Toggle"),
            ComponentEntry("Slider", "Slider", "Selects a value from a range", "Slider"),
            ComponentEntry("DatePicker", "DatePicker", "Selects a date and time", "DatePicker")
        ),
        "Layout" to listOf(
            ComponentEntry("Column", "Column", "Arranges elements vertically", "Column Layout"),
            ComponentEntry("Row", "Row", "Arranges elements horizontally", "Row Layout")
        ),
        "Selection" to listOf(
            ComponentEntry("Button", "Button", "Triggers an action when tapped", "Button"),
            ComponentEntry("Checkbox", "Checkbox", "Selects one or multiple options", "Checkbox"),
            ComponentEntry("RadioButton", "RadioButton", "Selects a single option", "RadioButton"),
            ComponentEntry("Picker", "Picker", "Selects a value from a list", "Picker")
        ),
        "Navigation" to listOf(
            ComponentEntry("NavigationView", "NavigationView", "Navigation container with title and back button", "NavigationView"),
            ComponentEntry("TabBar", "TabBar", "Switches between main sections", "TabBar"),
            ComponentEntry("Menu", "Menu", "Shows a menu with multiple actions", "Menu")
        ),
        "Content" to listOf(
            ComponentEntry("List", "List", "Displays a list of items", "List"),
            ComponentEntry("Card", "Card", "Container with content and style", "Card"),
            ComponentEntry("Divider", "Divider", "Separates content into sections", "Divider")
        )
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .statusBarsPadding()
    ) {
        TopNavigationHeader(
            title = "Tất cả UI Cơ bản",
            onBack = onBack
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 18.dp, vertical = 8.dp)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(CardLightPink)
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Column {
                    Text(
                        text = "Tự tìm hiểu",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1E293B)
                    )
                    Text(
                        text = "Tìm ra tất cả các thành phần UI Cơ bản (bấm vào từng mục để xem demo)",
                        fontSize = 13.sp,
                        color = Color(0xFF334155)
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            for ((sectionTitle, items) in sections) {
                ComponentSection(
                    sectionTitle = sectionTitle,
                    items = items,
                    onSelect = onSelectComponent
                )
                Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}

@Composable
private fun ComponentSection(
    sectionTitle: String,
    items: List<ComponentEntry>,
    onSelect: (ComponentEntry) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text = sectionTitle,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF1E293B)
        )

        Spacer(modifier = Modifier.height(6.dp))

        for (item in items) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(CardLightBlue)
                    .clickable { onSelect(item) }
                    .padding(horizontal = 14.dp, vertical = 11.dp)
            ) {
                Column {
                    Text(
                        text = item.title,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF1E293B)
                    )
                    Text(
                        text = item.subtitle,
                        fontSize = 13.sp,
                        color = Color(0xFF334155)
                    )
                }
            }
        }
    }
}

@Composable
internal fun TopNavigationHeader(
    title: String,
    onBack: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 12.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(36.dp)
                .clip(RoundedCornerShape(8.dp))
                .clickable { onBack() },
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "‹",
                fontSize = 30.sp,
                color = PrimaryBlue,
                fontWeight = FontWeight.Light
            )
        }

        Text(
            text = title,
            modifier = Modifier.weight(1f),
            textAlign = TextAlign.Center,
            color = PrimaryBlue,
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.width(36.dp))
    }
}

@Composable
private fun DetailScreenContainer(
    title: String,
    onBack: () -> Unit,
    content: @Composable () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .statusBarsPadding()
    ) {
        TopNavigationHeader(
            title = title,
            onBack = onBack
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp, vertical = 12.dp),
            contentAlignment = Alignment.Center
        ) {
            content()
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun UiComponentsAppPreview() {
    MyApplicationTheme(darkTheme = false, dynamicColor = false) {
        UiComponentsApp()
    }
}
