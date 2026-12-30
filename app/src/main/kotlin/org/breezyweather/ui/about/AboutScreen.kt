/*
 * This file is part of Breezy Weather.
 *
 * Breezy Weather is free software: you can redistribute it and/or modify it
 * under the terms of the GNU Lesser General Public License as published by the
 * Free Software Foundation, version 3 of the License.
 *
 * Breezy Weather is distributed in the hope that it will be useful, but
 * WITHOUT ANY WARRANTY; without even the implied warranty of MERCHANTABILITY
 * or FITNESS FOR A PARTICULAR PURPOSE. See the GNU Lesser General Public
 * License for more details.
 *
 * You should have received a copy of the GNU Lesser General Public License
 * along with Breezy Weather. If not, see <https://www.gnu.org/licenses/>.
 */

package org.breezyweather.ui.about

import androidx.activity.compose.LocalActivity
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.animation.Crossfade
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.focusable
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.work.WorkInfo
import kotlinx.coroutines.launch
import org.breezyweather.BreezyWeather
import org.breezyweather.BuildConfig
import org.breezyweather.R
import org.breezyweather.background.updater.interactor.GetApplicationRelease
import org.breezyweather.background.updater.OtaWorkSelection
import org.breezyweather.background.updater.AppUpdateDownloadWorker
import org.breezyweather.background.updater.model.Release
import org.breezyweather.common.extensions.currentLocale
import org.breezyweather.common.extensions.plus
import org.breezyweather.common.extensions.withIOContext
import org.breezyweather.common.extensions.withUIContext
import org.breezyweather.common.utils.helpers.SnackbarHelper
import org.breezyweather.data.appCreators
import org.breezyweather.data.appContributors
import org.breezyweather.data.appTranslators
import org.breezyweather.ui.support.SupportSection
import org.breezyweather.ui.common.composables.AlertDialogLink
import org.breezyweather.ui.common.widgets.Material3ExpressiveCardListItem
import org.breezyweather.ui.common.widgets.Material3Scaffold
import org.breezyweather.ui.common.widgets.generateCollapsedScrollBehavior
import org.breezyweather.ui.common.widgets.getCardListItemMarginDp
import org.breezyweather.ui.common.widgets.insets.FitStatusBarTopAppBar
import org.breezyweather.ui.common.widgets.insets.bottomInsetItem
import org.breezyweather.ui.settings.preference.SmallSeparatorItem
import org.breezyweather.ui.settings.preference.largeSeparatorItem
import org.breezyweather.ui.theme.compose.themeRipple
import org.breezyweather.ui.common.widgets.tvDpadList

internal class AboutAppLinkItem(
    @DrawableRes val iconId: Int,
    @StringRes val titleId: Int,
    val onClick: () -> Unit,
)

