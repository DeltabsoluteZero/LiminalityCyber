package com.example.ui.screens

import android.content.Intent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Share
import androidx.compose.material.icons.filled.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.widget.Toast
import com.example.BuildConfig
import com.example.R
import com.google.firebase.FirebaseApp
import com.example.ui.components.CyberLoadingBox
import com.example.ui.components.RootAccessBadge
import com.example.ui.components.SeverityBadge
import com.example.ui.theme.BorderStrong
import com.example.ui.theme.BorderSubtle
import com.example.ui.theme.NeutralGray
import com.example.ui.theme.OffWhite
import com.example.ui.theme.PureBlack
import com.example.ui.theme.PureWhite
import com.example.ui.theme.SurfaceCard
import com.example.ui.theme.SurfaceDark
import com.example.ui.theme.SurfaceElevated
import com.example.ui.viewmodel.DossierUiState
import com.example.ui.viewmodel.DossierViewModel

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun DossierScreen(
    viewModel: DossierViewModel,
    showBackButton: Boolean,
    onBack: () -> Unit,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val isWatchlisted by viewModel.isWatchlisted.collectAsStateWithLifecycle()
    val context = LocalContext.current

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(PureBlack)
    ) {
        TopAppBar(
            title = {
                val readyId = (uiState as? DossierUiState.Ready)?.dossier?.id
                Text(
                    text = readyId ?: stringResource(R.string.dossier_title),
                    style = MaterialTheme.typography.titleMedium,
                    color = PureWhite
                )
            },
            navigationIcon = {
                if (showBackButton) {
                    IconButton(
                        onClick = onBack,
                        modifier = Modifier.testTag("dossier_back_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.dossier_back),
                            tint = PureWhite
                        )
                    }
                }
            },
            actions = {
                if (uiState is DossierUiState.Ready) {
                    val ready = uiState as DossierUiState.Ready
                    IconButton(
                        onClick = { viewModel.toggleWatchlist() },
                        modifier = Modifier.testTag("dossier_bookmark_button")
                    ) {
                        Icon(
                            imageVector = if (isWatchlisted) Icons.Filled.Bookmark else Icons.Filled.BookmarkBorder,
                            contentDescription = if (isWatchlisted) {
                                stringResource(R.string.dossier_bookmark_remove)
                            } else {
                                stringResource(R.string.dossier_bookmark_add)
                            },
                            tint = if (isWatchlisted) PureWhite else NeutralGray
                        )
                    }
                    IconButton(
                        onClick = {
                            val d = ready.dossier
                            val briefText = buildString {
                                appendLine("LiminalityCyber (LC) Brief")
                                appendLine("ID: ${d.id}")
                                appendLine("Codename: ${d.aiBrief?.codename ?: d.codename ?: d.title}")
                                appendLine("Patch Status: ${d.patchStatus.label}")
                                appendLine("Root Access Risk: ${d.rootAccessRisk.label} — ${d.rootAccessReason}")
                                if (d.patchedVersions.isNotEmpty()) {
                                    appendLine("Fixed In: ${d.patchedVersions.joinToString(", ")}")
                                }
                                if (d.aiBrief?.thingsToAvoid?.isNotEmpty() == true) {
                                    appendLine("Things to Avoid:")
                                    d.aiBrief.thingsToAvoid.forEach { appendLine("- $it") }
                                }
                            }
                            val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_SUBJECT, "LC Brief: ${d.id}")
                                putExtra(Intent.EXTRA_TEXT, briefText)
                            }
                            context.startActivity(Intent.createChooser(shareIntent, "Share Vulnerability Brief"))
                        },
                        modifier = Modifier.testTag("dossier_share_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Share,
                            contentDescription = stringResource(R.string.action_share),
                            tint = NeutralGray
                        )
                    }
                }
            },
            colors = TopAppBarDefaults.topAppBarColors(
                containerColor = PureBlack
            )
        )
        HorizontalDivider(color = BorderSubtle, thickness = 1.dp)

        when (val state = uiState) {
            is DossierUiState.Loading -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    CyberLoadingBox(message = "Fetching live NVD, OSV.dev, and CISA KEV dossier…")
                }
            }

            is DossierUiState.Error -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Surface(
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
                                    text = "Unable to Load Dossier",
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
                                onClick = { viewModel.loadDossier() },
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

            is DossierUiState.Ready -> {
                val d = state.dossier
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    // Identity & Codename Header
                    item {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            color = SurfaceCard,
                            shape = MaterialTheme.shapes.large,
                            border = BorderStroke(1.dp, BorderSubtle)
                        ) {
                            Column(
                                modifier = Modifier.padding(18.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    SeverityBadge(severity = d.severity, cvssScore = d.cvssScore)
                                    if (d.isActivelyExploited) {
                                        Surface(
                                            color = SurfaceElevated,
                                            shape = RoundedCornerShape(8.dp),
                                            border = BorderStroke(1.dp, BorderStrong)
                                        ) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Filled.Bolt,
                                                    contentDescription = null,
                                                    tint = PureWhite,
                                                    modifier = Modifier.size(14.dp)
                                                )
                                                Text(
                                                    text = "CISA KEV EXPLOITED",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = PureWhite
                                                )
                                            }
                                        }
                                    }
                                    if (d.canGrantRoot) {
                                        RootAccessBadge(
                                            risk = d.rootAccessRisk,
                                            modifier = Modifier.testTag("dossier_root_badge")
                                        )
                                    }
                                    if (d.ransomwareUse.equals("Known", ignoreCase = true)) {
                                        Surface(
                                            color = SurfaceElevated,
                                            shape = RoundedCornerShape(8.dp),
                                            border = BorderStroke(1.dp, BorderStrong)
                                        ) {
                                            Text(
                                                text = "RANSOMWARE",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = PureWhite,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                            )
                                        }
                                    }
                                }

                                Surface(
                                    color = SurfaceDark,
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(1.dp, BorderSubtle),
                                    modifier = Modifier.testTag("dossier_codename_badge")
                                ) {
                                    Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                                        Text(
                                            text = stringResource(R.string.dossier_codename_label),
                                            style = MaterialTheme.typography.labelSmall,
                                            color = NeutralGray
                                        )
                                        Text(
                                            text = d.aiBrief?.codename ?: d.codename ?: d.title,
                                            style = MaterialTheme.typography.titleMedium,
                                            color = PureWhite
                                        )
                                    }
                                }

                                Text(
                                    text = d.title,
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = PureWhite
                                )

                                Text(
                                    text = d.description,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = NeutralGray
                                )

                                if (d.aliases.isNotEmpty()) {
                                    Text(
                                        text = "Aliases: ${d.aliases.joinToString(", ")}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = OffWhite
                                    )
                                }
                            }
                        }
                    }

                    // AI Synthesis Status
                    if (state.isAiLoading) {
                        item {
                            CyberLoadingBox(message = stringResource(R.string.dossier_ai_synthesizing))
                        }
                    } else if (!d.aiError.isNullOrBlank()) {
                        item {
                            val debugToken = if (BuildConfig.DEBUG) {
                                runCatching {
                                    val key = FirebaseApp.getInstance().persistenceKey
                                    context.getSharedPreferences(
                                        "com.google.firebase.appcheck.debug.store.$key",
                                        Context.MODE_PRIVATE
                                    ).getString("com.google.firebase.appcheck.debug.DEBUG_SECRET", null)
                                }.getOrNull()
                            } else null

                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                color = SurfaceCard,
                                shape = MaterialTheme.shapes.medium,
                                border = BorderStroke(1.dp, BorderStrong)
                            ) {
                                Column(
                                    modifier = Modifier.padding(14.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text(
                                        text = "AI Brief Unavailable: ${d.aiError}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = NeutralGray
                                    )
                                    if (!debugToken.isNullOrBlank()) {
                                        Text(
                                            text = "Debug Token: $debugToken",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = PureWhite
                                        )
                                    }
                                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                        OutlinedButton(
                                            onClick = { viewModel.retryAiSynthesis() },
                                            modifier = Modifier.heightIn(min = 48.dp)
                                        ) {
                                            Text("Retry AI Brief", color = PureWhite)
                                        }
                                        if (!debugToken.isNullOrBlank()) {
                                            OutlinedButton(
                                                onClick = {
                                                    val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                                                    cm.setPrimaryClip(ClipData.newPlainText("AppCheck Debug Token", debugToken))
                                                    Toast.makeText(context, "Debug token copied", Toast.LENGTH_SHORT).show()
                                                },
                                                modifier = Modifier.heightIn(min = 48.dp)
                                            ) {
                                                Text("Copy Token", color = PureWhite)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Patch Status Verdict Banner
                    item {
                        PatchVerdictBanner(
                            patchStatus = d.patchStatus,
                            patchSummary = d.aiBrief?.patchSummary,
                            patchedVersions = d.patchedVersions,
                            kevRequiredAction = d.kevRequiredAction,
                            kevDueDate = d.kevDueDate
                        )
                    }

                    // Root Access Privilege Escalation Verdict
                    item {
                        RootAccessVerdictCard(
                            canGrantRoot = d.canGrantRoot,
                            risk = d.rootAccessRisk,
                            reason = d.rootAccessReason
                        )
                    }

                    // Things to Avoid Card
                    item {
                        ThingsToAvoidCard(
                            thingsToAvoid = d.aiBrief?.thingsToAvoid.orEmpty(),
                            isAiLoading = state.isAiLoading
                        )
                    }

                    // Check Your Installed Version Inline Verifier
                    item {
                        VersionVerifierCard(
                            versionInput = state.versionCheckInput,
                            onVersionInputChange = { viewModel.updateVersionCheckInput(it) },
                            onVerify = { viewModel.verifyInstalledVersion() },
                            result = state.versionCheckResult
                        )
                    }

                    // Remediation Steps
                    val steps = d.aiBrief?.remediationSteps.orEmpty()
                    if (steps.isNotEmpty()) {
                        item {
                            Surface(
                                modifier = Modifier.fillMaxWidth(),
                                color = SurfaceCard,
                                shape = MaterialTheme.shapes.medium,
                                border = BorderStroke(1.dp, BorderSubtle)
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
                                            imageVector = Icons.Filled.CheckCircle,
                                            contentDescription = null,
                                            tint = PureWhite,
                                            modifier = Modifier.size(18.dp)
                                        )
                                        Text(
                                            text = stringResource(R.string.dossier_remediation_title).uppercase(),
                                            style = MaterialTheme.typography.titleSmall,
                                            color = PureWhite
                                        )
                                    }
                                    steps.forEachIndexed { idx, step ->
                                        Row(
                                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                                            verticalAlignment = Alignment.Top
                                        ) {
                                            Text(
                                                text = "${idx + 1}.",
                                                style = MaterialTheme.typography.labelLarge,
                                                color = PureWhite
                                            )
                                            Text(
                                                text = step,
                                                style = MaterialTheme.typography.bodyMedium,
                                                color = NeutralGray
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Technical Telemetry
                    item {
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            color = SurfaceCard,
                            shape = MaterialTheme.shapes.medium,
                            border = BorderStroke(1.dp, BorderSubtle)
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = stringResource(R.string.dossier_telemetry_title).uppercase(),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = NeutralGray
                                )

                                if (!d.aiBrief?.attackVectorPlainEnglish.isNullOrBlank()) {
                                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        Text(
                                            text = "ATTACK VECTOR & IMPACT",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = PureWhite
                                        )
                                        Text(
                                            text = d.aiBrief?.attackVectorPlainEnglish.orEmpty(),
                                            style = MaterialTheme.typography.bodySmall,
                                            color = NeutralGray
                                        )
                                    }
                                }

                                if (!d.cvssVector.isNullOrBlank()) {
                                    Text(
                                        text = "CVSS: ${d.cvssVector}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = OffWhite
                                    )
                                }

                                if (d.cweIds.isNotEmpty() || !d.aiBrief?.cwePlainEnglish.isNullOrBlank()) {
                                    Text(
                                        text = buildString {
                                            if (d.cweIds.isNotEmpty()) append("Weakness: ${d.cweIds.joinToString(", ")}")
                                            if (!d.aiBrief?.cwePlainEnglish.isNullOrBlank()) {
                                                if (isNotEmpty()) append(" — ")
                                                append(d.aiBrief?.cwePlainEnglish)
                                            }
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = NeutralGray
                                    )
                                }

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = "Published: ${d.publishedDate ?: "N/A"}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = NeutralGray
                                    )
                                    Text(
                                        text = "Modified: ${d.lastModifiedDate ?: "N/A"}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = NeutralGray
                                    )
                                }
                            }
                        }
                    }

                    // References
                    if (d.references.isNotEmpty()) {
                        item {
                            ReferencesCard(references = d.references)
                        }
                    }

                    // Ask LC Security Analyst
                    item {
                        AnalystChatCard(
                            dossier = d,
                            messages = state.analystMessages,
                            isReplying = state.isAnalystReplying,
                            error = state.analystError,
                            onAsk = { viewModel.askAnalyst(it) }
                        )
                    }
                }
            }
        }
    }
}
