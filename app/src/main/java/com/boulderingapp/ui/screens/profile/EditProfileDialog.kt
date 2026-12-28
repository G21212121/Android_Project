package com.boulderingapp.ui.screens.profile

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.boulderingapp.R
import com.boulderingapp.data.local.storage.LocalMediaStorage
import com.boulderingapp.ui.theme.BoulderingButtonDefaults
import com.boulderingapp.ui.theme.BoulderingTheme
import kotlinx.coroutines.launch

@Composable
fun EditProfileDialog(
    currentName: String,
    email: String = "",
    avatarUrl: String?,
    bodyWeightKg: Float? = null,
    onDismiss: () -> Unit,
    onAvatarSelected: (String) -> Unit,
    onResetAvatarClick: () -> Unit,
    onNameSaved: (String) -> Unit,
    onBodyWeightSaved: (Float?) -> Unit = {},
    onChangeEmailClick: () -> Unit,
    onChangePasswordClick: () -> Unit
) {
    val colors = BoulderingTheme.colors
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    // Systemowy selektor zdjęć (galeria) — kopiuje obraz do pamięci wewnętrznej aplikacji
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            coroutineScope.launch {
                val persistedUri = LocalMediaStorage.persistAvatar(context, uri)
                onAvatarSelected(persistedUri)
            }
        }
    }
    var isEditingName by remember { mutableStateOf(false) }
    var editedName by remember(currentName) { mutableStateOf(currentName) }
    var isEditingBodyWeight by remember { mutableStateOf(false) }
    var editedBodyWeight by remember(bodyWeightKg) {
        mutableStateOf(formatBodyWeightInput(bodyWeightKg))
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .imePadding()
                .padding(horizontal = 24.dp, vertical = 16.dp)
                .widthIn(max = 420.dp)
                .fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            color = colors.dialogContainer,
            border = BorderStroke(1.dp, colors.dialogBorder)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp)
            ) {
                // Czerwony przycisk "X" w prawym górnym rogu
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(colors.dangerContainer)
                        .clickable(onClick = onDismiss),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close edit profile",
                        tint = colors.dangerContent,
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

                    Spacer(modifier = Modifier.height(10.dp))

                    Text(
                        text = currentName,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = colors.textPrimary,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    if (email.isNotBlank()) {
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = email,
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.textMuted,
                            textAlign = TextAlign.Center,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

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
                                .heightIn(min = 38.dp),
                            shape = RoundedCornerShape(8.dp),
                            colors = BoulderingButtonDefaults.secondaryActionColors(),
                            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "RESET AVATAR",
                                style = MaterialTheme.typography.labelSmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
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
                                .heightIn(min = 38.dp),
                            shape = RoundedCornerShape(8.dp),
                            colors = BoulderingButtonDefaults.primaryActionColors(),
                            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "CHANGE AVATAR",
                                style = MaterialTheme.typography.labelSmall,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(22.dp))

                    // Przyciski akcji na pełną szerokość
                    if (!isEditingName) {
                        // Tryb podglądu: aktualny nick + mały przycisk edycji po prawej
                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp),
                            shape = RoundedCornerShape(10.dp),
                            color = colors.dialogContainer,
                            border = BorderStroke(1.dp, colors.dialogBorder)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(start = 14.dp, end = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = currentName,
                                    color = colors.textPrimary,
                                    style = MaterialTheme.typography.titleSmall,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                IconButton(
                                    onClick = {
                                        editedName = currentName
                                        isEditingName = true
                                    },
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Edit,
                                        contentDescription = "Edit name",
                                        tint = colors.primaryButtonContainer,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    } else {
                        // Tryb edycji: pole tekstowe + zatwierdź (✓) i anuluj (✕)
                        val canSave = editedName.isNotBlank()

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            OutlinedTextField(
                                value = editedName,
                                onValueChange = { editedName = it },
                                singleLine = true,
                                placeholder = {
                                    Text(
                                        text = "Username",
                                        color = colors.textHint,
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                },
                                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                                keyboardActions = KeyboardActions(
                                    onDone = {
                                        if (canSave) {
                                            onNameSaved(editedName.trim())
                                            isEditingName = false
                                        }
                                    }
                                ),
                                shape = RoundedCornerShape(10.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = colors.textPrimary,
                                    unfocusedTextColor = colors.textPrimary,
                                    focusedContainerColor = colors.dialogContainer,
                                    unfocusedContainerColor = colors.dialogContainer,
                                    focusedBorderColor = colors.primaryButtonContainer,
                                    unfocusedBorderColor = colors.dialogBorder,
                                    cursorColor = colors.textPrimary
                                ),
                                modifier = Modifier.weight(1f)
                            )

                            IconButton(
                                onClick = {
                                    onNameSaved(editedName.trim())
                                    isEditingName = false
                                },
                                enabled = canSave,
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = "Save name",
                                    tint = if (canSave) colors.successText else colors.disabledIcon,
                                    modifier = Modifier.size(20.dp)
                                )
                            }

                            IconButton(
                                onClick = {
                                    editedName = currentName
                                    isEditingName = false
                                },
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Cancel editing",
                                    tint = colors.textHint,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Wiersz Body Weight (BW)
                    if (!isEditingBodyWeight) {
                        val bwDisplay = bodyWeightKg?.let {
                            "Body weight (BW): ${formatBodyWeightInput(it)} kg"
                        } ?: "Body weight (BW): Not set"

                        Surface(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp),
                            shape = RoundedCornerShape(10.dp),
                            color = colors.dialogContainer,
                            border = BorderStroke(1.dp, colors.dialogBorder)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .padding(start = 14.dp, end = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = bwDisplay,
                                    color = if (bodyWeightKg != null) colors.textPrimary else colors.textMuted,
                                    style = MaterialTheme.typography.titleSmall,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                IconButton(
                                    onClick = {
                                        editedBodyWeight = formatBodyWeightInput(bodyWeightKg)
                                        isEditingBodyWeight = true
                                    },
                                    modifier = Modifier.size(36.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Edit,
                                        contentDescription = "Edit body weight",
                                        tint = colors.primaryButtonContainer,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    } else {
                        val parsedWeight = editedBodyWeight.trim().replace(',', '.').toFloatOrNull()
                        val canSaveBw = editedBodyWeight.isBlank() ||
                            (parsedWeight != null && parsedWeight in 20f..250f)

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            OutlinedTextField(
                                value = editedBodyWeight,
                                onValueChange = { input ->
                                    val normalized = input.replace(',', '.')
                                    if (normalized.isEmpty() || normalized.matches(Regex("^\\d{0,3}(\\.\\d?)?$"))) {
                                        editedBodyWeight = normalized
                                    }
                                },
                                singleLine = true,
                                placeholder = {
                                    Text(
                                        text = "Body weight (kg)",
                                        color = colors.textHint,
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                },
                                suffix = {
                                    Text(
                                        text = "kg",
                                        color = colors.textMuted,
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                },
                                keyboardOptions = KeyboardOptions(
                                    keyboardType = KeyboardType.Decimal,
                                    imeAction = ImeAction.Done
                                ),
                                keyboardActions = KeyboardActions(
                                    onDone = {
                                        if (canSaveBw) {
                                            onBodyWeightSaved(
                                                if (editedBodyWeight.isBlank()) null else parsedWeight
                                            )
                                            isEditingBodyWeight = false
                                        }
                                    }
                                ),
                                shape = RoundedCornerShape(10.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedTextColor = colors.textPrimary,
                                    unfocusedTextColor = colors.textPrimary,
                                    focusedContainerColor = colors.dialogContainer,
                                    unfocusedContainerColor = colors.dialogContainer,
                                    focusedBorderColor = colors.primaryButtonContainer,
                                    unfocusedBorderColor = colors.dialogBorder,
                                    cursorColor = colors.textPrimary
                                ),
                                modifier = Modifier.weight(1f)
                            )

                            IconButton(
                                onClick = {
                                    onBodyWeightSaved(
                                        if (editedBodyWeight.isBlank()) null else parsedWeight
                                    )
                                    isEditingBodyWeight = false
                                },
                                enabled = canSaveBw,
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Check,
                                    contentDescription = "Save body weight",
                                    tint = if (canSaveBw) colors.successText else colors.disabledIcon,
                                    modifier = Modifier.size(20.dp)
                                )
                            }

                            IconButton(
                                onClick = {
                                    editedBodyWeight = formatBodyWeightInput(bodyWeightKg)
                                    isEditingBodyWeight = false
                                },
                                modifier = Modifier.size(36.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Close,
                                    contentDescription = "Cancel editing body weight",
                                    tint = colors.textHint,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }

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

private fun formatBodyWeightInput(bodyWeightKg: Float?): String = when {
    bodyWeightKg == null -> ""
    bodyWeightKg % 1f == 0f -> bodyWeightKg.toInt().toString()
    else -> "%.1f".format(bodyWeightKg)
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
            .heightIn(min = 44.dp),
        shape = RoundedCornerShape(8.dp),
        colors = BoulderingButtonDefaults.primaryActionColors()
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge
        )
    }
}

/*@Preview(showBackground = true, showSystemUi = true)
@Composable
fun EditProfileDialogPreview() {
    EditProfileDialog(
        currentName = ,
        avatarUrl = null,
        onDismiss = {},
        onAvatarSelected = {},
        onResetAvatarClick = {},
        onChangeNameClick = {},
        onChangeEmailClick = {},
        onChangePasswordClick = {}
    )
}*/
