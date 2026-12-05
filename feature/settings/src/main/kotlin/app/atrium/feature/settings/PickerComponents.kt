package app.atrium.feature.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.RadioButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import app.atrium.core.designsystem.localizedText
import app.atrium.core.model.Album
import app.atrium.core.model.AppSettings
import app.atrium.core.model.Person
import app.atrium.core.model.Tag
import com.composables.icons.lucide.R as LucideR

@Composable
internal fun SectionLabel(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

@Composable
internal fun SelectionChip(
    selected: Boolean,
    onClick: () -> Unit,
    enabled: Boolean = true,
    label: @Composable () -> Unit,
) {
    FilterChip(
        selected = selected,
        onClick = onClick,
        enabled = enabled,
        label = label,
        colors = selectedChipColors(),
        leadingIcon = if (selected) {
            {
                Icon(
                    painter = painterResource(LucideR.drawable.lucide_ic_check),
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                )
            }
        } else {
            null
        },
    )
}

@Composable
internal fun selectedChipColors() = FilterChipDefaults.filterChipColors(
    selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
    selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer,
    selectedLeadingIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
)

@Composable
internal fun selectedSegmentedButtonColors() = SegmentedButtonDefaults.colors(
    activeContainerColor = MaterialTheme.colorScheme.primaryContainer,
    activeContentColor = MaterialTheme.colorScheme.onPrimaryContainer,
    inactiveContainerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
    inactiveContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
)

@Composable
internal fun PickerSearchField(
    query: String,
    onQueryChange: (String) -> Unit,
    searchLabelRes: Int,
) {
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
        label = { Text(stringResource(searchLabelRes)) },
        leadingIcon = {
            Icon(painterResource(LucideR.drawable.lucide_ic_search), contentDescription = null)
        },
        singleLine = true,
    )
}

@Composable
internal fun SourcePickerPage(
    settings: AppSettings,
    albums: List<Album>,
    people: List<Person>,
    tags: List<Tag>,
    catalogs: Map<CatalogKind, SettingsViewModel.CatalogState>,
    onUpdate: ((AppSettings) -> AppSettings) -> Unit,
    onRetry: (CatalogKind) -> Unit,
    modifier: Modifier = Modifier,
) {
    var type by rememberSaveable { mutableStateOf(settings.sourceType()) }
    var query by rememberSaveable(type) { mutableStateOf("") }
    val unnamedPerson = stringResource(R.string.picker_unnamed_person)
    fun matches(label: String): Boolean = query.isBlank() || label.contains(query, ignoreCase = true)

    val visibleAlbums = albums.filter { matches(it.name) }
    val visiblePeople = people.filter { matches(it.name ?: unnamedPerson) }
    val visibleTags = tags.filter { matches(it.name) }
    val albumsTitle = stringResource(R.string.source_albums)
    val peopleTitle = stringResource(R.string.source_people)
    val tagsTitle = stringResource(R.string.source_tags)

    Column(modifier, verticalArrangement = Arrangement.spacedBy(8.dp)) {
        LazyColumn(
            modifier = Modifier.fillMaxWidth().weight(1f),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            items(SourceType.entries, key = { "type-${it.name}" }) { sourceType ->
                SourceTypeRow(
                    label = stringResource(sourceType.labelRes()),
                    count = settings.countFor(sourceType),
                    selected = type == sourceType,
                    onClick = {
                        type = sourceType
                        when (sourceType) {
                            SourceType.LIBRARY -> onUpdate { s -> s.selectWholeLibrary() }
                            SourceType.FAVORITES -> onUpdate { s -> s.selectFavorites(true) }
                            // Einträge gelten ab dem ersten Haken; ein Gruppenwechsel allein ändert nichts.
                            SourceType.ALBUMS, SourceType.PEOPLE, SourceType.TAGS -> Unit
                        }
                    },
                )
            }

            item(key = "divider") { HorizontalDivider(Modifier.padding(vertical = 8.dp)) }

            type.searchLabelRes()?.let { searchLabel ->
                item(key = "search") {
                    PickerSearchField(query = query, onQueryChange = { query = it }, searchLabelRes = searchLabel)
                }
            }

            when (type) {
                SourceType.LIBRARY, SourceType.FAVORITES -> Unit

                SourceType.ALBUMS -> if (visibleAlbums.isNotEmpty() || query.isBlank()) {
                    sourceGroup(
                        title = albumsTitle,
                        state = catalogs[CatalogKind.ALBUMS] ?: SettingsViewModel.CatalogState(),
                        entries = visibleAlbums.map { SourceEntry(it.id, it.name, it.assetCount.toInt()) },
                        isSelected = { id -> id in settings.albumIds },
                        onToggle = { id, checked -> onUpdate { s -> s.toggleAlbum(id, checked) } },
                        onRetry = { onRetry(CatalogKind.ALBUMS) },
                    )
                }

                SourceType.PEOPLE -> if (visiblePeople.isNotEmpty() || query.isBlank()) {
                    sourceGroup(
                        title = peopleTitle,
                        state = catalogs[CatalogKind.PEOPLE] ?: SettingsViewModel.CatalogState(),
                        entries = visiblePeople.map { SourceEntry(it.id, it.name ?: unnamedPerson, null) },
                        isSelected = { id -> id in settings.personIds },
                        onToggle = { id, checked -> onUpdate { s -> s.togglePerson(id, checked) } },
                        onRetry = { onRetry(CatalogKind.PEOPLE) },
                    )
                }

                SourceType.TAGS -> if (visibleTags.isNotEmpty() || query.isBlank()) {
                    sourceGroup(
                        title = tagsTitle,
                        state = catalogs[CatalogKind.TAGS] ?: SettingsViewModel.CatalogState(),
                        entries = visibleTags.map { SourceEntry(it.id, it.name, null) },
                        isSelected = { id -> id in settings.tagIds },
                        onToggle = { id, checked -> onUpdate { s -> s.toggleTag(id, checked) } },
                        onRetry = { onRetry(CatalogKind.TAGS) },
                    )
                }
            }

            if (!settings.hasNoSource) {
                item(key = "reset-source") {
                    TextButton(
                        onClick = { onUpdate { s -> s.selectWholeLibrary() } },
                        contentPadding = PaddingValues(horizontal = 0.dp),
                    ) {
                        Text(stringResource(R.string.settings_sources_reset))
                    }
                }
            }
        }
    }
}

