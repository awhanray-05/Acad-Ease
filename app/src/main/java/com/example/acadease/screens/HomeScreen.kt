package com.example.acadease.screens

import android.annotation.SuppressLint
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.ExperimentalFoundationApi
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.ExperimentalMaterialApi
import androidx.compose.material.ModalBottomSheetLayout
import androidx.compose.material.ModalBottomSheetValue
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.VerticalDivider
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.acadease.R
import com.example.acadease.component.CustomDrawer
import com.example.acadease.component.coloredShadow
import com.example.acadease.viewmodels.AuthViewModel
import kotlin.math.roundToInt

@Composable
fun HomeScreen(
    navController: NavController,
    authViewModel: AuthViewModel,
) {
    // Drawer Functionalities
    var drawerState by remember { mutableStateOf(CustomDrawerState.Closed) }
    var selectedNavigationItem by remember { mutableStateOf(NavigationItem.Home) }

    val configuration = LocalConfiguration.current
    val density = LocalDensity.current.density

    val screenWidth = remember {
        derivedStateOf { (configuration.screenWidthDp * density).roundToInt() }
    }
    val offsetValue by remember { derivedStateOf { (screenWidth.value / 4.5).dp } }
    val animatedOffset by animateDpAsState(
        targetValue = if (drawerState.isOpened()) offsetValue else 0.dp,
        label = "Animated Offset"
    )
    val animatedScale by animateFloatAsState(
        targetValue = if (drawerState.isOpened()) 0.9f else 1f,
        label = "Animated Scale"
    )

    BackHandler(enabled = drawerState.isOpened()) {
        drawerState = CustomDrawerState.Closed
    }

    Box(
        modifier = Modifier
            .background(MaterialTheme.colorScheme.surface)
            .background(MaterialTheme.colorScheme.onSurface.copy(alpha = 0.05f))
            .statusBarsPadding()
            .navigationBarsPadding()
            .fillMaxSize()
    ) {
        CustomDrawer(
            selectedNavigationItem = selectedNavigationItem,
            onNavigationItemClick = {
                selectedNavigationItem = it
                navController.navigate(it.title)
            },
            onCloseClick = { drawerState = CustomDrawerState.Closed }
        )
        MainContent(
            navController = navController,
            modifier = Modifier
                .offset(x = animatedOffset)
                .scale(scale = animatedScale)
                .coloredShadow(
                    color = Color.Black,
                    alpha = 0.1f,
                    shadowRadius = 50.dp
                ),
            drawerState = drawerState,
            onDrawerClick = { drawerState = it },
            authViewModel = authViewModel,
        )
    }
}

