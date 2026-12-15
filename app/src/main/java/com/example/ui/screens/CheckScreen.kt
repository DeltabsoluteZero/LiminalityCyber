package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.ui.components.CommandBrandHeader
import com.example.ui.components.CyberLoadingBox
import com.example.ui.components.KernelScanCard
import com.example.ui.components.VulnerabilityResultCard
import com.example.ui.theme.BorderStrong
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.NeutralGray
import com.example.ui.theme.PureBlack
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.SurfaceDark
import com.example.ui.theme.SurfaceElevated
import com.example.ui.viewmodel.CheckListFilter
import com.example.ui.viewmodel.CheckUiState
import com.example.ui.viewmodel.CheckViewModel

private val QUICK_CODENAMES = listOf(
    "Log4Shell",
    "Heartbleed",
    "RegreSSHion",
    "Dirty Pipe",
    "xz backdoor",
    "EternalBlue"
)

@Composable
fun CheckScreen(
    viewModel: CheckViewModel,
    onOpenDossier: (vulnId: String, pkg: String?, ecosystem: String?, version: String?) -> Unit,
    modifier: Modifier = Modifier
) {
    val query by viewModel.query.collectAsStateWithLifecycle()
    val isPackageMode by viewModel.isPackageMode.collectAsStateWithLifecycle()
    val selectedEcosystem by viewModel.selectedEcosystem.collectAsStateWithLifecycle()
    val packageName by viewModel.packageName.collectAsStateWithLifecycle()
    val packageVersion by viewModel.packageVersion.collectAsStateWithLifecycle()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val keyboard = LocalSoftwareKeyboardController.current

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(PureBlack),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            CommandBrandHeader(
                title = stringResource(R.string.app_name),
                subtitle = stringResource(R.string.brand_subtitle)
            )
        }

        // Clean One-Tap Kernel + Vulnerability Check Card
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                color = SurfaceCard,
                shape = MaterialTheme.shapes.large,
                border = BorderStroke(1.dp, BorderSubtle)
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = stringResource(R.string.check_hero_title),
                            style = MaterialTheme.typography.headlineSmall,
                            color = PureWhite
                        )
                        Text(
                            text = stringResource(R.string.check_hero_subtitle),
                            style = MaterialTheme.typography.bodySmall,
                            color = NeutralGray
                        )
                    }

                    if (!isPackageMode) {
                        OutlinedTextField(
                            value = query,
                            onValueChange = { viewModel.updateQuery(it) },
                            placeholder = {
                                Text(
                                    text = stringResource(R.string.check_query_hint),
                                    style = MaterialTheme.typography.bodySmall
                                )
                            },
                            singleLine = true,
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Filled.Search,
                                    contentDescription = null,
                                    tint = NeutralGray
                                )
                            },
                            trailingIcon = {
                                if (query.isNotEmpty()) {
                                    IconButton(onClick = { viewModel.updateQuery("") }) {
                                        Icon(
                                            imageVector = Icons.Filled.Clear,
                                            contentDescription = "Clear",
                                            tint = NeutralGray
                                        )
                                    }
                                }
                            },
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                            keyboardActions = KeyboardActions(onSearch = {
                                keyboard?.hide()
                                viewModel.runOneTapCheck()
                            }),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = PureWhite,
                                unfocusedBorderColor = BorderSubtle,
                                focusedContainerColor = SurfaceDark,
                                unfocusedContainerColor = SurfaceDark,
                                focusedTextColor = PureWhite,
                                unfocusedTextColor = PureWhite,
                                cursorColor = PureWhite
                            ),
                            shape = MaterialTheme.shapes.small,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("check_query_input")
                        )
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(
                                text = stringResource(R.string.lookup_ecosystem_label).uppercase(),
                                style = MaterialTheme.typography.labelSmall,
                                color = NeutralGray
                            )
                            Row(
                                modifier = Modifier.horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                viewModel.supportedEcosystems.forEach { eco ->
                                    FilterChip(
                                        selected = selectedEcosystem == eco,
                                        onClick = { viewModel.selectEcosystem(eco) },
                                        label = {
                                            Text(
                                                text = eco,
                                                style = MaterialTheme.typography.labelSmall
                                            )
                                        },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = PureWhite,
                                            selectedLabelColor = PureBlack,
                                            containerColor = SurfaceDark,
                                            labelColor = NeutralGray
                                        ),
                                        modifier = Modifier.testTag("ecosystem_chip_$eco")
                                    )
                                }
                            }
                            OutlinedTextField(
                                value = packageName,
                                onValueChange = { viewModel.updatePackageName(it) },
                                placeholder = { Text(stringResource(R.string.lookup_package_hint)) },
                                singleLine = true,
                                leadingIcon = {
                                    Icon(
                                        imageVector = Icons.Filled.Inventory2,
                                        contentDescription = null,
                                        tint = NeutralGray
                                    )
                                },
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = PureWhite,
                                    unfocusedBorderColor = BorderSubtle,
                                    focusedContainerColor = SurfaceDark,
                                    unfocusedContainerColor = SurfaceDark,
                                    focusedTextColor = PureWhite,
                                    unfocusedTextColor = PureWhite,
                                    cursorColor = PureWhite
                                ),
                                shape = MaterialTheme.shapes.small,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("lookup_package_input")
                            )
                            OutlinedTextField(
                                value = packageVersion,
                                onValueChange = { viewModel.updatePackageVersion(it) },
                                placeholder = { Text(stringResource(R.string.lookup_version_hint)) },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                                keyboardActions = KeyboardActions(onSearch = {
                                    keyboard?.hide()
                                    viewModel.runOneTapCheck()
                                }),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = PureWhite,
                                    unfocusedBorderColor = BorderSubtle,
                                    focusedContainerColor = SurfaceDark,
                                    unfocusedContainerColor = SurfaceDark,
                                    focusedTextColor = PureWhite,
                                    unfocusedTextColor = PureWhite,
                                    cursorColor = PureWhite
                                ),
                                shape = MaterialTheme.shapes.small,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("lookup_version_input")
                            )
                        }
                    }

                    // Primary One-Tap Check Button
                    Button(
                        onClick = {
                            keyboard?.hide()
                            viewModel.runOneTapCheck()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 54.dp)
                            .testTag("one_tap_check_button"),
                        shape = MaterialTheme.shapes.medium,
                        colors = ButtonDefaults.buttonColors(
                            containerColor = PureWhite,
                            contentColor = PureBlack
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Shield,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.size(8.dp))
                        Text(
                            text = stringResource(R.string.check_button_label),
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        TextButton(
                            onClick = { viewModel.togglePackageMode() },
                            modifier = Modifier.testTag("toggle_package_mode_button")
                        ) {
                            Text(
                                text = if (isPackageMode) {
                                    "Switch to CVE / Codename Check"
                                } else {
                                    stringResource(R.string.check_package_toggle)
                                },
                                style = MaterialTheme.typography.labelMedium,
                                color = NeutralGray
                            )
                        }
                    }
                }
            }
        }

        // Quick Codename Chips
        item {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "ONE-TAP CODENAME CHECKS",
                    style = MaterialTheme.typography.labelSmall,
                    color = NeutralGray
                )
                Row(
                    modifier = Modifier.horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    QUICK_CODENAMES.forEach { codename ->
                        Surface(
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable {
                                    keyboard?.hide()
                                    viewModel.runOneTapCheck(codename)
                                }
                                .testTag("codename_chip_$codename"),
                            color = SurfaceDark,
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, BorderSubtle)
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                            ) {
                                Text(
                                    text = codename,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = PureWhite
                                )
                            }
                        }
                    }
                }
            }
        }

        // Results Section
        when (val state = uiState) {
            is CheckUiState.Idle -> Unit

            is CheckUiState.Loading -> {
                state.kernelReport?.let { report ->
                    item {
                        KernelScanCard(report = report)
                    }
                }
                item {
                    CyberLoadingBox(
                        title = state.phaseLabel,
                        message = state.statusMessage
                    )
                }
            }

            is CheckUiState.Error -> {
                state.kernelReport?.let { report ->
                    item {
                        KernelScanCard(report = report)
                    }
                }
                item {
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        color = SurfaceCard,
                        shape = MaterialTheme.shapes.medium,
                        border = BorderStroke(1.dp, BorderStrong)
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
                                    imageVector = Icons.Filled.WarningAmber,
                                    contentDescription = null,
                                    tint = PureWhite
                                )
                                Text(
                                    text = "Check Failed",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = PureWhite
                                )
                            }
                            Text(
                                text = state.message,
                                style = MaterialTheme.typography.bodySmall,
                                color = NeutralGray
                            )
                            Button(
                                onClick = { viewModel.runOneTapCheck() },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = PureWhite,
                                    contentColor = PureBlack
                                ),
                                modifier = Modifier.heightIn(min = 48.dp)
                            ) {
                                Text(stringResource(R.string.action_retry))
                            }
                        }
                    }
                }
            }

            is CheckUiState.Success -> {
                item {
                    KernelScanCard(report = state.kernelReport)
                }

                item {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = state.headerTitle,
                            style = MaterialTheme.typography.titleMedium,
                            color = PureWhite
                        )
                        if (!state.subtitle.isNullOrBlank()) {
                            Text(
                                text = state.subtitle,
                                style = MaterialTheme.typography.labelSmall,
                                color = NeutralGray
                            )
                        }
                        if (!state.resolvedCodename.isNullOrBlank()) {
                            Surface(
                                color = SurfaceElevated,
                                shape = RoundedCornerShape(8.dp),
                                border = BorderStroke(1.dp, BorderSubtle)
                            ) {
                                Text(
                                    text = "Codename Matched: ${state.resolvedCodename}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = PureWhite,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                )
                            }
                        }
                        if (!state.aiNote.isNullOrBlank()) {
                            Text(
                                text = state.aiNote,
                                style = MaterialTheme.typography.bodySmall,
                                color = NeutralGray
                            )
                        }

                        if (state.allItems.isNotEmpty()) {
                            val rootCount = state.allItems.count { it.canGrantRoot }
                            if (rootCount > 0) {
                                Text(
                                    text = "$rootCount vulnerability(ies) flagged with root privilege escalation risk",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = PureWhite
                                )
                            }
                            Row(
                                modifier = Modifier.horizontalScroll(rememberScrollState()),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                CheckListFilter.entries.forEach { filter ->
                                    val labelText = if (filter == CheckListFilter.ROOT_ACCESS && rootCount > 0) {
                                        "${filter.label} ($rootCount)"
                                    } else {
                                        filter.label
                                    }
                                    FilterChip(
                                        selected = state.selectedFilter == filter,
                                        onClick = { viewModel.selectFilter(filter) },
                                        label = {
                                            Text(
                                                text = labelText,
                                                style = MaterialTheme.typography.labelSmall
                                            )
                                        },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = PureWhite,
                                            selectedLabelColor = PureBlack,
                                            containerColor = SurfaceDark,
                                            labelColor = NeutralGray
                                        ),
                                        modifier = Modifier.testTag("check_filter_${filter.name.lowercase()}")
                                    )
                                }
                            }
                        }
                    }
                }

                if (state.allItems.isEmpty()) {
                    item {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            color = SurfaceCard,
                            shape = MaterialTheme.shapes.medium,
                            border = BorderStroke(1.dp, PureWhite)
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.CheckCircle,
                                    contentDescription = null,
                                    tint = PureWhite,
                                    modifier = Modifier.size(26.dp)
                                )
                                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Text(
                                        text = "Clean — No Known Vulnerabilities",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = PureWhite
                                    )
                                    Text(
                                        text = "OSV.dev returned 0 vulnerabilities for ${state.subtitle ?: "this package"}.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = NeutralGray
                                    )
                                }
                            }
                        }
                    }
                } else if (state.filteredItems.isEmpty()) {
                    item {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            color = SurfaceCard,
                            shape = MaterialTheme.shapes.medium,
                            border = BorderStroke(1.dp, BorderSubtle)
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = "No Matches for \"${state.selectedFilter.label}\"",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = PureWhite
                                )
                                Text(
                                    text = "None of the ${state.allItems.size} checked vulnerabilities matched this filter.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = NeutralGray
                                )
                                TextButton(onClick = { viewModel.selectFilter(CheckListFilter.ALL) }) {
                                    Text("Show All Results", color = PureWhite)
                                }
                            }
                        }
                    }
                } else {
                    items(
                        items = state.filteredItems,
                        key = { it.id }
                    ) { item ->
                        VulnerabilityResultCard(
                            item = item,
                            onClick = {
                                onOpenDossier(
                                    item.id,
                                    state.checkedPackage,
                                    state.checkedEcosystem,
                                    state.checkedVersion
                                )
                            }
                        )
                    }
                }
            }
        }
    }
}
