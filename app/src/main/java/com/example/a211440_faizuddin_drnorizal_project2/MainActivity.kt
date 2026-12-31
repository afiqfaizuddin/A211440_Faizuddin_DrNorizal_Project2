package com.example.a211440_faizuddin_drnorizal_project2

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.Image
import androidx.compose.foundation.horizontalScroll
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.ui.draw.rotate
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.a211440_faizuddin_drnorizal_project2.ui.theme.A211440_Faizuddin_DrNorizal_Project2Theme


private val Mint = Color(0xFFE1F1E8)
private val Cream = Color(0xFFFFF5D7)
private val PaleBlue = Color(0xFFE3F1FC)
private val PalePurple = Color(0xFFF0E9F7)
private val Ink = Color(0xFF17352F)



class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        setContent {
            val ecoFindViewModel: EcoFindViewModel = viewModel()
            val userData by ecoFindViewModel.userData.collectAsState()

            A211440_Faizuddin_DrNorizal_Project2Theme(
                darkTheme = userData.darkMode
            ) {
                EcoFindApp(ecoFindViewModel)
            }
        }
    }
}

@Composable
fun EcoFindScreen(
    userData: UserData,
    onFindCentres: () -> Unit = {},
    onGuide: () -> Unit = {},
    onRecyclingValue: () -> Unit = {},
    onReportIssue: () -> Unit = {},
    onMyCentres: () -> Unit = {},
    onCommunity: () -> Unit = {},
    centresState: CentresState = CentresState.Idle
) {
    val nearest = (centresState as? CentresState.Ready)?.centres?.firstOrNull()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.inversePrimary)
    ){
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
        ) {

            Column(
                modifier = Modifier.padding(
                    start = 22.dp,
                    end = 22.dp,
                    bottom = 18.dp
                )
            ) {
                Spacer(Modifier.height(18.dp))

                    Text(
                        "Good morning, ${userData.userName}!",
                        fontSize = 22.sp,
                        color = MaterialTheme.colorScheme.primary
                    )

                Spacer(Modifier.height(4.dp))

                Text(
                    "Let's build a\ngreener tomorrow.",
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )

                Spacer(Modifier.height(18.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(32.dp))
                        .background(MaterialTheme.colorScheme.background)
                        .padding(16.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Image(
                            painter = painterResource(id = R.drawable.loc_pin),
                            contentDescription = "location pin",
                            modifier = Modifier.size(40.dp),
                            contentScale = ContentScale.Fit
                        )
                        Text(
                            text = if (userData.userState.isEmpty()) {
                                "Select your state"
                            } else {
                                "${userData.userState}, Malaysia"
                            },
                            modifier = Modifier
                                .weight(1f)
                                .padding(start = 12.dp),
                            fontSize = 18.sp,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                    }
                }
            }


            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(topStart = 25.dp, topEnd = 25.dp))
                    .background(MaterialTheme.colorScheme.background)
                    .padding(20.dp)
            ) {
                Text(
                    "What would you like to do?",
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )

                Spacer(Modifier.height(16.dp))


                val actions = listOf(
                    HomeAction("📍", "Find Centres", "Locate recycling centres", PaleBlue, onFindCentres),
                    HomeAction("⭐", "My Centres", "Saved and visited", Cream, onMyCentres),
                    HomeAction("♻️", "Recycle Guide", "Learn what you can recycle", PalePurple, onGuide),
                    HomeAction("🧮", "Recycling Value", "Check item value", Mint, onRecyclingValue),
                    HomeAction("📣", "Report an Issue", "Help keep the city clean", Cream, onReportIssue),
                    HomeAction("🌍", "Community", "See shared posts", PaleBlue, onCommunity)
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ){
                    actions.forEach {action ->
                        ActionCard(
                            emoji = action.emoji,
                            title = action.title,
                            subtitle = action.subtitle,
                            color = action.color,
                            onClick = action.onClick
                        )
                    }
                }

                Spacer(Modifier.height(24.dp))

                Column {
                    ImpactCard(
                        totalRecycled = userData.totalRecycled,
                        totalVisits = userData.totalVisits,
                        totalEarned = userData.totalEarned
                    )
                }

                Spacer(Modifier.height(26.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Nearest Recycling Centre",
                        modifier = Modifier.weight(1f),
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        "View all  ›",
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable { onFindCentres() }
                            .padding(4.dp),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }

                Spacer(Modifier.height(14.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(MaterialTheme.colorScheme.secondaryContainer)
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(70.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(MaterialTheme.colorScheme.tertiaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.rec_centre),
                            contentDescription = "Recycling centre logo",
                            modifier = Modifier.size(58.dp),
                            contentScale = ContentScale.Fit
                        )
                    }

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(start = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        val textColor = MaterialTheme.colorScheme.onSecondaryContainer
                        if (nearest == null) {
                            Text("Find one with GPS", fontSize = 16.sp,
                                fontWeight = FontWeight.Bold, color = textColor)
                            Text("Tap View all to search near you.", fontSize = 14.sp, color = textColor)
                        } else {
                            Text(nearest.name, fontSize = 16.sp,
                                fontWeight = FontWeight.Bold, color = textColor)
                            Text("🟢  ${formatDistance(nearest.distanceMeters)} away",
                                fontSize = 14.sp, color = textColor)
                            Text(nearest.type, fontSize = 14.sp, color = textColor)
                        }
                    }
                }

                Spacer(Modifier.height(24.dp))

                Text(
                    "Tips for a Greener You",
                    fontSize = 19.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onBackground
                )

                Spacer(Modifier.height(12.dp))

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(MaterialTheme.colorScheme.inversePrimary)
                        .padding(16.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                "Rinse before recycling",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Spacer(Modifier.height(6.dp))
                            Text(
                                "Clean items are easier to recycle.",
                                fontSize = 13.sp,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Text("🚰", fontSize = 35.sp)
                    }
                }

                Spacer(Modifier.height(20.dp))



            }

        }

    }


}




