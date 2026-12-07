package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.walletDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "velvet_gold_wallet_prefs"
)

data class WalletSnapshot(
    val balanceCents: Long = STARTING_BALANCE_CENTS,
    val majorPoolCents: Long = BASE_MAJOR_POOL_CENTS,
    val grandPoolCents: Long = BASE_GRAND_POOL_CENTS,
    val vipCompPoints: Long = 0L,
    val showCreditsMode: Boolean = false,
    val lastDailyBonusEpochMs: Long = 0L,
    val dailyStreak: Int = 0,
    val soundEnabled: Boolean = true,
    val hapticsEnabled: Boolean = true,
) {
    companion object {
        const val STARTING_BALANCE_CENTS = 100_000L // $1,000.00
        const val BASE_MAJOR_POOL_CENTS = 100_000L  // $1,000.00
        const val BASE_GRAND_POOL_CENTS = 1_000_000L // $10,000.00
        const val COURTESY_REFILL_CENTS = 25_000L   // $250.00
        const val DAILY_COOLDOWN_MS = 24L * 60L * 60L * 1000L
    }
}

class WalletPreferences(private val context: Context) {

    private object Keys {
        val BALANCE_CENTS = longPreferencesKey("balance_cents")
        val MAJOR_POOL_CENTS = longPreferencesKey("major_pool_cents")
        val GRAND_POOL_CENTS = longPreferencesKey("grand_pool_cents")
        val VIP_COMP_POINTS = longPreferencesKey("vip_comp_points")
        val SHOW_CREDITS_MODE = booleanPreferencesKey("show_credits_mode")
        val LAST_DAILY_BONUS_MS = longPreferencesKey("last_daily_bonus_ms")
        val DAILY_STREAK = intPreferencesKey("daily_streak")
        val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
        val HAPTICS_ENABLED = booleanPreferencesKey("haptics_enabled")
    }

    val walletFlow: Flow<WalletSnapshot> = context.walletDataStore.data.map { prefs ->
        WalletSnapshot(
            balanceCents = prefs[Keys.BALANCE_CENTS] ?: WalletSnapshot.STARTING_BALANCE_CENTS,
            majorPoolCents = prefs[Keys.MAJOR_POOL_CENTS] ?: WalletSnapshot.BASE_MAJOR_POOL_CENTS,
            grandPoolCents = prefs[Keys.GRAND_POOL_CENTS] ?: WalletSnapshot.BASE_GRAND_POOL_CENTS,
            vipCompPoints = prefs[Keys.VIP_COMP_POINTS] ?: 0L,
            showCreditsMode = prefs[Keys.SHOW_CREDITS_MODE] ?: false,
            lastDailyBonusEpochMs = prefs[Keys.LAST_DAILY_BONUS_MS] ?: 0L,
            dailyStreak = prefs[Keys.DAILY_STREAK] ?: 0,
            soundEnabled = prefs[Keys.SOUND_ENABLED] ?: true,
            hapticsEnabled = prefs[Keys.HAPTICS_ENABLED] ?: true,
        )
    }

    suspend fun deductWagerAndAccruePools(betCents: Long): Boolean {
        var success = false
        context.walletDataStore.edit { prefs ->
            val current = prefs[Keys.BALANCE_CENTS] ?: WalletSnapshot.STARTING_BALANCE_CENTS
            if (current >= betCents) {
                prefs[Keys.BALANCE_CENTS] = current - betCents
                // Real floor progressive meter contributions: 0.6% to Major, 0.9% to Grand (min 1 cent)
                val majorAdd = (betCents * 6L / 1000L).coerceAtLeast(1L)
                val grandAdd = (betCents * 9L / 1000L).coerceAtLeast(1L)
                prefs[Keys.MAJOR_POOL_CENTS] =
                    (prefs[Keys.MAJOR_POOL_CENTS] ?: WalletSnapshot.BASE_MAJOR_POOL_CENTS) + majorAdd
                prefs[Keys.GRAND_POOL_CENTS] =
                    (prefs[Keys.GRAND_POOL_CENTS] ?: WalletSnapshot.BASE_GRAND_POOL_CENTS) + grandAdd
                // 1 Comp Point per $0.50 wagered
                val compGain = (betCents / 50L).coerceAtLeast(1L)
                prefs[Keys.VIP_COMP_POINTS] = (prefs[Keys.VIP_COMP_POINTS] ?: 0L) + compGain
                success = true
            }
        }
        return success
    }

    suspend fun creditWin(
        winCents: Long,
        resetMajorPool: Boolean = false,
        resetGrandPool: Boolean = false,
    ) {
        context.walletDataStore.edit { prefs ->
            val current = prefs[Keys.BALANCE_CENTS] ?: WalletSnapshot.STARTING_BALANCE_CENTS
            prefs[Keys.BALANCE_CENTS] = current + winCents
            if (resetMajorPool) {
                prefs[Keys.MAJOR_POOL_CENTS] = WalletSnapshot.BASE_MAJOR_POOL_CENTS
            }
            if (resetGrandPool) {
                prefs[Keys.GRAND_POOL_CENTS] = WalletSnapshot.BASE_GRAND_POOL_CENTS
            }
        }
    }

    suspend fun claimDailyBonus(prizeCents: Long, nowMs: Long) {
        context.walletDataStore.edit { prefs ->
            val current = prefs[Keys.BALANCE_CENTS] ?: WalletSnapshot.STARTING_BALANCE_CENTS
            val lastClaim = prefs[Keys.LAST_DAILY_BONUS_MS] ?: 0L
            val streak = prefs[Keys.DAILY_STREAK] ?: 0
            val nextStreak = if (lastClaim > 0L && (nowMs - lastClaim) <= WalletSnapshot.DAILY_COOLDOWN_MS * 2L) {
                streak + 1
            } else {
                1
            }
            prefs[Keys.BALANCE_CENTS] = current + prizeCents
            prefs[Keys.LAST_DAILY_BONUS_MS] = nowMs
            prefs[Keys.DAILY_STREAK] = nextStreak
        }
    }

    suspend fun claimCourtesyRefill(): Boolean {
        var granted = false
        context.walletDataStore.edit { prefs ->
            val current = prefs[Keys.BALANCE_CENTS] ?: WalletSnapshot.STARTING_BALANCE_CENTS
            if (current < 50L) { // Below $0.50 minimum wager
                prefs[Keys.BALANCE_CENTS] = current + WalletSnapshot.COURTESY_REFILL_CENTS
                granted = true
            }
        }
        return granted
    }

    suspend fun toggleCreditsMode() {
        context.walletDataStore.edit { prefs ->
            val current = prefs[Keys.SHOW_CREDITS_MODE] ?: false
            prefs[Keys.SHOW_CREDITS_MODE] = !current
        }
    }

    suspend fun setSoundEnabled(enabled: Boolean) {
        context.walletDataStore.edit { prefs ->
            prefs[Keys.SOUND_ENABLED] = enabled
        }
    }

    suspend fun setHapticsEnabled(enabled: Boolean) {
        context.walletDataStore.edit { prefs ->
            prefs[Keys.HAPTICS_ENABLED] = enabled
        }
    }
}
