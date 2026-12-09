package com.example.ucp2.ui.component

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

enum class SnackType { SUCCESS, DELETE, ERROR }

/** State snackbar yang dipakai bersama semua layar (hidup di atas NavHost). */
@Stable
class FunSnackbarState {
    var visible by mutableStateOf(false)
        private set
    var message by mutableStateOf("")
        private set
    var type by mutableStateOf(SnackType.SUCCESS)
        private set
    var trigger by mutableIntStateOf(0)
        private set

    fun show(message: String, type: SnackType = SnackType.SUCCESS) {
        this.message = message
        this.type = type
        this.visible = true
        this.trigger++
    }

    fun dismiss() {
        visible = false
    }
}

val LocalFunSnackbar = staticCompositionLocalOf<FunSnackbarState> {
    error("FunSnackbarState belum disediakan")
}

@Composable
fun FunSnackbarHost(state: FunSnackbarState, modifier: Modifier = Modifier) {
    // Hilang otomatis setelah 2,5 detik (timer diulang kalau muncul pesan baru)
    LaunchedEffect(state.trigger) {
        if (state.visible) {
            delay(2500)
            state.dismiss()
        }
    }

    // Animasi ikon: membesar memantul + goyang
    val scale = remember { Animatable(0f) }
    val rotation = remember { Animatable(0f) }
    LaunchedEffect(state.trigger) {
        if (state.visible) {
            scale.snapTo(0f)
            rotation.snapTo(-45f)
            launch {
                scale.animateTo(
                    1f,
                    spring(dampingRatio = Spring.DampingRatioHighBouncy, stiffness = Spring.StiffnessLow)
                )
            }
            rotation.animateTo(
                0f,
                spring(dampingRatio = Spring.DampingRatioHighBouncy, stiffness = Spring.StiffnessLow)
            )
        }
    }

    val container = when (state.type) {
        SnackType.SUCCESS -> MaterialTheme.colorScheme.primary
        SnackType.DELETE -> Color(0xFFC62828)
        SnackType.ERROR -> MaterialTheme.colorScheme.error
    }
    val icon = when (state.type) {
        SnackType.SUCCESS -> Icons.Default.Check
        SnackType.DELETE -> Icons.Default.Delete
        SnackType.ERROR -> Icons.Default.Warning
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .navigationBarsPadding()
            .padding(start = 24.dp, end = 24.dp, bottom = 88.dp),
        contentAlignment = Alignment.BottomCenter
    ) {
        AnimatedVisibility(
            visible = state.visible,
            enter = slideInVertically(
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessLow
                )
            ) { it * 2 } + fadeIn(),
            exit = slideOutVertically { it * 2 } + fadeOut()
        ) {
            Surface(
                shape = RoundedCornerShape(50),
                color = container,
                shadowElevation = 8.dp
            ) {
                Row(
                    modifier = Modifier.padding(start = 10.dp, end = 20.dp, top = 10.dp, bottom = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .graphicsLayer {
                                scaleX = scale.value
                                scaleY = scale.value
                                rotationZ = rotation.value
                            }
                            .background(Color.White.copy(alpha = 0.25f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Text(
                        text = state.message,
                        color = Color.White,
                        fontWeight = FontWeight.Medium,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }
    }
}