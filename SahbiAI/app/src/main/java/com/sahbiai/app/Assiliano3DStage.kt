package com.sahbiai.app

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.sceneview.SceneView
import io.github.sceneview.rememberEngine
import io.github.sceneview.rememberModelLoader

/**
 * Filament-backed 3D viewport for Assiliano.
 * The real character asset is intentionally not substituted with a generic model.
 * Add the approved rigged GLB at app/src/main/assets/models/assiliano.glb
 * when the matching character model is ready.
 */
@Composable
fun Assiliano3DStage(onBack: () -> Unit) {
    BackHandler(onBack = onBack)
    val engine = rememberEngine()
    val modelLoader = rememberModelLoader(engine)

    Box(Modifier.fillMaxSize().background(Color(0xFF160E25))) {
        SceneView(
            modifier = Modifier.fillMaxSize(),
            engine = engine,
            modelLoader = modelLoader
        ) {
            // Scene is ready for the approved Assiliano GLB asset.
        }

        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(Color(0xCC160E25))
                .padding(horizontal = 22.dp, vertical = 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                "محرك Assiliano ثلاثي الأبعاد",
                color = Color.White,
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            Spacer(Modifier.height(6.dp))
            Text(
                "محرك العرض Filament مدمج. نستنى في موديل الشخصية الأصلي بصيغة GLB باش تظهر كاملة وتتحرك، من غير ما نعوّض ملامحها بشخصية أخرى.",
                color = Color(0xFFE0D4EF),
                fontSize = 13.sp,
                textAlign = TextAlign.Center
            )
        }
    }
}
