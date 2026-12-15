package com.boulderingapp.ui.screens.profile.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.boulderingapp.R
import com.boulderingapp.ui.theme.BoulderingAppTheme
import com.boulderingapp.ui.theme.BoulderingButtonDefaults
import com.boulderingapp.ui.theme.BoulderingTheme

@Composable
fun ProfileHeaderCard(
    username: String,
    avatarUrl: String?,
    highestGrade: String,
    onEditProfileClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = BoulderingTheme.colors

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(colors.cardContainer)
            .padding(vertical = 28.dp, horizontal = 16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Avatar z nachodzącą od dołu czerwoną pigułką ze stopniem
        Box(
            modifier = Modifier.padding(bottom = 12.dp),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(164.dp)
                    .clip(CircleShape)
                    .background(colors.avatarRing),
                contentAlignment = Alignment.Center
            ) {
                AsyncImage(
                    model = avatarUrl,
                    contentDescription = "User Avatar",
                    placeholder = painterResource(id = R.drawable.default_avatar),
                    error = painterResource(id = R.drawable.default_avatar),
                    fallback = painterResource(id = R.drawable.default_avatar),
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(164.dp)
                        .clip(CircleShape)
                )
            }

            if (highestGrade.isNotBlank()) {
                Surface(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .offset(y = 12.dp),
                    color = colors.gradeBadgeContainer,
                    shape = CircleShape
                ) {
                    Text(
                        text = highestGrade,
                        color = colors.gradeBadgeContent,
                        style = BoulderingTheme.textStyles.gradeBadge,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        Text(
            text = username,
            color = colors.textUsername,
            style = MaterialTheme.typography.titleLarge
        )

        Spacer(modifier = Modifier.height(14.dp))

        Button(
            onClick = onEditProfileClick,
            shape = RoundedCornerShape(8.dp),
            colors = BoulderingButtonDefaults.surfaceActionColors(),
            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 8.dp)
        ) {
            Text(
                text = "EDIT PROFILE",
                style = MaterialTheme.typography.labelMedium
            )
        }
    }
}

@Preview(showBackground = true, name = "Dark")
@Composable
private fun ProfileHeaderCardDarkPreview() {
    BoulderingAppTheme(darkTheme = true) {
        ProfileHeaderCard(
            username = "Profile name",
            avatarUrl = null,
            highestGrade = "6B",
            onEditProfileClick = {}
        )
    }
}

@Preview(showBackground = true, name = "Light")
@Composable
private fun ProfileHeaderCardLightPreview() {
    BoulderingAppTheme(darkTheme = false) {
        ProfileHeaderCard(
            username = "Profile name",
            avatarUrl = null,
            highestGrade = "6B",
            onEditProfileClick = {}
        )
    }
}
