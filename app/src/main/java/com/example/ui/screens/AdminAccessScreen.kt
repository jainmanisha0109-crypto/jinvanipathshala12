package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.SacredCard
import com.example.ui.theme.CardBorderWarm
import com.example.ui.theme.CormorantGaramondFontFamily
import com.example.ui.theme.DeepInk
import com.example.ui.theme.ErrorCrimson
import com.example.ui.theme.ErrorCrimsonBg
import com.example.ui.theme.GoldAccent
import com.example.ui.theme.GoldPillBg
import com.example.ui.theme.MutedStone
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SaffronPrimary
import com.example.ui.theme.SaffronSoftTile

const val ROUTE_ADMIN = "/admin"

@Composable
fun AdminAccessDeniedScreen(
    signedInEmail: String,
    userRole: String,
    onBack: () -> Unit,
    onSwitchAccount: () -> Unit
) {
    BackHandler(onBack = onBack)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 18.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                color = PureWhite,
                shape = RoundedCornerShape(50),
                border = BorderStroke(1.dp, CardBorderWarm),
                modifier = Modifier
                    .defaultMinSize(minHeight = 44.dp)
                    .clip(RoundedCornerShape(50))
                    .clickable(onClick = onBack)
                    .testTag("admin_denied_back_button")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = DeepInk,
                        modifier = Modifier.size(18.dp)
                    )
                    Text("Back", fontWeight = FontWeight.Bold, color = DeepInk, fontSize = 14.sp)
                }
            }

            Surface(
                color = GoldPillBg,
                shape = RoundedCornerShape(50),
                border = BorderStroke(1.dp, CardBorderWarm)
            ) {
                Text(
                    text = ROUTE_ADMIN,
                    color = GoldAccent,
                    fontWeight = FontWeight.Bold,
                    fontSize = 12.sp,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        SacredCard(modifier = Modifier.testTag("admin_access_restricted_card")) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(26.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(72.dp)
                        .clip(CircleShape)
                        .background(ErrorCrimsonBg),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Lock,
                        contentDescription = "Admin Access Restricted",
                        tint = ErrorCrimson,
                        modifier = Modifier.size(34.dp)
                    )
                }

                Text(
                    text = "Admin Access Required",
                    fontFamily = CormorantGaramondFontFamily,
                    fontWeight = FontWeight.Bold,
                    fontSize = 28.sp,
                    color = DeepInk,
                    textAlign = TextAlign.Center
                )

                Text(
                    text = "Only verified administrator profiles can view or edit content in the Admin Dashboard.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MutedStone,
                    textAlign = TextAlign.Center
                )

                Surface(
                    color = SaffronSoftTile,
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, CardBorderWarm),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.AdminPanelSettings,
                                contentDescription = null,
                                tint = GoldAccent,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "Current Profile Role: ${userRole.uppercase()}",
                                fontWeight = FontWeight.Bold,
                                color = DeepInk,
                                fontSize = 13.sp
                            )
                        }
                        if (signedInEmail.isNotBlank()) {
                            Text(
                                text = signedInEmail,
                                style = MaterialTheme.typography.bodySmall,
                                color = MutedStone
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                Button(
                    onClick = onSwitchAccount,
                    shape = RoundedCornerShape(50),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = SaffronPrimary,
                        contentColor = PureWhite
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("admin_switch_account_button")
                ) {
                    Icon(Icons.Filled.SwapHoriz, contentDescription = null, modifier = Modifier.size(19.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Sign In with Admin Google Account", fontWeight = FontWeight.Bold)
                }

                OutlinedButton(
                    onClick = onBack,
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, CardBorderWarm),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                ) {
                    Text("Return to Jin Vani Pathshala", color = DeepInk, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
