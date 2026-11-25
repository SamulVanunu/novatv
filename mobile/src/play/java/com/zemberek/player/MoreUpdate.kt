package com.zemberek.player

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/**
 * "Daha" ekranının güncelleme bölümü — Play kanalı: yok.
 *
 * Play'de güncellemeyi Mağaza yapar. Uygulama içinden APK indirmek ve
 * `REQUEST_INSTALL_PACKAGES` ile kurulum ekranına vermek Play politikasıyla
 * çelişir, bu yüzden GitHub'a özgü akış bu çeşnide derlenmez.
 */
@Composable
@Suppress("UNUSED_PARAMETER")
fun MoreUpdate(modifier: Modifier = Modifier) = Unit
