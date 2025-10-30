package com.example.disasterreliefmanagementsystem.ui.theme.common

import android.view.animation.OvershootInterpolator
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.disasterreliefmanagementsystem.R
import com.example.disasterreliefmanagementsystem.viewmodel.AuthViewModel
import com.example.disasterreliefmanagementsystem.viewmodel.UserRole
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.filter

@Composable
fun SplashScreen(
    navController: NavController,
    authViewModel: AuthViewModel
) {
    val currentUser by authViewModel.currentUser.collectAsState()
    val rememberMe by authViewModel.rememberMe.collectAsState()
    val userRole by authViewModel.userRole.collectAsState()

    var startAnimation by remember { mutableStateOf(false) }
    var fadeOut by remember { mutableStateOf(false) }

    // 🔹 Animated zoom + fade
    val scale = animateFloatAsState(
        targetValue = if (startAnimation) 1f else 0.8f,
        animationSpec = tween(durationMillis = 1000, easing = { OvershootInterpolator(2f).getInterpolation(it) })
    )
    val alpha = animateFloatAsState(
        targetValue = if (startAnimation) 1f else 0f,
        animationSpec = tween(1000)
    )

    // 🔹 Glow color based on role
    val glowColor = when (userRole) {
        UserRole.ADMIN -> listOf(Color(0xFFFF5722), Color(0xFFFFC107))
        UserRole.USER -> listOf(Color(0xFF00BCD4), Color(0xFF2196F3))
        else -> listOf(Color.Gray.copy(alpha = 0.5f), Color.Transparent)
    }

    // 🔹 Splash Animation + Navigation
    LaunchedEffect(Unit) {
        startAnimation = true
        delay(2200)
        fadeOut = true
        delay(500)

        if (currentUser != null && rememberMe) {
            authViewModel.fetchUserRole(currentUser!!.uid)

            // Wait until userRole updates to ADMIN or USER
            snapshotFlow { authViewModel.userRole.value }
                .filter { it != UserRole.UNKNOWN }
                .collect { role ->
                    when (role) {
                        UserRole.ADMIN -> navController.navigate("admin_dashboard") {
                            popUpTo("splash") { inclusive = true }
                        }
                        UserRole.USER -> navController.navigate("user_dashboard") {
                            popUpTo("splash") { inclusive = true }
                        }
                        else -> navController.navigate("login") {
                            popUpTo("splash") { inclusive = true }
                        }
                    }
                }
        } else {
            navController.navigate("login") {
                popUpTo("splash") { inclusive = true }
            }
        }
    }

    // 🔹 UI
    AnimatedVisibility(
        visible = !fadeOut,
        enter = fadeIn(animationSpec = tween(800)),
        exit = fadeOut(animationSpec = tween(600))
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(Color.Black, Color(0xFF1A1A1A))
                    )
                ),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {

                // ✨ Glowing Logo Card
                Card(
                    shape = RoundedCornerShape(30.dp),
                    colors = CardDefaults.cardColors(containerColor = Color(0xFF121212)),
                    elevation = CardDefaults.cardElevation(defaultElevation = 12.dp),
                    modifier = Modifier
                        .size(190.dp)
                        .scale(scale.value)
                        .alpha(alpha.value)
                        .background(
                            Brush.radialGradient(
                                colors = glowColor,
                                radius = 350f
                            )
                        )
                ) {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.disaster_logo),
                            contentDescription = "App Logo",
                            modifier = Modifier.size(120.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(24.dp))

                Text(
                    text = "🌐 Crowdsourced Disaster Relief Management System",
                    color = Color.White,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.alpha(alpha.value),
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )

                Spacer(modifier = Modifier.height(20.dp))

                CircularProgressIndicator(
                    color = glowColor.first(),
                    modifier = Modifier.alpha(alpha.value)
                )
            }
        }
    }
}
