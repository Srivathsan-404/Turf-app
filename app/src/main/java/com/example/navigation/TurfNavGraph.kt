package com.example.navigation

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ui.ActiveHomeSheet
import com.example.ui.TurfViewModel
import com.example.ui.components.TurfPassOverlayDialog
import com.example.ui.screens.BookYourSlotScreen
import com.example.ui.screens.ChatThreadScreen
import com.example.ui.screens.CheckoutPaymentScreen
import com.example.ui.screens.HomeModalHost
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.MapExploreScreen
import com.example.ui.screens.OnboardingScreen
import com.example.ui.screens.SocialScreen
import com.example.ui.screens.TurfDetailsScreen
import com.example.ui.screens.TurfPassScreen
import kotlinx.coroutines.launch

object Routes {
    const val ONBOARDING = "onboarding"
    const val HOME = "home"
    const val TURF_DETAILS = "turf_details/{turfId}"
    const val BOOK_SLOT = "book_slot/{turfId}"
    const val CHECKOUT = "checkout/{turfId}"
    const val TURF_PASS = "turf_pass"
    const val MAP_EXPLORE = "map_explore?turfId={turfId}"
    const val SOCIAL = "social"
    const val CHAT_THREAD = "chat_thread/{chatId}"

    fun turfDetails(turfId: String): String = "turf_details/$turfId"
    fun bookSlot(turfId: String): String = "book_slot/$turfId"
    fun checkout(turfId: String): String = "checkout/$turfId"
    fun chatThread(chatId: String): String = "chat_thread/$chatId"
    fun mapExplore(turfId: String? = null): String =
        if (turfId.isNullOrBlank()) "map_explore" else "map_explore?turfId=$turfId"
}

