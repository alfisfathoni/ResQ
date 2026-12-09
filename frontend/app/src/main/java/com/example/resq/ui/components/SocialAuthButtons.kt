package com.example.resq.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.resq.ui.theme.PoppinsFamily
import com.example.resq.ui.theme.TextPrimary

/**
 * Shared Google & Apple social auth buttons with crisp vector/canvas logos.
 */
@Composable
fun SocialAuthButtons(
    onGoogleClick: () -> Unit,
    onAppleClick: () -> Unit,
    loadingProvider: String? = null,
) {
    OutlinedButton(
        onClick = onGoogleClick,
        enabled = loadingProvider == null,
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp),
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, Color(0xFFE5E7EB)),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = Color.White,
            contentColor = TextPrimary,
        ),
    ) {
        if (loadingProvider == "google") {
            CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
        } else GoogleLogoIcon(modifier = Modifier.size(22.dp))
        Spacer(modifier = Modifier.width(10.dp))
        Text(
            text = if (loadingProvider == "google") "Signing in..." else "Continue with Google",
            fontFamily = PoppinsFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 13.sp,
            color = TextPrimary,
        )
    }

    Spacer(modifier = Modifier.height(10.dp))

    OutlinedButton(
        onClick = onAppleClick,
        enabled = loadingProvider == null,
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp),
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, Color(0xFFE5E7EB)),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = Color.White,
            contentColor = TextPrimary,
        ),
    ) {
        if (loadingProvider == "apple") {
            CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp)
        } else AppleLogoIcon(modifier = Modifier.size(22.dp))
        Spacer(modifier = Modifier.width(10.dp))
        Text(
            text = if (loadingProvider == "apple") "Signing in..." else "Continue with Apple",
            fontFamily = PoppinsFamily,
            fontWeight = FontWeight.Medium,
            fontSize = 13.sp,
            color = TextPrimary,
        )
    }
}

@Composable
fun GoogleLogoIcon(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val s = size.minDimension / 24f
        val strokeWidth = 4.5f * s
        val inset = 3.5f * s
        val arcSize = Size(size.width - inset * 2, size.height - inset * 2)
        val topLeft = Offset(inset, inset)

        // Red (top)
        drawArc(
            color = Color(0xFFEA4335),
            startAngle = 215f,
            sweepAngle = 105f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = strokeWidth, cap = StrokeCap.Butt),
        )
        // Yellow (left)
        drawArc(
            color = Color(0xFFFBBC05),
            startAngle = 150f,
            sweepAngle = 68f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = strokeWidth, cap = StrokeCap.Butt),
        )
        // Green (bottom)
        drawArc(
            color = Color(0xFF34A853),
            startAngle = 42f,
            sweepAngle = 110f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = strokeWidth, cap = StrokeCap.Butt),
        )
        // Blue (right arc)
        drawArc(
            color = Color(0xFF4285F4),
            startAngle = -5f,
            sweepAngle = 50f,
            useCenter = false,
            topLeft = topLeft,
            size = arcSize,
            style = Stroke(width = strokeWidth, cap = StrokeCap.Butt),
        )
        // Blue (horizontal bar of 'G')
        drawLine(
            color = Color(0xFF4285F4),
            start = Offset(12f * s, 12f * s),
            end = Offset(22.2f * s, 12f * s),
            strokeWidth = 4.2f * s,
            cap = StrokeCap.Butt,
        )
    }
}

@Composable
fun AppleLogoIcon(
    modifier: Modifier = Modifier,
    tint: Color = Color(0xFF1C1C1E),
) {
    val leafPath = remember {
        PathParser().parsePathString(
            "M15.5,2 C14.3,2.1 12.9,2.8 12.1,3.8 C11.4,4.6 10.8,5.9 11.0,7.2 " +
                "C12.3,7.3 13.7,6.5 14.5,5.5 C15.2,4.6 15.7,3.3 15.5,2 Z"
        ).toPath()
    }
    val bodyPath = remember {
        PathParser().parsePathString(
            "M18.7,12.7 C18.7,10.2 20.7,9.0 20.8,8.9 C19.6,7.2 17.8,7.0 17.2,6.9 " +
                "C15.7,6.7 14.2,7.8 13.4,7.8 C12.6,7.8 11.4,6.9 10.1,6.9 " +
                "C8.4,6.9 6.8,7.9 6.0,9.4 C4.2,12.5 5.5,17.1 7.2,19.6 " +
                "C8.1,20.8 9.1,22.2 10.4,22.1 C11.7,22.1 12.2,21.3 13.7,21.3 " +
                "C15.2,21.3 15.6,22.1 17.0,22.1 C18.4,22.1 19.3,20.9 20.1,19.6 " +
                "C21.1,18.2 21.5,16.8 21.5,16.7 C21.5,16.7 18.7,15.6 18.7,12.7 Z"
        ).toPath()
    }

    Canvas(modifier = modifier) {
        val sx = size.width / 24f
        val sy = size.height / 24f
        scale(scaleX = sx, scaleY = sy, pivot = Offset.Zero) {
            drawPath(path = leafPath, color = tint)
            drawPath(path = bodyPath, color = tint)
        }
    }
}
