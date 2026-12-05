package com.cynorra.luxurycasino.core.settings

import android.app.Activity
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import kotlinx.coroutines.launch
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import com.cynorra.luxurycasino.R
import com.cynorra.luxurycasino.core.i18n.AppLanguage
import com.cynorra.luxurycasino.core.i18n.AppLocaleManager
import com.cynorra.luxurycasino.core.ui.LuxuryMetallicButton
import com.cynorra.luxurycasino.core.ui.LuxuryModalSurface
import com.cynorra.luxurycasino.core.ui.bouncyClickable
import com.cynorra.luxurycasino.ui.theme.CasinoBackgroundDeep
import com.cynorra.luxurycasino.ui.theme.CasinoGold
import com.cynorra.luxurycasino.ui.theme.CasinoGoldLight
import com.cynorra.luxurycasino.ui.theme.CasinoMuted
import com.cynorra.luxurycasino.ui.theme.CasinoThemeManager
import com.cynorra.luxurycasino.ui.theme.CasinoThemeMode
import com.cynorra.luxurycasino.ui.theme.LocalCasinoPalette

@Composable
fun SettingsDialog(
    soundEnabled: Boolean,
    hapticsEnabled: Boolean,
    onSoundToggle: (Boolean) -> Unit,
    onHapticsToggle: (Boolean) -> Unit,
    onResetWallet: () -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    var showResponsibleDialog by remember { mutableStateOf(false) }
    var selectedLanguage by remember { mutableStateOf(AppLocaleManager.getSavedLanguage(context)) }

    if (showResponsibleDialog) {
        ResponsibleGamingDialog(
            onDismiss = { showResponsibleDialog = false }
        )
    }

    Dialog(onDismissRequest = onDismiss) {
        LuxuryModalSurface(modifier = Modifier.fillMaxWidth()) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = stringResource(R.string.settings_title),
                    color = CasinoGoldLight,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 2.sp
                )

                Spacer(modifier = Modifier.height(18.dp))

                // Dil Seçimi (Sistem / Türkçe / English)
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = stringResource(R.string.settings_language_title),
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                    Text(
                        text = stringResource(R.string.settings_language_sub),
                        color = CasinoMuted,
                        fontSize = 10.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val options = listOf(
                            AppLanguage.SYSTEM to stringResource(R.string.lang_system),
                            AppLanguage.TURKISH to stringResource(R.string.lang_turkish),
                            AppLanguage.ENGLISH to stringResource(R.string.lang_english)
                        )
                        options.forEach { (lang, label) ->
                            val active = selectedLanguage == lang
                            val shape = RoundedCornerShape(10.dp)
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(36.dp)
                                    .bouncyClickable {
                                        if (selectedLanguage != lang) {
                                            selectedLanguage = lang
                                            AppLocaleManager.setLanguage(context, lang)
                                            onDismiss()
                                            // ViewModel'ler dil değişiminde yeniden recreate'ten sağ çıkar; eski dildeki
                                            // durum mesajları kalmasın diye store temizlenir (cüzdan DataStore'da kalıcıdır).
                                            (context as? androidx.activity.ComponentActivity)?.viewModelStore?.clear()
                                            (context as? Activity)?.recreate()
                                        }
                                    }
                                    .clip(shape)
                                    .background(if (active) CasinoGold else Color.White.copy(alpha = 0.06f))
                                    .border(
                                        width = 1.dp,
                                        color = if (active) CasinoGoldLight else CasinoGold.copy(alpha = 0.25f),
                                        shape = shape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = label,
                                    color = if (active) CasinoBackgroundDeep else Color.White,
                                    fontSize = 11.sp,
                                    fontWeight = if (active) FontWeight.Black else FontWeight.SemiBold
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Bulut (Firebase) senkron durumu
                val cloudStatus by com.cynorra.luxurycasino.core.backend.CloudSyncManager.get(context.applicationContext)
                    .status.collectAsState()
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = stringResource(R.string.settings_cloud_title),
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                    Text(
                        text = stringResource(
                            when (cloudStatus) {
                                com.cynorra.luxurycasino.core.backend.SyncStatus.SYNCED -> R.string.cloud_status_synced
                                com.cynorra.luxurycasino.core.backend.SyncStatus.CONNECTING -> R.string.cloud_status_connecting
                                com.cynorra.luxurycasino.core.backend.SyncStatus.OFFLINE -> R.string.cloud_status_offline
                                com.cynorra.luxurycasino.core.backend.SyncStatus.DISABLED -> R.string.cloud_status_disabled
                            }
                        ),
                        color = if (cloudStatus == com.cynorra.luxurycasino.core.backend.SyncStatus.SYNCED) CasinoGold else CasinoMuted,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Open Design Tema Seçici (Altın Lüks / Monokrom / Zümrüt)
                val activePalette = LocalCasinoPalette.current
                val currentTheme = CasinoThemeManager.currentMode
                Column(modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = stringResource(R.string.settings_theme_title),
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                    Text(
                        text = stringResource(R.string.settings_theme_sub),
                        color = CasinoMuted,
                        fontSize = 10.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val themes = listOf(
                            CasinoThemeMode.GOLD_LUXURY to stringResource(R.string.theme_gold),
                            CasinoThemeMode.MONOCHROME_OBSIDIAN to stringResource(R.string.theme_mono),
                            CasinoThemeMode.EMERALD_GLASS to stringResource(R.string.theme_emerald)
                        )
                        themes.forEach { (mode, label) ->
                            val active = currentTheme == mode
                            val shape = RoundedCornerShape(10.dp)
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(36.dp)
                                    .bouncyClickable {
                                        CasinoThemeManager.setTheme(context.applicationContext, mode)
                                    }
                                    .clip(shape)
                                    .background(if (active) activePalette.primaryAccent else Color.White.copy(alpha = 0.06f))
                                    .border(
                                        width = 1.dp,
                                        color = if (active) activePalette.primaryAccentLight else activePalette.primaryAccent.copy(alpha = 0.25f),
                                        shape = shape
                                    ),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = label,
                                    color = if (active) activePalette.onPrimaryAccent else Color.White,
                                    fontSize = 11.sp,
                                    fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                    maxLines = 1
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Ses Efektleri
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            stringResource(R.string.settings_sound_title),
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                        Text(
                            stringResource(R.string.settings_sound_sub),
                            color = CasinoMuted,
                            fontSize = 10.sp
                        )
                    }
                    Switch(
                        checked = soundEnabled,
                        onCheckedChange = onSoundToggle,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.Black,
                            checkedTrackColor = CasinoGold,
                            uncheckedThumbColor = Color.Gray,
                            uncheckedTrackColor = Color.DarkGray
                        )
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Titreşim
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            stringResource(R.string.settings_haptics_title),
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                        Text(
                            stringResource(R.string.settings_haptics_sub),
                            color = CasinoMuted,
                            fontSize = 10.sp
                        )
                    }
                    Switch(
                        checked = hapticsEnabled,
                        onCheckedChange = onHapticsToggle,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.Black,
                            checkedTrackColor = CasinoGold,
                            uncheckedThumbColor = Color.Gray,
                            uncheckedTrackColor = Color.DarkGray
                        )
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Hatırlatma bildirimleri
                val settingsRepo = remember { SettingsRepository(context.applicationContext) }
                val notifOn by settingsRepo.notificationsEnabledFlow.collectAsState(initial = true)
                val notifScope = androidx.compose.runtime.rememberCoroutineScope()
                val permLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
                    androidx.activity.result.contract.ActivityResultContracts.RequestPermission()
                ) { }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(stringResource(R.string.settings_notifications_title), color = Color.White, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        Text(stringResource(R.string.settings_notifications_sub), color = CasinoMuted, fontSize = 10.sp)
                    }
                    Switch(
                        checked = notifOn,
                        onCheckedChange = { on ->
                            notifScope.launch { settingsRepo.setNotificationsEnabled(on) }
                            if (on) {
                                com.cynorra.luxurycasino.core.notify.ReminderWorker.schedule(context.applicationContext)
                                if (android.os.Build.VERSION.SDK_INT >= 33) permLauncher.launch(android.Manifest.permission.POST_NOTIFICATIONS)
                            } else {
                                com.cynorra.luxurycasino.core.notify.ReminderWorker.cancel(context.applicationContext)
                            }
                        },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color.Black,
                            checkedTrackColor = CasinoGold,
                            uncheckedThumbColor = Color.Gray,
                            uncheckedTrackColor = Color.DarkGray
                        )
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                if (com.cynorra.luxurycasino.BuildConfig.PRIVACY_POLICY_URL.isNotBlank()) {
                    TextButton(
                        onClick = {
                            runCatching {
                                context.startActivity(
                                    android.content.Intent(
                                        android.content.Intent.ACTION_VIEW,
                                        android.net.Uri.parse(com.cynorra.luxurycasino.BuildConfig.PRIVACY_POLICY_URL)
                                    )
                                )
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(stringResource(R.string.settings_privacy_policy), color = CasinoGold, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }

                val privacyOptionsRequired by com.cynorra.luxurycasino.core.ads.ConsentManager.privacyOptionsRequired.collectAsState()
                if (privacyOptionsRequired) {
                    TextButton(
                        onClick = {
                            (context as? android.app.Activity)?.let {
                                com.cynorra.luxurycasino.core.ads.ConsentManager.showPrivacyOptions(it)
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(stringResource(R.string.settings_ad_privacy), color = CasinoGold, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    }
                }

                TextButton(
                    onClick = { showResponsibleDialog = true },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = stringResource(R.string.settings_responsible_gaming),
                        color = CasinoGold,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                TextButton(
                    onClick = onResetWallet,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = stringResource(R.string.settings_reset_wallet),
                        color = Color(0xFFE57373),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                LuxuryMetallicButton(
                    text = stringResource(R.string.btn_save),
                    onClick = onDismiss,
                    height = 46.dp
                )
            }
        }
    }
}
