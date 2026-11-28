package com.example.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.DashboardCustomize
import androidx.compose.material.icons.outlined.AutoAwesome
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.DashboardCustomize
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.R
import com.example.ui.screens.SavedScreen
import com.example.ui.screens.StudioScreen
import com.example.ui.screens.TemplatesScreen
import com.example.util.WhatsAppShareHelper
import kotlinx.coroutines.launch

const val ROUTE_STUDIO = "studio"
const val ROUTE_TEMPLATES = "templates"
const val ROUTE_SAVED = "saved"

private data class NavDestinationItem(
    val route: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MensajeYaApp(
    viewModel: MainViewModel,
    modifier: Modifier = Modifier
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: ROUTE_STUDIO

    val formState by viewModel.formState.collectAsStateWithLifecycle()
    val generationState by viewModel.generationState.collectAsStateWithLifecycle()
    val refiningOptionId by viewModel.refiningOptionId.collectAsStateWithLifecycle()
    val refineError by viewModel.refineError.collectAsStateWithLifecycle()
    val savedMessages by viewModel.savedMessages.collectAsStateWithLifecycle()
    val favoriteContents by viewModel.favoriteContents.collectAsStateWithLifecycle()

    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val coroutineScope = rememberCoroutineScope()

    val copiedTextMsg = stringResource(R.string.msg_copied)
    val savedToastMsg = stringResource(R.string.msg_saved_toast)
    val removedToastMsg = stringResource(R.string.msg_removed_toast)
    val whatsappFallbackMsg = stringResource(R.string.msg_whatsapp_error)

    LaunchedEffect(refineError) {
        refineError?.let { errorMessage ->
            snackbarHostState.showSnackbar(errorMessage)
            viewModel.dismissRefineError()
        }
    }

    val navItems = remember {
        listOf(
            NavDestinationItem(
                route = ROUTE_STUDIO,
                labelRes = R.string.nav_studio,
                selectedIcon = Icons.Filled.AutoAwesome,
                unselectedIcon = Icons.Outlined.AutoAwesome,
                testTag = "nav_tab_studio"
            ),
            NavDestinationItem(
                route = ROUTE_TEMPLATES,
                labelRes = R.string.nav_templates,
                selectedIcon = Icons.Filled.DashboardCustomize,
                unselectedIcon = Icons.Outlined.DashboardCustomize,
                testTag = "nav_tab_templates"
            ),
            NavDestinationItem(
                route = ROUTE_SAVED,
                labelRes = R.string.nav_saved,
                selectedIcon = Icons.Filled.Bookmark,
                unselectedIcon = Icons.Outlined.BookmarkBorder,
                testTag = "nav_tab_saved"
            )
        )
    }

    fun navigateTo(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val useRail = maxWidth >= 600.dp

        Row(modifier = Modifier.fillMaxSize()) {
            if (useRail) {
                NavigationRail(
                    modifier = Modifier.fillMaxHeight(),
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                ) {
                    navItems.forEach { item ->
                        val selected = currentRoute == item.route
                        NavigationRailItem(
                            selected = selected,
                            onClick = { navigateTo(item.route) },
                            icon = {
                                NavItemIcon(
                                    item = item,
                                    selected = selected,
                                    savedCount = savedMessages.size
                                )
                            },
                            label = { Text(stringResource(item.labelRes)) },
                            modifier = Modifier.testTag(item.testTag)
                        )
                    }
                }
            }

            Scaffold(
                modifier = Modifier.weight(1f),
                contentWindowInsets = WindowInsets.safeDrawing,
                snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                topBar = {
                    CenterAlignedTopAppBar(
                        title = {
                            Text(
                                text = stringResource(R.string.app_name),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                        },
                        colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                            containerColor = MaterialTheme.colorScheme.background,
                            titleContentColor = MaterialTheme.colorScheme.onBackground
                        )
                    )
                },
                bottomBar = {
                    if (!useRail) {
                        NavigationBar(
                            windowInsets = WindowInsets.navigationBars,
                            containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                        ) {
                            navItems.forEach { item ->
                                val selected = currentRoute == item.route
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { navigateTo(item.route) },
                                    icon = {
                                        NavItemIcon(
                                            item = item,
                                            selected = selected,
                                            savedCount = savedMessages.size
                                        )
                                    },
                                    label = { Text(stringResource(item.labelRes)) },
                                    modifier = Modifier.testTag(item.testTag)
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding),
                    contentAlignment = Alignment.TopCenter
                ) {
                    NavHost(
                        navController = navController,
                        startDestination = ROUTE_STUDIO,
                        modifier = Modifier
                            .fillMaxSize()
                            .widthIn(max = 760.dp)
                    ) {
                        composable(ROUTE_STUDIO) {
                            StudioScreen(
                                formState = formState,
                                generationState = generationState,
                                refiningOptionId = refiningOptionId,
                                favoriteContents = favoriteContents,
                                onSelectCategory = viewModel::selectCategory,
                                onSelectTone = viewModel::selectTone,
                                onSelectLength = viewModel::selectLength,
                                onSelectLanguage = viewModel::selectLanguage,
                                onUpdateRecipient = viewModel::updateRecipient,
                                onUpdateSituation = viewModel::updateSituationPrompt,
                                onUpdateReceivedMessage = viewModel::updateReceivedMessage,
                                onToggleEmojis = viewModel::toggleEmojis,
                                onToggleWhatsAppFormatting = viewModel::toggleWhatsAppFormatting,
                                onApplyStarter = viewModel::applyQuickStarter,
                                onClearInputs = viewModel::clearInputs,
                                onGenerate = viewModel::generateMessages,
                                onRefine = viewModel::refineOption,
                                onCopyOption = { option ->
                                    WhatsAppShareHelper.copyToClipboard(context, option.text)
                                    viewModel.recordMessageUsed(
                                        title = option.label,
                                        content = option.text,
                                        categoryLabel = option.category.label,
                                        toneLabel = option.tone.label
                                    )
                                    coroutineScope.launch {
                                        snackbarHostState.showSnackbar(copiedTextMsg)
                                    }
                                },
                                onSendOption = { option ->
                                    viewModel.recordMessageUsed(
                                        title = option.label,
                                        content = option.text,
                                        categoryLabel = option.category.label,
                                        toneLabel = option.tone.label
                                    )
                                    val launched = WhatsAppShareHelper.sendToWhatsApp(context, option.text)
                                    if (!launched) {
                                        coroutineScope.launch {
                                            snackbarHostState.showSnackbar(whatsappFallbackMsg)
                                        }
                                    }
                                },
                                onToggleSaveOption = { option ->
                                    val nowFavorite = viewModel.toggleFavoriteForOption(option)
                                    coroutineScope.launch {
                                        snackbarHostState.showSnackbar(
                                            if (nowFavorite) savedToastMsg else removedToastMsg
                                        )
                                    }
                                }
                            )
                        }

                        composable(ROUTE_TEMPLATES) {
                            TemplatesScreen(
                                onUseTemplateInStudio = { template ->
                                    viewModel.applyTemplate(template)
                                    navigateTo(ROUTE_STUDIO)
                                },
                                onCopyTemplate = { template ->
                                    WhatsAppShareHelper.copyToClipboard(context, template.previewText)
                                    coroutineScope.launch {
                                        snackbarHostState.showSnackbar(copiedTextMsg)
                                    }
                                },
                                onSendTemplate = { template ->
                                    val launched = WhatsAppShareHelper.sendToWhatsApp(
                                        context,
                                        template.previewText
                                    )
                                    if (!launched) {
                                        coroutineScope.launch {
                                            snackbarHostState.showSnackbar(whatsappFallbackMsg)
                                        }
                                    }
                                }
                            )
                        }

                        composable(ROUTE_SAVED) {
                            SavedScreen(
                                messages = savedMessages,
                                onToggleFavorite = { entity ->
                                    viewModel.toggleFavorite(entity)
                                },
                                onDelete = { entity ->
                                    viewModel.deleteSavedMessage(entity)
                                    coroutineScope.launch {
                                        snackbarHostState.showSnackbar(removedToastMsg)
                                    }
                                },
                                onCopy = { entity ->
                                    WhatsAppShareHelper.copyToClipboard(context, entity.content)
                                    coroutineScope.launch {
                                        snackbarHostState.showSnackbar(copiedTextMsg)
                                    }
                                },
                                onSendWhatsApp = { entity ->
                                    val launched = WhatsAppShareHelper.sendToWhatsApp(
                                        context,
                                        entity.content
                                    )
                                    if (!launched) {
                                        coroutineScope.launch {
                                            snackbarHostState.showSnackbar(whatsappFallbackMsg)
                                        }
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun NavItemIcon(
    item: NavDestinationItem,
    selected: Boolean,
    savedCount: Int
) {
    val iconVector = if (selected) item.selectedIcon else item.unselectedIcon
    if (item.route == ROUTE_SAVED && savedCount > 0) {
        BadgedBox(
            badge = {
                Badge {
                    Text(if (savedCount > 99) "99+" else savedCount.toString())
                }
            }
        ) {
            Icon(
                imageVector = iconVector,
                contentDescription = stringResource(item.labelRes)
            )
        }
    } else {
        Icon(
            imageVector = iconVector,
            contentDescription = stringResource(item.labelRes)
        )
    }
}