private data class HomeAction(
    val emoji: String,
    val title: String,
    val subtitle: String,
    val color: Color,
    val onClick: () -> Unit
)

@Composable
fun ActionCard(
    emoji: String,
    title: String,
    subtitle: String,
    color: Color,
    onClick: () -> Unit = {}
) {
    Column(
        modifier = Modifier
            .width(132.dp)
            .height(175.dp)
            .clip(RoundedCornerShape(18.dp))
            .background(color)
            .clickable { onClick() }
            .padding(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(emoji, fontSize = 31.sp)

        Spacer(Modifier.height(12.dp))

        Text(
            title,
            fontSize = 13.sp,
            fontWeight = FontWeight.Bold,
            color = Ink,
            textAlign = TextAlign.Center
        )

        Spacer(Modifier.height(8.dp))

        Text(
            subtitle,
            fontSize = 11.sp,
            lineHeight = 15.sp,
            color = Ink,
            textAlign = TextAlign.Center
        )
    }
}


@Composable
fun ImpactCard(
    totalRecycled: Int,
    totalVisits: Int,
    totalEarned: Double = 0.0
) {
    var expanded by remember { mutableStateOf(false) }

    val arrowRotation by animateFloatAsState(
        targetValue = if (expanded) 180f else 0f,
        label = "Arrow rotation"
    )

    Card(
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 3.dp
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .animateContentSize(
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioNoBouncy,
                        stiffness = Spring.StiffnessMedium
                    )
                )
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(
                    modifier = Modifier.weight(1f)
                ) {
                    Text(
                        text = "Your Impact",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )

                    Text(
                        text = "Your contribution to the planet",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }

                IconButton(
                    onClick = {
                        expanded = !expanded
                    }
                ) {
                    Icon(
                        imageVector = Icons.Filled.KeyboardArrowDown,
                        contentDescription = if (expanded) {
                            "Collapse impact details"
                        } else {
                            "Expand impact details"
                        },
                        modifier = Modifier.rotate(arrowRotation),
                        tint = MaterialTheme.colorScheme.onPrimary
                    )
                }
            }

            AnimatedVisibility(visible = expanded) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    HorizontalDivider()

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Total recycled",
                            modifier = Modifier.weight(1f),
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )

                        Text(
                            text = "$totalRecycled items",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Total earned",
                            modifier = Modifier.weight(1f),
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )

                        Text(
                            text = "RM ${"%.2f".format(totalEarned)}",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Total visits",
                            modifier = Modifier.weight(1f),
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )

                        Text(
                            text = "$totalVisits",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            }
        }
    }
}





@Preview(showBackground = true)
@Composable
fun EcoFindPreview() {
    A211440_Faizuddin_DrNorizal_Project2Theme(
        dynamicColor = false
    ) {
        EcoFindScreen(userData = UserData())
    }
}