private fun SourceType.labelRes(): Int = when (this) {
    SourceType.LIBRARY -> R.string.settings_source_library
    SourceType.FAVORITES -> R.string.source_favorites
    SourceType.ALBUMS -> R.string.source_albums
    SourceType.PEOPLE -> R.string.source_people
    SourceType.TAGS -> R.string.source_tags
}

private fun SourceType.searchLabelRes(): Int? = when (this) {
    SourceType.ALBUMS -> R.string.picker_search_albums
    SourceType.PEOPLE -> R.string.picker_search_people
    SourceType.TAGS -> R.string.picker_search_tags
    SourceType.LIBRARY, SourceType.FAVORITES -> null
}

@Composable
private fun SourceTypeRow(
    label: String,
    count: Int?,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .heightIn(min = 48.dp)
            .selectable(
                selected = selected,
                onClick = onClick,
                role = Role.RadioButton,
            )
            .padding(horizontal = 12.dp)
            .semantics(mergeDescendants = true) {},
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RadioButton(selected = selected, onClick = null)
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.weight(1f).padding(start = 12.dp),
        )
        count?.let {
            Text(
                text = it.toString(),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

internal data class SourceEntry(val id: String, val label: String, val assetCount: Int?)

internal fun LazyListScope.sourceGroup(
    title: String,
    state: SettingsViewModel.CatalogState,
    entries: List<SourceEntry>,
    isSelected: (String) -> Boolean,
    onToggle: (String, Boolean) -> Unit,
    onRetry: () -> Unit,
) {
    when {
        entries.isNotEmpty() -> items(entries, key = { entry -> "$title-${entry.id}" }) { entry ->
            SourcePickerRow(
                label = entry.label,
                checked = isSelected(entry.id),
                trailing = entry.assetCount?.let { count ->
                    pluralStringResource(R.plurals.picker_asset_count, count, count)
                },
                onCheckedChange = { checked -> onToggle(entry.id, checked) },
            )
        }

        state.loading -> item(key = "$title-loading") {
            SourceStatusText(stringResource(R.string.settings_catalog_loading))
        }

        state.error != null -> item(key = "$title-error") {
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = state.error.localizedText(),
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium,
                    modifier = Modifier.weight(1f),
                )
                TextButton(onClick = onRetry) { Text(stringResource(R.string.settings_retry)) }
            }
        }

        else -> item(key = "$title-empty") {
            SourceStatusText(stringResource(R.string.picker_no_entries))
        }
    }
}

@Composable
internal fun SourceStatusText(text: String) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        modifier = Modifier.padding(vertical = 4.dp),
    )
}

@Composable
internal fun SourcePickerRow(
    label: String,
    checked: Boolean,
    trailing: String? = null,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .background(
                if (checked) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
            )
            .heightIn(min = 48.dp)
            .toggleable(
                value = checked,
                role = Role.Checkbox,
                onValueChange = onCheckedChange,
            )
            .padding(horizontal = 12.dp)
            .semantics(mergeDescendants = true) {},
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Checkbox(checked = checked, onCheckedChange = null)
        Text(
            text = label,
            style = MaterialTheme.typography.bodyLarge,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f).padding(start = 12.dp),
        )
        trailing?.let {
            Text(
                text = it,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}
