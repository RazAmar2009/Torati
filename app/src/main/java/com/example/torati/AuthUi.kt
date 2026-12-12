package com.example.torati

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

val Navy = Color(0xFF0A1222)
val Gold = Color(0xFFD4A65A)
val GoldLight = Color(0xFFEBCB8B)
val GoldDark = Color(0xFFB0823A)
val Cream = Color(0xFFF3EDE2)
val Muted = Color(0xFFADA79B)
val ErrorRed = Color(0xFFFF8A80)
private val FieldBg = Color(0xCC151E31)
private val FieldBorder = Color(0x40FFFFFF)

data class StatusMessage(val text: String, val isError: Boolean = true)

/** Dark navy background with a soft gold glow; scrolls when the keyboard opens. */
@Composable
fun AuthBackground(content: @Composable ColumnScope.() -> Unit) {
    Box(Modifier.fillMaxSize().background(Navy)) {
        // Want the Torah-scroll photo from your design? Put it in res/drawable/auth_bg.jpg and uncomment:
        // Image(painterResource(R.drawable.auth_bg), null, Modifier.fillMaxSize(), contentScale = androidx.compose.ui.layout.ContentScale.Crop)
        Box(
            Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(Navy.copy(alpha = 0.55f), Navy.copy(alpha = 0.85f), Navy)))
                .drawBehind {
                    drawRect(
                        Brush.radialGradient(
                            listOf(Gold.copy(alpha = 0.16f), Color.Transparent),
                            center = Offset(size.width / 2, size.height * 0.15f),
                            radius = size.width,
                        )
                    )
                }
        )
        Column(
            modifier = Modifier
                .fillMaxSize()
                .systemBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 28.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            content = content,
        )
    }
}

@Composable
fun AppHeader() {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Image(
            painterResource(R.drawable.ic_book_logo),
            contentDescription = null,
            modifier = Modifier.size(width = 120.dp, height = 82.dp),
        )
        Text("תורתי", color = Gold, fontSize = 64.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Serif)
        Text("ללמוד • להתחזק • להתקדם", color = Gold, fontSize = 18.sp)
        Spacer(Modifier.height(14.dp))
        OrnamentDivider()
    }
}

@Composable
private fun OrnamentDivider() {
    // Layout is RTL, so the first line is on the right
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.width(90.dp).height(1.dp).background(Brush.horizontalGradient(listOf(Gold, Color.Transparent))))
        Box(Modifier.padding(horizontal = 8.dp).size(8.dp).rotate(45f).background(Gold))
        Box(Modifier.width(90.dp).height(1.dp).background(Brush.horizontalGradient(listOf(Color.Transparent, Gold))))
    }
}

@Composable
fun AuthTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    icon: ImageVector,
    keyboardType: KeyboardType = KeyboardType.Text,
    isPassword: Boolean = false,
    imeAction: ImeAction = ImeAction.Next,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
        placeholder = { Text(placeholder) },
        leadingIcon = { Icon(icon, contentDescription = null) },
        singleLine = true,
        shape = RoundedCornerShape(50),
        visualTransformation = if (isPassword) PasswordVisualTransformation() else VisualTransformation.None,
        keyboardOptions = KeyboardOptions(
            keyboardType = if (isPassword) KeyboardType.Password else keyboardType,
            imeAction = imeAction,
        ),
        colors = OutlinedTextFieldDefaults.colors(
            focusedTextColor = Cream,
            unfocusedTextColor = Cream,
            focusedContainerColor = FieldBg,
            unfocusedContainerColor = FieldBg,
            focusedBorderColor = Gold,
            unfocusedBorderColor = FieldBorder,
            cursorColor = Gold,
            focusedLeadingIconColor = Gold,
            unfocusedLeadingIconColor = Muted,
            focusedPlaceholderColor = Muted,
            unfocusedPlaceholderColor = Muted,
        ),
    )
}

@Composable
fun GoldButton(text: String, loading: Boolean = false, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(58.dp)
            .clip(RoundedCornerShape(50))
            .background(Brush.verticalGradient(listOf(GoldLight, Gold, GoldDark)))
            .clickable(enabled = !loading, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        if (loading) {
            CircularProgressIndicator(Modifier.size(26.dp), color = Navy, strokeWidth = 3.dp)
        } else {
            Text(text, color = Navy, fontSize = 19.sp, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable

fun LinkText(text: String, color: Color = Gold, onClick: () -> Unit) {
    Text(
        text,
        color = color,
        fontSize = 16.sp,
        textDecoration = TextDecoration.Underline,
        modifier = Modifier.clickable(onClick = onClick).padding(4.dp),
    )
}

@Composable
fun StatusText(message: StatusMessage?) {
    if (message == null) return
    Text(
        message.text,
        color = if (message.isError) ErrorRed else GoldLight,
        fontSize = 14.sp,
        textAlign = TextAlign.Center,
        modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
    )
}