@Composable
internal fun AboutScreen(
    onBackPressed: () -> Unit,
    aboutViewModel: AboutViewModel = viewModel(),
) {
    val scrollBehavior = generateCollapsedScrollBehavior()

    val scope = rememberCoroutineScope()
    val isCheckingUpdates = remember { mutableStateOf(false) }
    val pendingUpdate = remember { mutableStateOf<GetApplicationRelease.Result.NewUpdate?>(null) }
    val currentReleaseNotes = remember { mutableStateOf<Release?>(null) }
    val observedActiveWork = remember { mutableStateOf<java.util.UUID?>(null) }

    val context = LocalContext.current
    val activity = LocalActivity.current

    val downloadWorkInfo = produceState<WorkInfo?>(initialValue = null) {
        aboutViewModel.downloadState(context).collect { value = it }
    }.value
    val downloadInProgress = OtaWorkSelection.isActive(downloadWorkInfo)
    val readyDownload = OtaWorkSelection.ready(context, downloadWorkInfo)
    val downloadedApk = readyDownload?.takeIf { ready ->
        val candidate = pendingUpdate.value?.release
        candidate?.versionCode == ready.versionCode &&
            (candidate?.getDownloadAsset()?.sha256?.let { it == ready.sha256 } ?: true)
    }

    LaunchedEffect(downloadWorkInfo?.id, downloadWorkInfo?.state) {
        if (downloadInProgress) {
            observedActiveWork.value = downloadWorkInfo?.id
        } else if (readyDownload != null) {
            observedActiveWork.value = null
            val candidate = pendingUpdate.value?.release
            if ((candidate?.versionCode ?: 0) < readyDownload.versionCode ||
                (candidate?.versionCode == readyDownload.versionCode &&
                    (candidate?.getDownloadAsset()?.sha256?.let { it == readyDownload.sha256 } ?: true))) {
                pendingUpdate.value = GetApplicationRelease.Result.NewUpdate(
                    Release(readyDownload.version, readyDownload.info, "", emptyList(), readyDownload.versionCode)
                )
            }
        } else {
            if (downloadWorkInfo?.state == WorkInfo.State.FAILED && observedActiveWork.value == downloadWorkInfo.id) {
                SnackbarHelper.showSnackbar(
                    downloadWorkInfo.outputData.getString(AppUpdateDownloadWorker.KEY_ERROR)
                        ?: "No se pudo verificar la actualización"
                )
            }
            observedActiveWork.value = null
        }
    }

    val linkToOpen = rememberSaveable { mutableStateOf("") }
    val dialogLinkOpenState = rememberSaveable { mutableStateOf(false) }

    val showCredits = rememberSaveable { mutableStateOf(false) }
    val locale = context.currentLocale
    val language = locale.language
    val languageWithCountry = locale.language + (if (!locale.country.isNullOrEmpty()) "_r" + locale.country else "")
    var filteredTranslators = appTranslators.filter {
        it.lang.contains(language) || it.lang.contains(languageWithCountry)
    }
    if (filteredTranslators.isEmpty()) {
        // No translators found? Language doesn’t exist, so defaulting to English
        filteredTranslators = appTranslators.filter { it.lang.contains("en") }
    }

    val contactLinks = buildList {
        BuildConfig.SOURCE_CODE_LINK.takeIf {
            it.startsWith("https://") &&
                (
                    !BuildConfig.SOURCE_CODE_LINK.contains("breezy", ignoreCase = true) ||
                        BreezyWeather.instance.isSignedByBreezy ||
                        BreezyWeather.instance.debugMode
                    )
        }?.let {
            add(
                AboutAppLinkItem(
                    iconId = R.drawable.ic_code,
                    titleId = R.string.about_source_code
                ) {
                    linkToOpen.value = it
                    dialogLinkOpenState.value = true
                }
            )
        }
        BuildConfig.CONTACT_MATRIX.takeIf {
            it.startsWith("https://") &&
                (
                    !BuildConfig.CONTACT_MATRIX.contains("breezy", ignoreCase = true) ||
                        BreezyWeather.instance.isSignedByBreezy ||
                        BreezyWeather.instance.debugMode
                    )
        }?.let {
            add(
                AboutAppLinkItem(
                    iconId = R.drawable.ic_forum,
                    titleId = R.string.about_matrix
                ) {
                    linkToOpen.value = it
                    dialogLinkOpenState.value = true
                }
            )
        }
    }

    val isUpdateCheckerEnabled = remember {
        BreezyWeather.instance.isGitHubUpdateCheckerEnabled ||
            (
                BuildConfig.RELEASES_LINK.isNotEmpty() &&
                    (
                        !BuildConfig.RELEASES_LINK.contains("breezy", ignoreCase = true) ||
                            BreezyWeather.instance.isSignedByBreezy ||
                            BreezyWeather.instance.debugMode
                        )
                )
    }

    Material3Scaffold(
        modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection),
        topBar = {
            FitStatusBarTopAppBar(
                title = stringResource(R.string.action_about),
                onBackPressed = onBackPressed,
                scrollBehavior = scrollBehavior
            )
        }
    ) {
        val tvListState = androidx.compose.foundation.lazy.rememberLazyListState()
        LazyColumn(
            state = tvListState,
            modifier = Modifier.fillMaxHeight().tvDpadList(tvListState),
            contentPadding = it.plus(
                PaddingValues(horizontal = dimensionResource(R.dimen.normal_margin))
            )
        ) {
            item {
                Header()
            }
            if (isUpdateCheckerEnabled) {
                item {
                    AboutAppLink(
                        isFirst = true,
                        isLast = true,
                        icon = {
                            // Use crossfade animation to prevent the progress indicator from flickering when repeatedly
                            // pressing the update card as this causes the loading state to change back and forth almost
                            // instantly.
                            Crossfade(
                                targetState = isCheckingUpdates.value,
                                label = ""
                            ) { loading ->
                                when (loading) {
                                    false -> {
                                        Icon(
                                            painter = painterResource(R.drawable.ic_sync),
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.onSurface
                                        )
                                    }

                                    true -> {
                                        CircularProgressIndicator(
                                            modifier = Modifier.size(24.dp),
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    }
                                }
                            }
                        },
                        title = stringResource(R.string.about_check_for_app_updates),
                        onClick = {
                            if (BreezyWeather.instance.isGitHubUpdateCheckerEnabled) {
                                if (!isCheckingUpdates.value) {
                                    scope.launch {
                                        isCheckingUpdates.value = true

                                        withUIContext {
                                            try {
                                                when (
                                                    val result = withIOContext {
                                                        aboutViewModel.checkForUpdate(
                                                            context,
                                                            forceCheck = true
                                                        )
                                                    }
                                                ) {
                                                    is GetApplicationRelease.Result.NewUpdate -> {
                                                        pendingUpdate.value = result
                                                    }

                                                    is GetApplicationRelease.Result.NoNewUpdate -> {
                                                        currentReleaseNotes.value = result.release.takeIf { it.info.isNotBlank() }
                                                        SnackbarHelper.showSnackbar(
                                                            context.getString(R.string.about_no_new_updates) +
                                                                " (${BuildConfig.VERSION_NAME}, código ${BuildConfig.VERSION_CODE})"
                                                        )
                                                    }

                                                    is GetApplicationRelease.Result.OsTooOld -> {
                                                        SnackbarHelper.showSnackbar(
                                                            context.getString(
                                                                R.string.about_update_check_eol
                                                            )
                                                        )
                                                    }

                                                    else -> {}
                                                }
                                            } catch (e: Exception) {
                                                e.message?.let { msg ->
                                                    SnackbarHelper.showSnackbar(
                                                        msg
                                                    )
                                                }
                                                e.printStackTrace()
                                            } finally {
                                                isCheckingUpdates.value = false
                                            }
                                        }
                                    }
                                }
                            } else {
                                SnackbarHelper.showSnackbar("Las actualizaciones integradas no están disponibles")
                            }
                        }
                    )
                }
            }
            largeSeparatorItem()

            if (contactLinks.isNotEmpty()) {
                item {
                    SectionTitle(stringResource(R.string.about_contact))
                }
                itemsIndexed(contactLinks) { index, item ->
                    AboutAppLink(
                        iconId = item.iconId,
                        title = stringResource(item.titleId),
                        isFirst = index == 0,
                        isLast = index == contactLinks.lastIndex,
                        onClick = item.onClick
                    )
                    if (index != contactLinks.lastIndex) {
                        SmallSeparatorItem()
                    }
                }
                largeSeparatorItem()
            }

            // La colaboración se muestra cerca del inicio de Acerca de, no al final de la pantalla.
            item { SupportSection() }
            largeSeparatorItem()

            item { SectionTitle(stringResource(R.string.about_app)) }
            item {
                AboutAppLink(
                    iconId = R.drawable.ic_share,
                    title = stringResource(R.string.alertaec_share_title),
                    isFirst = true,
                    isLast = activity == null,
                    onClick = { shareAlertaEc(context) }
                )
            }
            if (activity != null) {
                item { SmallSeparatorItem() }
            }
            if (activity != null) {
                itemsIndexed(aboutViewModel.getAboutAppLinks(activity)) { index, item ->
                    AboutAppLink(
                        iconId = item.iconId,
                        title = stringResource(item.titleId),
                        isFirst = index == 0,
                        isLast = index == aboutViewModel.getAboutAppLinks(activity).lastIndex,
                        onClick = item.onClick
                    )
                    if (index != aboutViewModel.getAboutAppLinks(activity).lastIndex) {
                        SmallSeparatorItem()
                    }
                }
            }

            largeSeparatorItem()
            item { SectionTitle(stringResource(R.string.alertaec_creators_title)) }
            itemsIndexed(appCreators) { index, item ->
                ContributorView(
                    name = item.name,
                    contribution = item.contribution,
                    isFirst = index == 0,
                    isLast = index == appCreators.lastIndex
                ) {
                    linkToOpen.value = item.link
                    if (linkToOpen.value.isNotEmpty()) {
                        dialogLinkOpenState.value = true
                    }
                }
                if (index != appCreators.lastIndex) {
                    SmallSeparatorItem()
                }
            }
            largeSeparatorItem()
            item {
                TextButton(onClick = { showCredits.value = !showCredits.value }) {
                    Text(stringResource(R.string.about_contributors) + " / " + stringResource(R.string.about_translators))
                }
            }
            if (showCredits.value) {
                item {
                    Text(
                        text = stringResource(R.string.alertaec_base_credits),
                        modifier = Modifier.padding(16.dp),
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
                item { SectionTitle(stringResource(R.string.about_contributors)) }
                itemsIndexed(appContributors) { index, item ->
                    ContributorView(
                        name = item.name,
                        contribution = item.contribution,
                        isFirst = index == 0,
                        isLast = index == appContributors.lastIndex
                    ) {
                        linkToOpen.value = item.link
                        if (linkToOpen.value.isNotEmpty()) {
                            dialogLinkOpenState.value = true
                        }
                    }
                    if (index != appContributors.lastIndex) {
                        SmallSeparatorItem()
                    }
                }

                largeSeparatorItem()
                item { SectionTitle(stringResource(R.string.about_translators)) }
                itemsIndexed(filteredTranslators) { index, item ->
                    ContributorView(
                        name = item.name,
                        isFirst = index == 0,
                        isLast = index == filteredTranslators.lastIndex
                    ) {
                        linkToOpen.value = when {
                            !item.github.isNullOrEmpty() -> "https://github.com/${item.github}"
                            !item.weblate.isNullOrEmpty() -> "https://hosted.weblate.org/user/${item.weblate}/"
                            !item.mail.isNullOrEmpty() -> "mailto:${item.mail}"
                            !item.url.isNullOrEmpty() -> item.url
                            else -> ""
                        }
                        if (linkToOpen.value.isNotEmpty()) {
                            dialogLinkOpenState.value = true
                        }
                    }
                    if (index != filteredTranslators.lastIndex) {
                        SmallSeparatorItem()
                    }
                }
            }

            bottomInsetItem(
                extraHeight = getCardListItemMarginDp(context).dp
            )
        }

        if (dialogLinkOpenState.value) {
            AlertDialogLink(
                onClose = { dialogLinkOpenState.value = false },
                linkToOpen = linkToOpen.value
            )
        }

        pendingUpdate.value?.let { update ->
            AlertDialog(
                onDismissRequest = { if (!downloadInProgress) pendingUpdate.value = null },
                title = { Text("¡Hay una nueva versión disponible!") },
                text = {
                    Column {
                        Text("Actualización de ${BuildConfig.VERSION_NAME} a ${update.release.version}")
                        if (update.release.info.isNotBlank()) {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(update.release.info.take(2_000))
                        }
                        update.release.getDownloadAsset()?.bytes?.takeIf { it > 0 }?.let { bytes ->
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("Tamaño de descarga: ${bytes / 1024 / 1024} MB")
                        }
                        downloadWorkInfo?.progress?.getInt(AppUpdateDownloadWorker.KEY_PROGRESS, -1)
                            ?.takeIf { downloadInProgress && it >= 0 }?.let { progress ->
                            Spacer(modifier = Modifier.height(12.dp))
                            CircularProgressIndicator()
                            Text("Descargando: $progress%")
                        }
                        downloadedApk?.let {
                            Spacer(modifier = Modifier.height(8.dp))
                            Text("APK verificada: SHA-256, firma, package, versionCode y ABI")
                        }
                    }
                },
                confirmButton = {
                    Button(
                        enabled = !downloadInProgress,
                        onClick = {
                            scope.launch {
                                try {
                                    if (downloadedApk != null) {
                                        val apk = downloadedApk.file
                                        if (!OtaWorkSelection.stillValid(context, downloadedApk)) {
                                            pendingUpdate.value = null
                                            SnackbarHelper.showSnackbar("La APK ya no está disponible. Busca actualizaciones nuevamente.")
                                        } else if (!aboutViewModel.canInstallUpdates(context)) {
                                            context.startActivity(aboutViewModel.unknownSourcesSettingsIntent(context))
                                        } else {
                                            context.startActivity(aboutViewModel.installIntent(context, apk))
                                        }
                                    } else if (update.release.getDownloadAsset() != null) {
                                        aboutViewModel.enqueueDownload(context, update.release)
                                    } else {
                                        pendingUpdate.value = null
                                        SnackbarHelper.showSnackbar("Busca actualizaciones nuevamente para descargar la APK.")
                                    }
                                } catch (error: Exception) {
                                    SnackbarHelper.showSnackbar(error.message ?: "No se pudo preparar la actualización")
                                }
                            }
                        }
                    ) { Text(when { downloadInProgress -> "Descargando actualización..."; downloadedApk == null -> "Descargar y actualizar"; else -> "Instalar actualización" }) }
                },
                dismissButton = {
                    TextButton(
                        onClick = {
                            if (downloadInProgress) {
                                aboutViewModel.cancelDownload(context)
                            } else {
                                pendingUpdate.value = null
                            }
                        }
                    ) { Text(if (downloadInProgress) "Cancelar descarga" else "Más tarde") }
                }
            )
        }

        currentReleaseNotes.value?.let { release ->
            AlertDialog(
                onDismissRequest = { currentReleaseNotes.value = null },
                title = { Text("Novedades de ALERTA EC ${release.version}") },
                text = { Text(release.info.take(4_000)) },
                confirmButton = {
                    TextButton(onClick = { currentReleaseNotes.value = null }) {
                        Text("Cerrar")
                    }
                },
            )
        }
    }

    LaunchedEffect(isUpdateCheckerEnabled) {
        if (!isUpdateCheckerEnabled || !BreezyWeather.instance.isGitHubUpdateCheckerEnabled) return@LaunchedEffect
        isCheckingUpdates.value = true
        try {
            when (val result = withIOContext { aboutViewModel.checkForUpdate(context, forceCheck = true) }) {
                is GetApplicationRelease.Result.NewUpdate -> pendingUpdate.value = result
                is GetApplicationRelease.Result.NoNewUpdate -> {
                    currentReleaseNotes.value = result.release.takeIf { it.info.isNotBlank() }
                }
                else -> Unit
            }
        } catch (error: Exception) {
            android.util.Log.w("AlertaEcUpdater", "No se pudo cargar novedades", error)
        } finally {
            isCheckingUpdates.value = false
        }
    }
}

@Composable
private fun Header() {
    Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp, vertical = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Image(
            painter = painterResource(R.drawable.alertaec_logo_acerca),
            contentDescription = null,
            modifier = Modifier.size(112.dp)
        )
        Spacer(
            modifier = Modifier
                .height(dimensionResource(R.dimen.small_margin))
                .fillMaxWidth()
        )
        Text(
            text = stringResource(R.string.brand_name),
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurface,
            style = MaterialTheme.typography.headlineMedium
        )
        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = stringResource(R.string.alertaec_credit_company),
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.titleMedium,
            textAlign = TextAlign.Center
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = versionFormatted,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            style = MaterialTheme.typography.labelLarge
        )
    }
}

