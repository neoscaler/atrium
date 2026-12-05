package app.atrium.feature.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Slider
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import app.atrium.core.model.Album
import app.atrium.core.model.AppSettings
import app.atrium.core.model.MIN_YEAR
import app.atrium.core.model.Person
import app.atrium.core.model.Tag
import app.atrium.core.model.resetExclusions
import app.atrium.core.model.sourceFullyExcluded
import java.time.LocalDate
import kotlin.math.roundToInt

private enum class ExclusionGroup {
    ALBUMS,
    PEOPLE,
    TAGS,
}

/** Alles, was den Pool verkleinert: Jahr, Mindestbewertung und drei Ausschlussgruppen. */
@Composable
internal fun ExclusionsPage(
    settings: AppSettings,
    albums: List<Album>,
    people: List<Person>,
    tags: List<Tag>,
    catalogs: Map<CatalogKind, SettingsViewModel.CatalogState>,
    onUpdate: ((AppSettings) -> AppSettings) -> Unit,
    onRetry: (CatalogKind) -> Unit,
    modifier: Modifier = Modifier,
) {
    var group by rememberSaveable { mutableStateOf(ExclusionGroup.ALBUMS) }
    var query by rememberSaveable(group) { mutableStateOf("") }
    val unnamedPerson = stringResource(R.string.picker_unnamed_person)
    fun matches(label: String): Boolean = query.isBlank() || label.contains(query, ignoreCase = true)

    val visibleAlbums = albums.filter { matches(it.name) }
    val visiblePeople = people.filter { matches(it.name ?: unnamedPerson) }
    val visibleTags = tags.filter { matches(it.name) }
    val albumsTitle = stringResource(R.string.source_albums)
    val peopleTitle = stringResource(R.string.source_people)
    val tagsTitle = stringResource(R.string.source_tags)

    LazyColumn(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        item(key = "sources-label") {
            SectionLabel(stringResource(R.string.settings_exclusions_sources))
        }
        item(key = "tabs") {
            SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
                ExclusionGroup.entries.forEachIndexed { index, entry ->
                    SegmentedButton(
                        selected = group == entry,
                        onClick = { group = entry },
                        shape = SegmentedButtonDefaults.itemShape(
                            index = index,
                            count = ExclusionGroup.entries.size,
                        ),
                        colors = selectedSegmentedButtonColors(),
                    ) {
                        Text(stringResource(entry.labelRes()))
                    }
                }
            }
        }
        item(key = "search") {
            PickerSearchField(
                query = query,
                onQueryChange = { query = it },
                searchLabelRes = group.searchLabelRes(),
            )
        }

        when (group) {
            ExclusionGroup.ALBUMS -> if (visibleAlbums.isNotEmpty() || query.isBlank()) {
                sourceGroup(
                    title = "excluded-$albumsTitle",
                    state = catalogs[CatalogKind.ALBUMS] ?: SettingsViewModel.CatalogState(),
                    entries = visibleAlbums.map { SourceEntry(it.id, it.name, it.assetCount.toInt()) },
                    isSelected = { id -> id in settings.excludedAlbumIds },
                    onToggle = { id, checked -> onUpdate { s -> s.toggleExcludedAlbum(id, checked) } },
                    onRetry = { onRetry(CatalogKind.ALBUMS) },
                )
            } else {
                item(key = "excluded-albums-empty") {
                    SourceStatusText(stringResource(R.string.picker_no_entries))
                }
            }

            ExclusionGroup.PEOPLE -> if (visiblePeople.isNotEmpty() || query.isBlank()) {
                sourceGroup(
                    title = "excluded-$peopleTitle",
                    state = catalogs[CatalogKind.PEOPLE] ?: SettingsViewModel.CatalogState(),
                    entries = visiblePeople.map { SourceEntry(it.id, it.name ?: unnamedPerson, null) },
                    isSelected = { id -> id in settings.excludedPersonIds },
                    onToggle = { id, checked -> onUpdate { s -> s.toggleExcludedPerson(id, checked) } },
                    onRetry = { onRetry(CatalogKind.PEOPLE) },
                )
            } else {
                item(key = "excluded-people-empty") {
                    SourceStatusText(stringResource(R.string.picker_no_entries))
                }
            }

            ExclusionGroup.TAGS -> if (visibleTags.isNotEmpty() || query.isBlank()) {
                sourceGroup(
                    title = "excluded-$tagsTitle",
                    state = catalogs[CatalogKind.TAGS] ?: SettingsViewModel.CatalogState(),
                    entries = visibleTags.map { SourceEntry(it.id, it.name, null) },
                    isSelected = { id -> id in settings.excludedTagIds },
                    onToggle = { id, checked -> onUpdate { s -> s.toggleExcludedTag(id, checked) } },
                    onRetry = { onRetry(CatalogKind.TAGS) },
                )
            } else {
                item(key = "excluded-tags-empty") {
                    SourceStatusText(stringResource(R.string.picker_no_entries))
                }
            }
        }

        item(key = "divider") { HorizontalDivider(Modifier.padding(vertical = 8.dp)) }
        item(key = "filters-label") {
            SectionLabel(stringResource(R.string.settings_exclusions_filters))
        }
        item(key = "rating") {
            RatingRow(
                rating = settings.minRating,
                onRatingChange = { rating -> onUpdate { s -> s.copy(minRating = rating) } },
            )
            Text(
                text = stringResource(R.string.settings_exclusions_rating_hint),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(bottom = 8.dp),
            )
        }
        item(key = "year") {
            YearCutoffRow(
                year = settings.takenFromYear,
                onYearChange = { year -> onUpdate { s -> s.copy(takenFromYear = year) } },
            )
        }

        if (settings.hasActiveExclusions) {
            item(key = "reset-exclusions") {
                TextButton(
                    onClick = { onUpdate { s -> s.resetExclusions() } },
                    contentPadding = PaddingValues(horizontal = 0.dp),
                ) {
                    Text(stringResource(R.string.settings_exclusions_reset))
                }
            }
        }

        if (settings.sourceFullyExcluded()) {
            item(key = "fully-excluded") {
                Text(
                    text = stringResource(R.string.settings_exclusions_warning),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(vertical = 8.dp),
                )
            }
        }
    }
}

