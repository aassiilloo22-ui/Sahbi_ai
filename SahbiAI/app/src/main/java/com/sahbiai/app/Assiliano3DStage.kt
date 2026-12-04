package com.sahbiai.app

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import io.github.sceneview.SceneView
import io.github.sceneview.node.ModelNode
import io.github.sceneview.rememberEngine
import io.github.sceneview.rememberModelInstance
import io.github.sceneview.rememberModelLoader

private const val ASSILIANO_MODEL_PATH = "models/assiliano.glb"

/** Full-screen Filament renderer for the bundled Assiliano GLB character. */
@Composable
fun Assiliano3DStage(onBack: () -> Unit) {
    BackHandler(onBack = onBack)
    val context = LocalContext.current
    val modelAssetPresent = remember {
        context.assets.list("models")?.contains("assiliano.glb") == true
    }

    Box(Modifier.fillMaxSize().background(Color(0xFF100A1B))) {
        if (!modelAssetPresent) {
            Column(
                modifier = Modifier.align(Alignment.Center).padding(28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    "ملف الشخصية ثلاثية الأبعاد موش موجود",
                    color = Color.White,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
                Text(
                    "عاود بناء التطبيق مع خطوة توليد assiliano.glb الموجودة في المشروع.",
                    color = Color(0xFFE0D4EF),
                    fontSize = 14.sp,
                    textAlign = TextAlign.Center
                )
            }
        } else {
            val engine = rememberEngine()
            val modelLoader = rememberModelLoader(engine)
            val modelInstance = rememberModelInstance(modelLoader, ASSILIANO_MODEL_PATH)

            SceneView(
                modifier = Modifier.fillMaxSize(),
                engine = engine,
                modelLoader = modelLoader
            ) {
                modelInstance?.let { instance ->
                    ModelNode(
                        modelInstance = instance,
                        scaleToUnits = 1.7f,
                        autoAnimate = true
                    )
                }
            }

            if (modelInstance == null) {
                Row(
                    modifier = Modifier.align(Alignment.BottomCenter).padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    CircularProgressIndicator(
                        color = Color(0xFFD5B8FF),
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        "جاري تحميل Assiliano ثلاثية الأبعاد…",
                        color = Color.White,
                        fontSize = 13.sp
                    )
                }
            }
        }
    }
}
