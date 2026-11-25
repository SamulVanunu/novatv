package dev.anon.novatv.core.entitlement

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.tv.material3.ExperimentalTvMaterial3Api
import androidx.tv.material3.Text
import dev.anon.novatv.ui.component.NovaBackground
import dev.anon.novatv.ui.component.NovaLabel
import dev.anon.novatv.ui.component.NovaPill
import dev.anon.novatv.ui.component.NovaRule
import dev.anon.novatv.ui.component.NovaTapSurface
import dev.anon.novatv.ui.theme.NovaColors
import dev.anon.novatv.ui.theme.NovaType

/** Pro'nun satılan şeyleri. Metin tek yerden: kapılar ve ekran aynı sözü verir. */
val ProFeatures = listOf(
    "Sınırsız kaynak",
    "Ek profiller (PIN ve yaş sınırı her profilde)",
    "Çoklu ekran ve kayıtlar",
)

/**
 * Satın alma ekranı.
 *
 * Tek seferlik satış, hesap yok, sunucu yok. Satın almanın kendisi Play'in
 * ekranında yapılır; bu ekran yalnız durumu gösterir ve ödeme akışını çağırır.
 * Ücretsiz katmanın ne olduğu açıkça yazılır — kullanıcı neyi ödemediğini
 * bilmeli (tasarım §7).
 */
@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
fun ProUpsellScreen(
    state: PurchaseState,
    onBuy: () -> Unit,
    onRestore: () -> Unit,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    NovaBackground(modifier = modifier.testTag("upsell-screen")) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                NovaLabel("Zemberek Pro")
                Text(text = "Tek seferlik, hesap gerekmez", style = NovaType.Title)
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                ProFeatures.forEach { feature ->
                    Text(
                        text = "·  $feature",
                        style = NovaType.Body,
                        modifier = Modifier.testTag("upsell-feature"),
                    )
                }
            }

            NovaRule()

            val (price, buyLabel, buyEnabled) = when (state) {
                is PurchaseState.Offer -> Triple(
                    state.price ?: "Play'de görünecek",
                    "Satın al",
                    true,
                )

                PurchaseState.Loading -> Triple("Satın alma durumu okunuyor…", "Satın al", false)
                PurchaseState.Purchasing -> Triple("", "Satın alınıyor…", false)
                PurchaseState.Free -> Triple("Satın alma şu anda kullanılamıyor", "Satın al", false)
                PurchaseState.Pro -> Triple("Pro açık — teşekkürler", "Satın al", false)
                is PurchaseState.Error -> Triple("", "Satın al", false)
            }

            Text(
                text = price,
                style = NovaType.Title.copy(color = NovaColors.Accent),
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.testTag("upsell-price"),
            )

            if (state is PurchaseState.Error) {
                Text(
                    text = state.message,
                    style = NovaType.Small.copy(color = NovaColors.Danger),
                    modifier = Modifier.testTag("upsell-error"),
                )
            }

            NovaPill(
                label = buyLabel,
                onClick = onBuy,
                accent = true,
                filled = true,
                enabled = buyEnabled,
                testTag = "upsell-buy",
                modifier = Modifier.fillMaxWidth(),
            )
            UpsellRow(
                label = "Satın almaları geri yükle",
                subtitle = "Yeni telefonda Pro bu düğmeyle geri gelir",
                onClick = onRestore,
                testTag = "upsell-restore",
            )

            Text(
                text = "Yedek al / geri yükle ve tek profil her zaman ücretsizdir.",
                style = NovaType.Small,
                modifier = Modifier
                    .padding(horizontal = 4.dp)
                    .testTag("upsell-note"),
            )

            UpsellRow(label = "Kapat", subtitle = "", onClick = onBack, testTag = "upsell-back")
        }
    }
}

/**
 * Ekrandaki ikincil eylem satırı.
 *
 * [NovaPill] tek başına 48 dp'yi geçse de dokunmatikte satır alışkanlığı daha
 * geniş bir hedef ister; bu yüzden 56 dp'lik satır kullanılıyor.
 */
@OptIn(ExperimentalTvMaterial3Api::class)
@Composable
private fun UpsellRow(
    label: String,
    subtitle: String,
    onClick: () -> Unit,
    testTag: String,
) {
    NovaTapSurface(
        onClick = onClick,
        shape = RoundedCornerShape(10.dp),
        containerColor = NovaColors.Surface,
        contentColor = NovaColors.Text,
        focusedContainerColor = NovaColors.SurfaceHigh,
        focusedContentColor = NovaColors.Text,
        pressedContainerColor = NovaColors.SurfacePressed,
        pressedContentColor = NovaColors.Text,
        border = BorderStroke(1.dp, NovaColors.Border.copy(alpha = 0.8f)),
        focusedBorder = BorderStroke(2.dp, NovaColors.Focus),
        focusedScale = 1f,
        pressedScale = 0.99f,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .testTag(testTag),
    ) { surfaceState ->
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = label,
                    style = NovaType.Body.copy(color = surfaceState.contentColor),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                if (subtitle.isNotEmpty()) {
                    Text(
                        text = subtitle,
                        style = NovaType.Small.copy(fontSize = 13.sp, color = NovaColors.TextMuted),
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
        }
    }
}
