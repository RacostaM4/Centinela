package com.noctuasilens.centinela.ui.splash

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.noctuasilens.core.design.branding.NoctuaAppBrand
import com.noctuasilens.core.design.branding.NoctuaBrandSplash

@Composable
fun SplashScreen(
    onTimeout: () -> Unit,
    modifier: Modifier = Modifier
) {
    NoctuaBrandSplash(
        brand = NoctuaAppBrand.CENTINELA,
        onFinished = onTimeout,
        modifier = modifier
    )
}
