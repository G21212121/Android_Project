package com.boulderingapp.ui.screens.auth.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.boulderingapp.R
import com.boulderingapp.ui.theme.BoulderingButtonDefaults
import com.boulderingapp.ui.theme.BoulderingTheme

// --- Logo na górze ---
@Composable
fun HeaderLogo(
    modifier: Modifier = Modifier
) {
    val colors = BoulderingTheme.colors

    Box(
        modifier = modifier
            .padding(top = 40.dp)
            .size(200.dp)
            .border(width = 3.dp, color = colors.authLogoBorder, shape = CircleShape)
            .padding(3.dp)
            .clip(CircleShape),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(id = R.drawable.boulder_logo),
            contentDescription = "Climber Logo",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
    }
}

// --- Tekst na falach z białą obwódką ---
@Composable
fun OutlinedAuthText(
    text: String,
    modifier: Modifier = Modifier,
    style: TextStyle = LocalTextStyle.current,
    textColor: Color = BoulderingTheme.colors.authAccent,
    outlineColor: Color = BoulderingTheme.colors.authTextOutline,
    outlineWidth: Dp = 0.75.dp,
    textAlign: TextAlign = TextAlign.Unspecified
) {
    val strokeWidthPx = with(LocalDensity.current) { outlineWidth.toPx() }

    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            color = outlineColor,
            textAlign = textAlign,
            style = style.copy(
                drawStyle = Stroke(
                    width = strokeWidthPx,
                    join = StrokeJoin.Round
                )
            )
        )
        Text(
            text = text,
            color = textColor,
            textAlign = textAlign,
            style = style
        )
    }
}

// --- Przycisk ---
@Composable
fun CustomButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
        .fillMaxWidth(0.65f)
        .widthIn(max = 320.dp)
        .heightIn(min = 48.dp),
    contentPadding: PaddingValues = ButtonDefaults.ContentPadding
) {
    Button(
        onClick = onClick,
        colors = BoulderingButtonDefaults.authColors(),
        shape = RoundedCornerShape(12.dp),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 2.dp),
        contentPadding = contentPadding,
        modifier = modifier
    ) {
        Text(
            text = text,
            style = BoulderingTheme.textStyles.authButton,
            textAlign = TextAlign.Center
        )
    }
}

// --- Pole tekstowe ---
@Composable
fun CustomTextField(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    isPassword: Boolean = false,
    modifier: Modifier = Modifier
        .fillMaxWidth(0.75f)
        .widthIn(max = 360.dp)
        .heightIn(min = 52.dp)
) {
    val colors = BoulderingTheme.colors
    TextField(
        value = value,
        onValueChange = onValueChange,
        placeholder = { Text(text = placeholder, color = colors.authInputPlaceholder) },
        singleLine = true,
        visualTransformation = if (isPassword) PasswordVisualTransformation() else VisualTransformation.None,
        colors = TextFieldDefaults.colors(
            focusedContainerColor = colors.authInputContainer,
            unfocusedContainerColor = colors.authInputContainer,
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent,
            focusedTextColor = colors.authInputText,
            unfocusedTextColor = colors.authInputText
        ),
        shape = RoundedCornerShape(10.dp),
        modifier = modifier
    )
}
