package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Celebration
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Forum
import androidx.compose.material.icons.filled.Mood
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Sell
import androidx.compose.material.icons.filled.SentimentSatisfiedAlt
import androidx.compose.material.icons.filled.Work
import androidx.compose.material.icons.outlined.ErrorOutline
import androidx.compose.material.icons.outlined.FormatBold
import androidx.compose.material.icons.outlined.Translate
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.SuggestionChip
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.GeneratedOption
import com.example.model.GenerationUiState
import com.example.model.MessageCategory
import com.example.model.MessageLanguage
import com.example.model.MessageLength
import com.example.model.MessageTone
import com.example.ui.StudioFormState
import com.example.ui.components.MessageResultCard

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun StudioScreen(
    formState: StudioFormState,
    generationState: GenerationUiState,
    refiningOptionId: String?,
    favoriteContents: Set<String>,
    onSelectCategory: (MessageCategory) -> Unit,
    onSelectTone: (MessageTone) -> Unit,
    onSelectLength: (MessageLength) -> Unit,
    onSelectLanguage: (MessageLanguage) -> Unit,
    onUpdateRecipient: (String) -> Unit,
    onUpdateSituation: (String) -> Unit,
    onUpdateReceivedMessage: (String) -> Unit,
    onToggleEmojis: () -> Unit,
    onToggleWhatsAppFormatting: () -> Unit,
    onApplyStarter: (String) -> Unit,
    onClearInputs: () -> Unit,
    onGenerate: () -> Unit,
    onRefine: (GeneratedOption, String) -> Unit,
    onCopyOption: (GeneratedOption) -> Unit,
    onSendOption: (GeneratedOption) -> Unit,
    onToggleSaveOption: (GeneratedOption) -> Unit,
    modifier: Modifier = Modifier
) {
    val listState = rememberLazyListState()

    LaunchedEffect(generationState) {
        if (generationState is GenerationUiState.Success) {
            listState.animateScrollToItem(index = 4)
        }
    }

    LazyColumn(
        state = listState,
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // 0. Editorial Hero Banner
        item {
            StudioHeroHeader()
        }

        // 1. Category Selector
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = stringResource(R.string.section_category),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onBackground
                )
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(MessageCategory.entries) { category ->
                        val selected = formState.category == category
                        FilterChip(
                            selected = selected,
                            onClick = { onSelectCategory(category) },
                            label = { Text(category.label) },
                            leadingIcon = {
                                Icon(
                                    imageVector = categoryIcon(category),
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
                                selectedLeadingIconColor = MaterialTheme.colorScheme.onPrimaryContainer
                            ),
                            modifier = Modifier.testTag("category_chip_${category.name.lowercase()}")
                        )
                    }
                }
            }
        }

        // 2. Context & Message Input Card
        item {
            Card(
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLowest
                ),
                border = BorderStroke(
                    1.dp,
                    MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.65f)
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(R.string.section_context),
                            style = MaterialTheme.typography.titleMedium
                        )
                        if (formState.situationPrompt.isNotEmpty() ||
                            formState.recipient.isNotEmpty() ||
                            formState.receivedMessage.isNotEmpty()
                        ) {
                            TextButton(
                                onClick = onClearInputs,
                                modifier = Modifier.testTag("clear_inputs_button")
                            ) {
                                Text(stringResource(R.string.action_clear))
                            }
                        }
                    }

                    AnimatedVisibility(
                        visible = formState.category == MessageCategory.RESPONDER,
                        enter = expandVertically() + fadeIn(),
                        exit = shrinkVertically() + fadeOut()
                    ) {
                        OutlinedTextField(
                            value = formState.receivedMessage,
                            onValueChange = onUpdateReceivedMessage,
                            label = { Text(stringResource(R.string.label_received_message)) },
                            placeholder = { Text(stringResource(R.string.placeholder_received_message)) },
                            minLines = 2,
                            maxLines = 4,
                            shape = MaterialTheme.shapes.medium,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("received_message_input")
                        )
                    }

                    OutlinedTextField(
                        value = formState.situationPrompt,
                        onValueChange = onUpdateSituation,
                        label = { Text(stringResource(R.string.label_situation)) },
                        placeholder = { Text(stringResource(R.string.placeholder_situation)) },
                        isError = formState.validationError != null,
                        supportingText = formState.validationError?.let { errorMsg ->
                            { Text(errorMsg) }
                        },
                        trailingIcon = {
                            if (formState.situationPrompt.isNotEmpty()) {
                                IconButton(onClick = { onUpdateSituation("") }) {
                                    Icon(
                                        imageVector = Icons.Filled.Clear,
                                        contentDescription = stringResource(R.string.action_clear)
                                    )
                                }
                            }
                        },
                        minLines = 2,
                        maxLines = 5,
                        shape = MaterialTheme.shapes.medium,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = MaterialTheme.colorScheme.primary
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("situation_input")
                    )

                    OutlinedTextField(
                        value = formState.recipient,
                        onValueChange = onUpdateRecipient,
                        label = { Text(stringResource(R.string.label_recipient)) },
                        placeholder = { Text(stringResource(R.string.placeholder_recipient)) },
                        singleLine = true,
                        shape = MaterialTheme.shapes.medium,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("recipient_input")
                    )

                    // Quick Ideas for selected category
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = stringResource(R.string.section_starters),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(formState.category.quickStarters) { starter ->
                                SuggestionChip(
                                    onClick = { onApplyStarter(starter) },
                                    label = {
                                        Text(
                                            text = starter,
                                            style = MaterialTheme.typography.labelMedium
                                        )
                                    },
                                    modifier = Modifier.testTag("quick_starter_chip")
                                )
                            }
                        }
                    }
                }
            }
        }

        // 3. Tone, Length & Style Controls
        item {
            Card(
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerLow
                )
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        text = stringResource(R.string.section_tone),
                        style = MaterialTheme.typography.titleMedium
                    )

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        MessageTone.entries.forEach { tone ->
                            FilterChip(
                                selected = formState.tone == tone,
                                onClick = { onSelectTone(tone) },
                                label = { Text(tone.label) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                                    selectedLabelColor = MaterialTheme.colorScheme.onSecondaryContainer
                                ),
                                modifier = Modifier.testTag("tone_chip_${tone.name.lowercase()}")
                            )
                        }
                    }

                    Text(
                        text = stringResource(R.string.section_options),
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    SingleChoiceSegmentedButtonRow(
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        MessageLength.entries.forEachIndexed { index, length ->
                            SegmentedButton(
                                selected = formState.length == length,
                                onClick = { onSelectLength(length) },
                                shape = SegmentedButtonDefaults.itemShape(
                                    index = index,
                                    count = MessageLength.entries.size
                                ),
                                modifier = Modifier.testTag("length_segment_${length.name.lowercase()}")
                            ) {
                                Text(length.label)
                            }
                        }
                    }

                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        FilterChip(
                            selected = formState.includeEmojis,
                            onClick = onToggleEmojis,
                            label = { Text(stringResource(R.string.option_emojis)) },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Filled.Mood,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                            },
                            modifier = Modifier.testTag("toggle_emojis_chip")
                        )
                        FilterChip(
                            selected = formState.useWhatsAppFormatting,
                            onClick = onToggleWhatsAppFormatting,
                            label = { Text(stringResource(R.string.option_whatsapp_format)) },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Outlined.FormatBold,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                            },
                            modifier = Modifier.testTag("toggle_format_chip")
                        )
                        val nextLang = if (formState.language == MessageLanguage.ESPANOL) {
                            MessageLanguage.INGLES
                        } else {
                            MessageLanguage.ESPANOL
                        }
                        FilterChip(
                            selected = true,
                            onClick = { onSelectLanguage(nextLang) },
                            label = { Text(formState.language.label) },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Outlined.Translate,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                            },
                            modifier = Modifier.testTag("toggle_language_chip")
                        )
                    }

                    Button(
                        onClick = onGenerate,
                        enabled = generationState !is GenerationUiState.Loading,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("generate_button"),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = MaterialTheme.colorScheme.primary,
                            contentColor = MaterialTheme.colorScheme.onPrimary
                        )
                    ) {
                        if (generationState is GenerationUiState.Loading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                strokeWidth = 2.2.dp,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = stringResource(R.string.action_generating),
                                style = MaterialTheme.typography.labelLarge
                            )
                        } else {
                            Icon(
                                imageVector = Icons.Filled.AutoAwesome,
                                contentDescription = null,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = if (generationState is GenerationUiState.Success) {
                                    stringResource(R.string.action_regenerate)
                                } else {
                                    stringResource(R.string.action_generate)
                                },
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                }
            }
        }

        // 4. Generation Results / Loading / Error
        when (generationState) {
            is GenerationUiState.Idle -> {
                // Nothing extra needed; clean workspace
            }

            is GenerationUiState.Loading -> {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = MaterialTheme.shapes.large,
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                        )
                    ) {
                        Row(
                            modifier = Modifier.padding(20.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(26.dp),
                                strokeWidth = 2.5.dp
                            )
                            Column {
                                Text(
                                    text = "Creando 3 propuestas personalizadas…",
                                    style = MaterialTheme.typography.titleSmall
                                )
                                Text(
                                    text = "Adaptando tono ${formState.tone.label.lowercase()} y longitud ${formState.length.label.lowercase()}.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                }
            }

            is GenerationUiState.Error -> {
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("generation_error_card"),
                        shape = MaterialTheme.shapes.large,
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.errorContainer
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Outlined.ErrorOutline,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.onErrorContainer
                                )
                                Text(
                                    text = stringResource(R.string.error_title),
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onErrorContainer
                                )
                            }
                            Text(
                                text = generationState.message,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onErrorContainer
                            )
                            Button(
                                onClick = onGenerate,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = MaterialTheme.colorScheme.error,
                                    contentColor = MaterialTheme.colorScheme.onError
                                ),
                                modifier = Modifier
                                    .height(48.dp)
                                    .testTag("retry_generate_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Refresh,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(stringResource(R.string.action_retry))
                            }
                        }
                    }
                }
            }

            is GenerationUiState.Success -> {
                item {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = stringResource(R.string.section_results),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = RoundedCornerShape(50)
                        ) {
                            Text(
                                text = "${generationState.options.size} opciones",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                            )
                        }
                    }
                }

                itemsIndexed(
                    items = generationState.options,
                    key = { _, item -> item.id }
                ) { index, option ->
                    MessageResultCard(
                        option = option,
                        index = index,
                        isFavorite = favoriteContents.contains(option.text),
                        isRefining = refiningOptionId == option.id,
                        anyRefining = refiningOptionId != null,
                        onSendWhatsApp = { onSendOption(option) },
                        onCopy = { onCopyOption(option) },
                        onToggleSave = { onToggleSaveOption(option) },
                        onRefine = { instruction -> onRefine(option, instruction) }
                    )
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
private fun StudioHeroHeader() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.large)
    ) {
        Image(
            painter = painterResource(id = R.drawable.img_hero_studio),
            contentDescription = stringResource(R.string.cd_hero_banner),
            contentScale = ContentScale.Crop,
            modifier = Modifier.matchParentSize()
        )
        Box(
            modifier = Modifier
                .matchParentSize()
                .background(
                    Brush.horizontalGradient(
                        colors = listOf(
                            Color(0xE6053D2B),
                            Color(0xBF08563D),
                            Color(0x8A0A6A4B)
                        )
                    )
                )
        )
        Column(
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 18.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Surface(
                color = Color.White.copy(alpha = 0.16f),
                shape = RoundedCornerShape(50)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.AutoAwesome,
                        contentDescription = null,
                        tint = Color(0xFFD8FCEB),
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = stringResource(R.string.studio_badge),
                        style = MaterialTheme.typography.labelSmall,
                        color = Color(0xFFEAFDF4)
                    )
                }
            }
            Text(
                text = stringResource(R.string.studio_hero_title),
                style = MaterialTheme.typography.headlineSmall,
                color = Color.White
            )
            Text(
                text = stringResource(R.string.studio_hero_subtitle),
                style = MaterialTheme.typography.bodySmall,
                color = Color.White.copy(alpha = 0.88f)
            )
        }
    }
}

private fun categoryIcon(category: MessageCategory): ImageVector {
    return when (category) {
        MessageCategory.LIBRE -> Icons.Filled.ChatBubbleOutline
        MessageCategory.RESPONDER -> Icons.Filled.Forum
        MessageCategory.TRABAJO -> Icons.Filled.Work
        MessageCategory.VENTAS -> Icons.Filled.Sell
        MessageCategory.PAREJA -> Icons.Filled.Favorite
        MessageCategory.DISCULPA -> Icons.Filled.SentimentSatisfiedAlt
        MessageCategory.EVENTO -> Icons.Filled.Celebration
    }
}