@Composable
fun TurfPulseApp(
    turfViewModel: TurfViewModel = viewModel()
) {
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    val showFeedback = remember(coroutineScope, snackbarHostState) {
        { message: String ->
            coroutineScope.launch {
                snackbarHostState.showSnackbar(message)
            }
            Unit
        }
    }

    val navigateToHome = remember(navController) {
        { navController.navigate(Routes.HOME) { launchSingleTop = true } }
    }

    val navigateToDetails = remember(navController) {
        { turfId: String ->
            navController.navigate(Routes.turfDetails(turfId)) { launchSingleTop = true }
        }
    }

    val navigateToBookSlot = remember(navController, turfViewModel) {
        { turfId: String ->
            turfViewModel.startBookingDraft(turfId)
            navController.navigate(Routes.bookSlot(turfId)) { launchSingleTop = true }
        }
    }

    val navigateToCheckout = remember(navController) {
        { turfId: String ->
            navController.navigate(Routes.checkout(turfId)) { launchSingleTop = true }
        }
    }

    val navigateToTurfPass = remember(navController) {
        { navController.navigate(Routes.TURF_PASS) { launchSingleTop = true } }
    }

    val navigateToMapExplore = remember(navController) {
        { turfId: String? ->
            navController.navigate(Routes.mapExplore(turfId)) { launchSingleTop = true }
        }
    }

    val navigateToSocial = remember(navController, turfViewModel) {
        { tabIndex: Int ->
            turfViewModel.setSocialTab(tabIndex)
            navController.navigate(Routes.SOCIAL) { launchSingleTop = true }
        }
    }

    val navigateToChatThread = remember(navController, turfViewModel) {
        { chatId: String ->
            turfViewModel.markChatRead(chatId)
            navController.navigate(Routes.chatThread(chatId)) { launchSingleTop = true }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        NavHost(
            navController = navController,
            startDestination = Routes.ONBOARDING,
            enterTransition = { fadeIn(animationSpec = tween(140)) },
            exitTransition = { fadeOut(animationSpec = tween(110)) },
            popEnterTransition = { fadeIn(animationSpec = tween(140)) },
            popExitTransition = { fadeOut(animationSpec = tween(110)) }
        ) {
            composable(Routes.ONBOARDING) {
                val onFindGames = remember(navigateToSocial) {
                    { navigateToSocial(0) }
                }
                val onExploreMap = remember(navigateToMapExplore) {
                    { navigateToMapExplore(null) }
                }
                OnboardingScreen(
                    onBookingTurfClick = navigateToHome,
                    onFindGamesChatClick = onFindGames,
                    onExploreMapClick = onExploreMap,
                    onCheckAppClick = navigateToHome
                )
            }

            composable(Routes.HOME) {
                val uiState by turfViewModel.uiState.collectAsStateWithLifecycle()
                val onClaimOffer = remember(turfViewModel, showFeedback) {
                    {
                        turfViewModel.claimPromoOffer()
                        showFeedback("TAMBARAM50 claimed! 50% off at checkout.")
                    }
                }
                val onOpenSheet = remember(
                    turfViewModel,
                    navigateToMapExplore,
                    navigateToSocial
                ) {
                    { sheet: ActiveHomeSheet ->
                        when (sheet) {
                            ActiveHomeSheet.VIEW_TICKET -> turfViewModel.setTicketOverlayVisible(true)
                            ActiveHomeSheet.TURF_MAP -> navigateToMapExplore(null)
                            ActiveHomeSheet.INVITE_FRIENDS -> navigateToSocial(1)
                            ActiveHomeSheet.OPEN_GAMES_CHAT -> navigateToSocial(0)
                            else -> turfViewModel.openHomeSheet(sheet)
                        }
                    }
                }

                HomeScreen(
                    uiState = uiState,
                    onSearchQueryChange = turfViewModel::updateSearchQuery,
                    onSportSelect = turfViewModel::selectSport,
                    onTurfClick = navigateToDetails,
                    onClaimOfferClick = onClaimOffer,
                    onResetFilters = turfViewModel::resetFilters,
                    onOpenSheet = onOpenSheet
                )

                if (uiState.showTicketOverlay) {
                    TurfPassOverlayDialog(
                        game = uiState.upcomingGame,
                        onDismiss = { turfViewModel.setTicketOverlayVisible(false) },
                        onGetDirections = {
                            turfViewModel.setTicketOverlayVisible(false)
                            navigateToMapExplore(uiState.upcomingGame.turfId)
                        },
                        onCopyFeedback = showFeedback
                    )
                }

                HomeModalHost(
                    uiState = uiState,
                    onDismiss = turfViewModel::dismissHomeSheet,
                    onSelectLocation = turfViewModel::selectLocation,
                    onApplyFilters = turfViewModel::updateFilters,
                    onToggleInviteFriend = turfViewModel::toggleFriendInvite,
                    onToggleJoinMatch = turfViewModel::toggleJoinOpenMatch,
                    onSendMatchMessage = turfViewModel::sendOpenMatchMessage,
                    onOpenTurfDetails = navigateToDetails
                )
            }

            composable(
                route = Routes.MAP_EXPLORE,
                arguments = listOf(
                    navArgument("turfId") {
                        type = NavType.StringType
                        nullable = true
                        defaultValue = null
                    }
                )
            ) { backStackEntry ->
                val initialTurfId = backStackEntry.arguments?.getString("turfId")
                val onBack = remember(navController) { { navController.popBackStack(); Unit } }
                MapExploreScreen(
                    initialTurfId = initialTurfId,
                    onBackClick = onBack,
                    onBookSlotClick = navigateToBookSlot,
                    onFeedback = showFeedback
                )
            }

            composable(Routes.SOCIAL) {
                val uiState by turfViewModel.uiState.collectAsStateWithLifecycle()
                val onBack = remember(navController) { { navController.popBackStack(); Unit } }
                val onMicClick = remember(showFeedback) {
                    { showFeedback("Type a player or turf name to filter") }
                }

                SocialScreen(
                    activeTab = uiState.socialActiveTab,
                    searchQuery = uiState.socialSearchQuery,
                    chatThreads = uiState.chatThreads,
                    gameInvites = uiState.gameInvites,
                    onBackClick = onBack,
                    onTabSelected = turfViewModel::setSocialTab,
                    onSearchQueryChange = turfViewModel::updateSocialSearch,
                    onMicClick = onMicClick,
                    onChatClick = navigateToChatThread,
                    onRespondInvite = { inviteId, accepted ->
                        turfViewModel.respondToInvite(inviteId, accepted)
                        showFeedback(if (accepted) "Game invite accepted!" else "Game invite declined")
                    }
                )
            }

            composable(
                route = Routes.CHAT_THREAD,
                arguments = listOf(navArgument("chatId") { type = NavType.StringType })
            ) { backStackEntry ->
                val uiState by turfViewModel.uiState.collectAsStateWithLifecycle()
                val chatId = backStackEntry.arguments?.getString("chatId").orEmpty()
                val thread = uiState.chatThreads.firstOrNull { it.id == chatId }
                    ?: uiState.chatThreads.first()
                val onBack = remember(navController) { { navController.popBackStack(); Unit } }

                ChatThreadScreen(
                    thread = thread,
                    onBackClick = onBack,
                    onSendMessage = { message ->
                        turfViewModel.sendChatMessage(thread.id, message)
                    },
                    onShareTurfPass = {
                        turfViewModel.shareTurfPassToChat(thread.id)
                        showFeedback("Shared your Turf Pass with ${thread.name}")
                    }
                )
            }

            composable(
                route = Routes.TURF_DETAILS,
                arguments = listOf(navArgument("turfId") { type = NavType.StringType })
            ) { backStackEntry ->
                val uiState by turfViewModel.uiState.collectAsStateWithLifecycle()
                val turfId = backStackEntry.arguments?.getString("turfId").orEmpty()
                val turf = remember(turfId) { turfViewModel.getTurf(turfId) }
                val isFavorite = turf.id in uiState.favoriteTurfIds

                val onBack = remember(navController) { { navController.popBackStack(); Unit } }
                val onToggleFav = remember(turfViewModel, turf.id) {
                    { turfViewModel.toggleFavorite(turf.id) }
                }
                val onDirections = remember(navigateToMapExplore, turf.id) {
                    { navigateToMapExplore(turf.id) }
                }
                val onBookNow = remember(navigateToBookSlot, turf.id) {
                    { navigateToBookSlot(turf.id) }
                }

                TurfDetailsScreen(
                    turf = turf,
                    isFavorite = isFavorite,
                    onBackClick = onBack,
                    onToggleFavorite = onToggleFav,
                    onDirectionsClick = onDirections,
                    onBookNowClick = onBookNow
                )
            }

            composable(
                route = Routes.BOOK_SLOT,
                arguments = listOf(navArgument("turfId") { type = NavType.StringType })
            ) { backStackEntry ->
                val uiState by turfViewModel.uiState.collectAsStateWithLifecycle()
                val turfId = backStackEntry.arguments?.getString("turfId").orEmpty()
                val turf = remember(turfId) { turfViewModel.getTurf(turfId) }
                val onBack = remember(navController) { { navController.popBackStack(); Unit } }

                BookYourSlotScreen(
                    turf = turf,
                    initialDraft = uiState.bookingDraft,
                    onBackClick = onBack,
                    onConfirmSlot = { dayOfWeek, dayOfMonth, monthShort, monthName, year, timeSlot, peopleCount ->
                        turfViewModel.saveSlotSelection(
                            turfId = turf.id,
                            dayOfWeek = dayOfWeek,
                            dayOfMonth = dayOfMonth,
                            monthShort = monthShort,
                            monthName = monthName,
                            year = year,
                            timeSlot = timeSlot,
                            peopleCount = peopleCount
                        )
                        navigateToCheckout(turf.id)
                    }
                )
            }

            composable(
                route = Routes.CHECKOUT,
                arguments = listOf(navArgument("turfId") { type = NavType.StringType })
            ) { backStackEntry ->
                val uiState by turfViewModel.uiState.collectAsStateWithLifecycle()
                val turfId = backStackEntry.arguments?.getString("turfId").orEmpty()
                val turf = remember(turfId) { turfViewModel.getTurf(turfId) }
                val onBack = remember(navController) { { navController.popBackStack(); Unit } }

                CheckoutPaymentScreen(
                    turf = turf,
                    draft = uiState.bookingDraft,
                    onBackClick = onBack,
                    onUpdateCheckout = turfViewModel::updateCheckoutOptions,
                    onPayAndConfirm = {
                        turfViewModel.finalizeDraftBooking()
                        navigateToTurfPass()
                    }
                )
            }

            composable(Routes.TURF_PASS) {
                val uiState by turfViewModel.uiState.collectAsStateWithLifecycle()
                val onBackToHome = remember(navController) {
                    {
                        navController.popBackStack(Routes.HOME, inclusive = false)
                        Unit
                    }
                }

                val onGetDirections = remember(navigateToMapExplore, uiState.upcomingGame.turfId) {
                    { navigateToMapExplore(uiState.upcomingGame.turfId) }
                }

                TurfPassScreen(
                    game = uiState.upcomingGame,
                    onBackToHome = onBackToHome,
                    onGetDirections = onGetDirections,
                    onPassFeedback = showFeedback
                )
            }
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 12.dp, start = 16.dp, end = 16.dp)
        )
    }
}
