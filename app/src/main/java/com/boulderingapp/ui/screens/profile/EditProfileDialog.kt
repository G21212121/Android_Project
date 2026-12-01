package com.boulderingapp.ui.screens.profile

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.boulderingapp.R

private val EditDialogBg = Color(0xFF2B2B2B)
private val EditDialogBorder = Color(0xFF555555)
private val CloseRed = Color(0xFFA81212)
private val ActionButtonGrey = Color(0xFFE0E0E0)
private val ActionButtonText = Color(0xFF1A1A1A)

@Composable
fun EditProfileDialog(
    avatarUrl: String?,
    onDismiss: () -> Unit,
    onAvatarSelected: (String) -> Unit,
    onResetAvatarClick: () -> Unit,
    onChangeNameClick: () -> Unit,
    onChangeEmailClick: () -> Unit,
    onChangePasswordClick: () -> Unit
) {
    // Systemowy selektor zdjęć (galeria) — zwraca Uri wybranego obrazu
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            onAvatarSelected(uri.toString())
        }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 36.dp),
            shape = RoundedCornerShape(20.dp),
            color = EditDialogBg,
            border = BorderStroke(1.dp, EditDialogBorder)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp)
            ) {
                // Czerwony przycisk "X" w prawym górnym rogu
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(CloseRed)
                        .clickable(onClick = onDismiss),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close edit profile",
                        tint = Color.White,
                        modifier = Modifier.size(18.dp)
                    )
                }

                // Główna zawartość popoutu
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Aktualny avatar (lub default_avatar.png, jeśli brak)
                    AsyncImage(
                        model = avatarUrl,
                        contentDescription = "Current Avatar",
                        placeholder = painterResource(id = R.drawable.default_avatar),
                        error = painterResource(id = R.drawable.default_avatar),
                        fallback = painterResource(id = R.drawable.default_avatar),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(116.dp)
                            .clip(CircleShape)
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // Lewy przycisk: RESET AVATAR
                        Button(
                            onClick = onResetAvatarClick,
                            enabled = avatarUrl != null,
                            modifier = Modifier
                                .weight(1f)
                                .height(38.dp),
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF444444),
                                contentColor = Color.White,
                                disabledContainerColor = Color(0xFF353535),
                                disabledContentColor = Color(0xFF777777)
                            ),
                            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "RESET AVATAR",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                        }

                        // Prawy przycisk: CHANGE AVATAR
                        Button(
                            onClick = {
                                photoPickerLauncher.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(38.dp),
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = ActionButtonGrey,
                                contentColor = ActionButtonText
                            ),
                            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "CHANGE AVATAR",
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(22.dp))

                    // Przyciski akcji na pełną szerokość
                    EditProfileActionButton(
                        text = "CHANGE NAME",
                        onClick = onChangeNameClick
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    EditProfileActionButton(
                        text = "CHANGE EMAIL",
                        onClick = onChangeEmailClick
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    EditProfileActionButton(
                        text = "CHANGE PASSWORD",
                        onClick = onChangePasswordClick
                    )
                }
            }
        }
    }
}

@Composable
private fun EditProfileActionButton(
    text: String,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(44.dp),
        shape = RoundedCornerShape(8.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = ActionButtonGrey,
            contentColor = ActionButtonText
        )
    ) {
        Text(
            text = text,
            fontSize = 14.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun EditProfileDialogPreview() {
    EditProfileDialog(
        avatarUrl = null,
        onDismiss = {},
        onAvatarSelected = {},
        onResetAvatarClick = {},
        onChangeNameClick = {},
        onChangeEmailClick = {},
        onChangePasswordClick = {}
    )
}