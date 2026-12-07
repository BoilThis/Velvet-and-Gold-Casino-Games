package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.audio.CasinoAudioEngine
import com.example.data.CasinoRepository
import com.example.data.local.CasinoDatabase
import com.example.data.local.WalletPreferences
import com.example.ui.CasinoViewModel
import com.example.ui.LobbyScreen
import com.example.ui.SlotCabinetScreen
import com.example.ui.SlotCabinetViewModel
import com.example.ui.components.CashierVaultSheet
import com.example.ui.components.InteractiveWheelOverlay
import com.example.ui.theme.VelvetGoldTheme

class MainActivity : ComponentActivity() {

    private lateinit var repository: CasinoRepository
    private lateinit var audioEngine: CasinoAudioEngine

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
        )

        val db = CasinoDatabase.getInstance(applicationContext)
        val prefs = WalletPreferences(applicationContext)
        repository = CasinoRepository(db.casinoDao(), prefs)
        audioEngine = CasinoAudioEngine()

        setContent {
            VelvetGoldTheme {
                VelvetGoldCasinoApp(
                    repository = repository,
                    audioEngine = audioEngine,
                )
            }
        }
    }
}

@Composable
fun VelvetGoldCasinoApp(
    repository: CasinoRepository,
    audioEngine: CasinoAudioEngine,
) {
    val casinoViewModel: CasinoViewModel = viewModel(
        factory = CasinoViewModel.Factory(repository, audioEngine),
    )
    val lobbyState by casinoViewModel.lobbyState.collectAsStateWithLifecycle()

    Box(modifier = Modifier.fillMaxSize()) {
        val activeMachine = lobbyState.activeMachine
        if (activeMachine == null) {
            LobbyScreen(
                state = lobbyState,
                onSelectMachine = { casinoViewModel.openMachine(it) },
                onToggleCreditsMode = { casinoViewModel.toggleCreditsMode() },
                onToggleSound = { casinoViewModel.toggleSound() },
                onOpenDailyWheel = { casinoViewModel.openDailyBonusWheel() },
                onOpenCashierVault = { casinoViewModel.openCashierVault() },
            )
        } else {
            val cabinetViewModel: SlotCabinetViewModel = viewModel(
                key = "cabinet_${activeMachine.id}",
                factory = SlotCabinetViewModel.Factory(activeMachine, repository, audioEngine),
            )
            SlotCabinetScreen(
                cabinetViewModel = cabinetViewModel,
                wallet = lobbyState.wallet,
                vipTier = lobbyState.vipTier,
                onBackToLobby = { casinoViewModel.returnToLobby() },
                onToggleCreditsMode = { casinoViewModel.toggleCreditsMode() },
                onToggleSound = { casinoViewModel.toggleSound() },
            )
        }

        // Daily Bonus Flickable Prize Wheel Overlay
        if (lobbyState.showDailyWheel) {
            InteractiveWheelOverlay(
                title = "DAILY PRIZE WHEEL",
                subtitle = "${lobbyState.vipTier.displayName} (${lobbyState.vipTier.dailyBonusMultiplier}× Boost) • Flick or tap to spin!",
                slices = lobbyState.dailyWheelSlices,
                targetSliceIndex = lobbyState.dailyWheelTargetIndex,
                centerIconResId = R.drawable.app_icon_slot_1796504473782,
                themeStyle = com.example.domain.WheelThemeStyle.BOUTIQUE_DAILY,
                onPegCrossed = { speed -> audioEngine.playWheelPegClick(speed) },
                onSpinCompleted = { slice -> casinoViewModel.completeDailyWheelAward(slice) },
                onDismiss = { casinoViewModel.dismissDailyWheel() },
            )
        }

        // Cashier & VIP Stats Vault Modal
        if (lobbyState.showCashierVault) {
            CashierVaultSheet(
                state = lobbyState,
                onClaimRefill = { casinoViewModel.claimCourtesyRefill() },
                onDismiss = { casinoViewModel.dismissCashierVault() },
            )
        }
    }
}
