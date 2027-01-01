package com.devdoots.vyomacre.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Place
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.devdoots.vyomacre.ui.screens.*
import com.devdoots.vyomacre.ui.theme.*
import com.devdoots.vyomacre.vm.MainViewModel

sealed class Route {
    object Home : Route()
    object Explore : Route()
    object Map : Route()
    object Ai : Route()
    object Profile : Route()
    data class Detail(val id: String) : Route()
    object MyRoofs : Route()
    object AddRoof : Route()
    object Inbox : Route()
    object MyRequests : Route()
    object Admin : Route()
    object Help : Route()
    object About : Route()
    object Settings : Route()
    object Privacy : Route()
    data class Agreement(val leaseId: String) : Route()
    data class Rent(val leaseId: String) : Route()
    data class Media(val roofId: String) : Route()
}

private val tabs = listOf(Route.Home, Route.Explore, Route.Map, Route.Ai, Route.Profile)

@Composable
fun VyomAcreRoot(vm: MainViewModel) {
    val loggedIn by vm.loggedIn.collectAsState()
    val error by vm.error.collectAsState()
    val toast by vm.toast.collectAsState()

    val snackbar = remember { SnackbarHostState() }

    LaunchedEffect(error) {
        error?.let {
            snackbar.showSnackbar(it)
            vm.consumeError()
        }
    }
    LaunchedEffect(toast) {
        toast?.let {
            snackbar.showSnackbar(it)
            vm.consumeToast()
        }
    }

    var authMode by remember { mutableStateOf<Boolean?>(null) }

    if (!loggedIn) {
        if (authMode == null) {
            OnboardingScreen(
                onGetStarted = { authMode = true },
                onSignIn = { authMode = false }
            )
        } else {
            AuthScreen(
                vm = vm,
                snackbar = snackbar,
                startInSignup = authMode == true,
                onBack = { authMode = null }
            )
        }
        return
    }

    val stack = remember { mutableStateListOf<Route>(Route.Home) }
    val current = stack.last()

    fun push(r: Route) { stack.add(r) }
    fun pop() { if (stack.size > 1) stack.removeAt(stack.lastIndex) }
    fun selectTab(r: Route) {
        stack.clear()
        stack.add(r)
    }

    BackHandler(enabled = stack.size > 1) { pop() }

    val tabIndex = tabs.indexOf(current)

    Scaffold(
        containerColor = Bg,
        contentWindowInsets = WindowInsets(0, 0, 0, 0),
        snackbarHost = { SnackbarHost(snackbar) },
        bottomBar = {
            if (tabIndex >= 0) VyomDock(tabIndex) { selectTab(tabs[it]) }
        }
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            when (current) {
                Route.Home -> HomeScreen(vm) { push(Route.Detail(it)) }
                Route.Explore -> ExploreScreen(vm) { push(Route.Detail(it)) }
                Route.Map -> MapScreen(vm) { push(Route.Detail(it)) }
                Route.Ai -> AiScreen(vm)
                Route.Profile -> ProfileScreen(
                    vm = vm,
                    onMyRoofs = { push(Route.MyRoofs) },
                    onAddRoof = { push(Route.AddRoof) },
                    onInbox = { push(Route.Inbox) },
                    onMyRequests = { push(Route.MyRequests) },
                    onAdmin = { push(Route.Admin) },
                    onHelp = { push(Route.Help) },
                    onAbout = { push(Route.About) },
                    onSettings = { push(Route.Settings) },
                    onPrivacy = { push(Route.Privacy) }
                )
                is Route.Detail -> ListingDetailScreen(vm, current.id) { pop() }
                Route.MyRoofs -> MyRoofsScreen(vm, { pop() }, { push(Route.Media(it)) }) { push(Route.AddRoof) }
                Route.AddRoof -> AddRoofScreen(vm, { pop() }) { push(Route.Media(it)) }
                Route.Inbox -> InboxScreen(vm, { pop() }) { push(Route.Agreement(it)) }
                Route.MyRequests -> MyRequestsScreen(vm, { pop() }) { push(Route.Agreement(it)) }
                is Route.Agreement -> AgreementScreen(vm, current.leaseId, { pop() }) { push(Route.Rent(current.leaseId)) }
                is Route.Rent -> RentScreen(vm, current.leaseId) { pop() }
                is Route.Media -> RoofMediaScreen(vm, current.roofId) { pop() }
                Route.Settings -> SettingsScreen(vm) { pop() }
                Route.Privacy -> PrivacyScreen { pop() }
                Route.Admin -> AdminScreen(vm) { pop() }
                Route.Help -> HelpScreen(
                    vm = vm,
                    onBack = { pop() },
                    onOpenAi = { selectTab(Route.Ai) },
                    onAddRoof = { push(Route.AddRoof) },
                    onExplore = { selectTab(Route.Explore) }
                )
                Route.About -> AboutScreen { pop() }
            }
        }
    }
}