private fun ExclusionGroup.labelRes(): Int = when (this) {
    ExclusionGroup.ALBUMS -> R.string.source_albums
    ExclusionGroup.PEOPLE -> R.string.source_people
    ExclusionGroup.TAGS -> R.string.source_tags
}

private fun ExclusionGroup.searchLabelRes(): Int = when (this) {
    ExclusionGroup.ALBUMS -> R.string.picker_search_albums
    ExclusionGroup.PEOPLE -> R.string.picker_search_people
    ExclusionGroup.TAGS -> R.string.picker_search_tags
}

@Composable
private fun YearCutoffRow(year: Int?, onYearChange: (Int?) -> Unit) {
    val currentYear = LocalDate.now().year
    var draft by remember(year) { mutableFloatStateOf((year ?: currentYear - DEFAULT_YEAR_SPAN).toFloat()) }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .heightIn(min = 48.dp)
            .toggleable(
                value = year != null,
                role = Role.Switch,
                onValueChange = { checked ->
                    onYearChange(if (checked) (currentYear - DEFAULT_YEAR_SPAN).coerceAtLeast(MIN_YEAR) else null)
                },
            )
            .semantics(mergeDescendants = true) {},
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = stringResource(R.string.settings_year_from),
                style = MaterialTheme.typography.bodyLarge,
            )
            Text(
                text = if (year != null) {
                    stringResource(R.string.settings_year_from_value, draft.roundToInt())
                } else {
                    stringResource(R.string.settings_year_from_hint)
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
            )
        }
        Switch(checked = year != null, onCheckedChange = null)
    }
    if (year != null) {
        Slider(
            value = draft,
            onValueChange = { draft = it },
            onValueChangeFinished = { onYearChange(draft.roundToInt()) },
            valueRange = MIN_YEAR.toFloat()..currentYear.toFloat(),
            steps = (currentYear - MIN_YEAR - 1).coerceAtLeast(0),
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

private const val DEFAULT_YEAR_SPAN = 10

@Composable
private fun RatingRow(rating: Int?, onRatingChange: (Int?) -> Unit) {
    ToggleRow(
        label = if (rating == null) {
            stringResource(R.string.settings_exclusions_rating)
        } else {
            stringResource(R.string.settings_exclusions_rating_value, rating)
        },
        checked = rating != null,
    ) { checked ->
        onRatingChange(if (checked) DEFAULT_MIN_RATING else null)
    }
    if (rating != null) {
        SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
            (1..5).forEachIndexed { index, stars ->
                SegmentedButton(
                    selected = rating == stars,
                    onClick = { onRatingChange(stars) },
                    shape = SegmentedButtonDefaults.itemShape(index = index, count = 5),
                    colors = selectedSegmentedButtonColors(),
                ) {
                    Text("$stars★")
                }
            }
        }
    }
}

private const val DEFAULT_MIN_RATING = 4