@Composable
private fun SectionTitle(title: String) {
    Text(
        text = title,
        modifier = Modifier.padding(dimensionResource(R.dimen.normal_margin)),
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        style = MaterialTheme.typography.labelMedium
    )
}

private val versionFormatted: String
    get() = when {
        BuildConfig.DEBUG -> "Debug ${BuildConfig.COMMIT_SHA}"
        else -> "Release ${BuildConfig.VERSION_NAME}"
    }

@Composable
private fun AboutAppLink(
    icon: @Composable () -> Unit,
    title: String,
    isFirst: Boolean = false,
    isLast: Boolean = false,
    onClick: () -> Unit,
) {
    Material3ExpressiveCardListItem(isFirst = isFirst, isLast = isLast) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = themeRipple(),
                    onClick = onClick
                )
                // Explicit D-pad target for older Android TV Compose focus traversal.
                .focusable()
                .padding(dimensionResource(R.dimen.normal_margin)),
            verticalAlignment = Alignment.CenterVertically
        ) {
            icon()
            Spacer(modifier = Modifier.width(dimensionResource(R.dimen.normal_margin)))
            Text(
                text = title,
                color = MaterialTheme.colorScheme.onSurface,
                style = MaterialTheme.typography.titleMedium
            )
        }
    }
}

@Composable
private fun AboutAppLink(
    @DrawableRes iconId: Int,
    title: String,
    isFirst: Boolean = false,
    isLast: Boolean = false,
    onClick: () -> Unit,
) {
    AboutAppLink(
        icon = {
            Icon(
                painter = painterResource(iconId),
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurface
            )
        },
        title = title,
        isFirst = isFirst,
        isLast = isLast,
        onClick = onClick
    )
}

@Composable
private fun ContributorView(
    name: String,
    @StringRes contribution: Int? = null,
    isFirst: Boolean = false,
    isLast: Boolean = false,
    onClick: () -> Unit,
) {
    Material3ExpressiveCardListItem(isFirst = isFirst, isLast = isLast) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = themeRipple(),
                    onClick = {
                        onClick()
                    }
                )
                .padding(dimensionResource(R.dimen.normal_margin))
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = name,
                    color = MaterialTheme.colorScheme.onSurface,
                    style = MaterialTheme.typography.titleMedium
                )
            }
            if (contribution != null) {
                Text(
                    text = stringResource(contribution),
                    style = MaterialTheme.typography.bodyLarge
                )
            }
        }
    }
}