/* ------------------------------- bottom dock ------------------------------ */
/* Modelled on the VyomAcre web navbar: a floating glass pill with rounded
   corners, muted labels that turn brand-green inside a soft green capsule
   when active. */

@Composable
private fun VyomDock(selected: Int, onSelect: (Int) -> Unit) {
    Box(
        Modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    listOf(Color.Transparent, Bg.copy(alpha = 0.55f), Bg.copy(alpha = 0.92f))
                )
            )
            .padding(start = 14.dp, end = 14.dp, top = 14.dp, bottom = 10.dp)
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(26.dp))
                .background(
                    Brush.verticalGradient(
                        listOf(Panel.copy(alpha = 0.72f), Panel2.copy(alpha = 0.62f))
                    )
                )
                .border(
                    width = 1.dp,
                    brush = Brush.verticalGradient(
                        listOf(Green.copy(alpha = 0.30f), Line.copy(alpha = 0.85f))
                    ),
                    shape = RoundedCornerShape(26.dp)
                )
        ) {
            // hairline highlight along the top edge, like frosted glass
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .padding(horizontal = 26.dp)
                    .background(
                        Brush.horizontalGradient(
                            listOf(Color.Transparent, Green.copy(alpha = 0.45f), Color.Transparent)
                        )
                    )
            )
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 5.dp, vertical = 7.dp),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                DockItem("Home", Icons.Filled.Home, selected == 0) { onSelect(0) }
                DockItem("Explore", Icons.Filled.Search, selected == 1) { onSelect(1) }
                DockItem("Map", Icons.Filled.Place, selected == 2) { onSelect(2) }
                DockItem("VyomAI", Icons.Filled.Send, selected == 3) { onSelect(3) }
                DockItem("Profile", Icons.Filled.Person, selected == 4) { onSelect(4) }
            }
        }
    }
}

@Composable
private fun DockItem(label: String, icon: ImageVector, active: Boolean, onClick: () -> Unit) {
    val tint by animateColorAsState(
        targetValue = if (active) Green else Muted,
        animationSpec = tween(240),
        label = "dockTint"
    )
    val fill by animateColorAsState(
        targetValue = if (active) Green.copy(alpha = 0.15f) else Color.Transparent,
        animationSpec = tween(240),
        label = "dockFill"
    )
    val scale by animateFloatAsState(
        targetValue = if (active) 1.14f else 1f,
        animationSpec = spring(dampingRatio = 0.42f, stiffness = Spring.StiffnessMediumLow),
        label = "dockScale"
    )
    val lift by animateDpAsState(
        targetValue = if (active) (-2).dp else 0.dp,
        animationSpec = spring(dampingRatio = 0.5f, stiffness = Spring.StiffnessMediumLow),
        label = "dockLift"
    )

    Column(
        Modifier
            .offset(y = lift)
            .clip(RoundedCornerShape(17.dp))
            .background(fill)
            .clickable { onClick() }
            .padding(horizontal = 13.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            icon,
            contentDescription = label,
            tint = tint,
            modifier = Modifier.size(21.dp).scale(scale)
        )
        Spacer(Modifier.height(3.dp))
        Text(
            label,
            color = tint,
            fontFamily = SpaceGrotesk,
            fontSize = 10.sp,
            fontWeight = if (active) FontWeight.SemiBold else FontWeight.Normal
        )
    }
}