@SuppressLint("UnusedMaterial3ScaffoldPaddingParameter")
@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class,
    ExperimentalMaterialApi::class
)
@Composable
fun MainContent(
    navController: NavController,
    modifier: Modifier = Modifier,
    drawerState: CustomDrawerState,
    onDrawerClick: (CustomDrawerState) -> Unit,
    authViewModel: AuthViewModel,
) {
    val context = LocalContext.current
    val moodleUrl = "http://iiitk.eabyas.in/login/index.php"

    val isSheetFullScreen by remember { mutableStateOf(false) }
    val sheetModifier = if(isSheetFullScreen) Modifier.fillMaxSize() else Modifier.fillMaxWidth()
    val modalSheetState = androidx.compose.material.rememberModalBottomSheetState(
        initialValue = ModalBottomSheetValue.Hidden,
        confirmValueChange = { it != ModalBottomSheetValue.HalfExpanded }
    )
    val roundCornerRadius = if(isSheetFullScreen) 0.dp else 12.dp
    ModalBottomSheetLayout(
        sheetState = modalSheetState,
        sheetShape = RoundedCornerShape(topStart = roundCornerRadius, topEnd = roundCornerRadius),
        sheetContent ={ MoreBottomSheet(modifier = sheetModifier) },
        sheetElevation = 20.dp
    ) {
        Scaffold(
            modifier = modifier
                .clickable(enabled = drawerState == CustomDrawerState.Opened) {
                    onDrawerClick(CustomDrawerState.Closed)
                },
            topBar = {
                TopAppBar(
                    title = { Text(text = "Home", modifier = Modifier.padding(top = 4.dp)) },
                    navigationIcon = {
                        IconButton(onClick = { onDrawerClick(drawerState.opposite()) }) {
                            Icon(
                                imageVector = Icons.Default.Menu,
                                contentDescription = "Menu Icon"
                            )
                        }
                    },
                    modifier = Modifier.shadow(10.dp),
                    actions = {
                        IconButton(
                            onClick = { /* Open up the Notifications Drawer in ModalBottomSheetLayout */ }
                        ) {
                            Icon(
                                imageVector = Icons.Default.Notifications,
                                contentDescription = "Notifications",
                                tint = MaterialTheme.colorScheme.onPrimary
                            )
                        }
                    }
                )
            }
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(it)
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                MaterialTheme.colorScheme.background,
                                MaterialTheme.colorScheme.secondary
                            )
                        )
                    )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp)
                ) {
                    Text(
                        "Hi, ${authViewModel.currentUser.value?.firstName ?: "Guest"} ${authViewModel.currentUser.value?.lastName ?: ""}",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onSecondary,
                        fontSize = 30.sp
                    )
                    Text(
                        "Greetings of the day!",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onPrimary,
                        fontSize = 15.sp
                    )
                    Spacer(modifier = Modifier.height(70.dp))
                    Text(
                        "Let's get you started!",
                        style = MaterialTheme.typography.headlineMedium,
                        fontSize = 20.sp
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    data class FunctionalityItem(
                        val name: String,
                        val icon: Int,
                        val onClickedNavigation: String
                    )

                    val functionalityGroup = listOf(
                        FunctionalityItem(
                            "Time Table",
                            R.drawable.baseline_timetable_24,
                            "Time-Table"
                        ),
                        FunctionalityItem(
                            "Announcements",
                            R.drawable.baseline_announcement_alt_24,
                            "Announcements"
                        ),
                        FunctionalityItem(
                            "Complaints",
                            R.drawable.baseline_complaints_24,
                            "Complaints"
                        ),
                        FunctionalityItem("Profile", R.drawable.baseline_profile_24, "Profile"),
                        FunctionalityItem("Settings", R.drawable.baseline_settings_24, "Settings")
                    )
                    LazyRow {
                        items(functionalityGroup) { functionality ->
                            FunctionalityGroupItem(
                                navController,
                                functionality.name,
                                functionality.icon,
                                functionality.onClickedNavigation
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(70.dp))
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(130.dp)
                            .clickable {
                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse(moodleUrl))
                                context.startActivity(intent)
                            },
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.secondaryContainer
                        ),
                        elevation = CardDefaults.cardElevation(
                            defaultElevation = 8.dp
                        ),
                    ) {
                        Row(modifier = Modifier.padding(8.dp)) {
                            Icon(
                                painter = painterResource(R.drawable.moodleicon),
                                contentDescription = "College Moodle Website",
                                Modifier
                                    .size(100.dp)
                                    .padding(end = 16.dp),
                                tint = Color.Unspecified
                            )
                            VerticalDivider(
                                thickness = 2.dp,
                                color = MaterialTheme.colorScheme.onSecondary
                            )
                            Column(
                                modifier = Modifier.fillMaxSize(),
                                verticalArrangement = Arrangement.SpaceEvenly,
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Text(
                                    "Access Moodle",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    fontSize = 22.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Box(
                                    modifier = Modifier.fillMaxWidth(),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = "Click here to access Moodle and manage your courses",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        fontSize = 15.sp,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun FunctionalityGroupItem(
    navController: NavController,
    functionalityTitle: String,
    functionalityIcon: Int,
    onClickedNavigation: String
) {
    Card(
        modifier = Modifier
            .padding(end = 16.dp)
            .size(130.dp)
            .clickable { navController.navigate(onClickedNavigation) },
        shape = RoundedCornerShape(16.dp),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 8.dp
        ),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.primaryContainer
        )
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(MaterialTheme.colorScheme.secondaryContainer)
                    .align(Alignment.CenterHorizontally)
            ) {
                Icon(
                    painter = painterResource(id = functionalityIcon),
                    contentDescription = "Functionality Icon",
                    tint = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.align(Alignment.Center)
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = functionalityTitle,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onPrimary
            )
        }
    }
}

@Composable
fun MoreBottomSheet(modifier: Modifier) {

}