package com.example.ui.screens

import android.content.Context
import android.hardware.GeomagneticField
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.AppSettings
import com.example.ui.theme.CairoFontFamily
import com.example.ui.theme.LocalAthanPalette
import kotlin.math.abs
import kotlin.math.roundToInt

@Composable
fun QiblaScreen(
    settings: AppSettings,
    qiblaBearingDeg: Double,
    distanceKm: Double,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val palette = LocalAthanPalette.current
    val textMeasurer = rememberTextMeasurer()

    var azimuthDeg by remember { mutableFloatStateOf(0f) }
    var sensorAvailable by remember { mutableStateOf(true) }

    DisposableEffect(context, settings.latitude, settings.longitude) {
        val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
        val rotationSensor = sensorManager?.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
        val accelSensor = sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        val magSensor = sensorManager?.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)

        if (sensorManager == null || (rotationSensor == null && (accelSensor == null || magSensor == null))) {
            sensorAvailable = false
            onDispose { }
        } else {
            val geoField = GeomagneticField(
                settings.latitude.toFloat(),
                settings.longitude.toFloat(),
                45f,
                System.currentTimeMillis()
            )
            val declination = geoField.declination
            val gravity = FloatArray(3)
            val geomagnetic = FloatArray(3)
            var hasGravity = false
            var hasMag = false

            val listener = object : SensorEventListener {
                override fun onSensorChanged(event: SensorEvent) {
                    val rotationMatrix = FloatArray(9)
                    val orientation = FloatArray(3)
                    when (event.sensor.type) {
                        Sensor.TYPE_ROTATION_VECTOR -> {
                            SensorManager.getRotationMatrixFromVector(rotationMatrix, event.values)
                            SensorManager.getOrientation(rotationMatrix, orientation)
                            val rawDeg = Math.toDegrees(orientation[0].toDouble()).toFloat()
                            azimuthDeg = ((rawDeg + declination + 360f) % 360f)
                        }
                        Sensor.TYPE_ACCELEROMETER -> {
                            System.arraycopy(event.values, 0, gravity, 0, 3)
                            hasGravity = true
                        }
                        Sensor.TYPE_MAGNETIC_FIELD -> {
                            System.arraycopy(event.values, 0, geomagnetic, 0, 3)
                            hasMag = true
                        }
                    }
                    if (rotationSensor == null && hasGravity && hasMag) {
                        if (SensorManager.getRotationMatrix(rotationMatrix, null, gravity, geomagnetic)) {
                            SensorManager.getOrientation(rotationMatrix, orientation)
                            val rawDeg = Math.toDegrees(orientation[0].toDouble()).toFloat()
                            azimuthDeg = ((rawDeg + declination + 360f) % 360f)
                        }
                    }
                }

                override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
            }

            if (rotationSensor != null) {
                sensorManager.registerListener(listener, rotationSensor, SensorManager.SENSOR_DELAY_UI)
            } else {
                sensorManager.registerListener(listener, accelSensor, SensorManager.SENSOR_DELAY_UI)
                sensorManager.registerListener(listener, magSensor, SensorManager.SENSOR_DELAY_UI)
            }

            onDispose {
                sensorManager.unregisterListener(listener)
            }
        }
    }

    val animatedAzimuth by animateFloatAsState(
        targetValue = azimuthDeg,
        animationSpec = spring(),
        label = "qibla_azimuth"
    )
    val qiblaRelativeDeg = ((qiblaBearingDeg.toFloat() - animatedAzimuth + 540f) % 360f) - 180f
    val isAligned = sensorAvailable && abs(qiblaRelativeDeg) <= 6f

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(
                Brush.verticalGradient(listOf(palette.backgroundTop, palette.backgroundBottom))
            ),
        contentAlignment = Alignment.TopCenter
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 620.dp)
                .fillMaxSize()
                .statusBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.Explore,
                    contentDescription = null,
                    tint = palette.goldAccent,
                    modifier = Modifier.size(28.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "اتجاه القبلة",
                    style = MaterialTheme.typography.headlineMedium,
                    color = palette.primaryText
                )
            }

            Spacer(modifier = Modifier.height(6.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.LocationOn,
                    contentDescription = null,
                    tint = palette.goldAccent,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = settings.displayLocation,
                    style = MaterialTheme.typography.titleMedium,
                    color = palette.secondaryText
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Compass Dial
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(290.dp)
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val center = Offset(size.width / 2f, size.height / 2f)
                    val radius = size.minDimension * 0.44f

                    // Outer golden ring
                    drawCircle(
                        color = if (isAligned) palette.emeraldAccent else palette.goldBorder,
                        radius = radius + 14f,
                        center = center,
                        style = Stroke(width = if (isAligned) 8f else 4f)
                    )
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(palette.cardSurfaceAlt, palette.cardSurface)
                        ),
                        radius = radius,
                        center = center
                    )

                    // Rotate compass rose opposite to phone heading
                    rotate(degrees = -animatedAzimuth, pivot = center) {
                        for (deg in 0 until 360 step 15) {
                            val rad = Math.toRadians(deg.toDouble() - 90.0)
                            val inner = if (deg % 90 == 0) radius * 0.78f else radius * 0.87f
                            val p1 = Offset(
                                center.x + (kotlin.math.cos(rad) * inner).toFloat(),
                                center.y + (kotlin.math.sin(rad) * inner).toFloat()
                            )
                            val p2 = Offset(
                                center.x + (kotlin.math.cos(rad) * (radius - 4f)).toFloat(),
                                center.y + (kotlin.math.sin(rad) * (radius - 4f)).toFloat()
                            )
                            drawLine(
                                color = if (deg == 0) Color(0xFFEF5350) else palette.goldBorder.copy(alpha = 0.7f),
                                start = p1,
                                end = p2,
                                strokeWidth = if (deg % 90 == 0) 4f else 2f
                            )
                        }

                        // Cardinal labels
                        val cardinals = listOf(0f to "ش", 90f to "ق", 180f to "ج", 270f to "غ")
                        cardinals.forEach { (deg, label) ->
                            val rad = Math.toRadians(deg.toDouble() - 90.0)
                            val rText = radius * 0.65f
                            val measured = textMeasurer.measure(
                                text = label,
                                style = TextStyle(
                                    fontFamily = CairoFontFamily,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 15.sp,
                                    color = if (deg == 0f) Color(0xFFEF5350) else palette.primaryText
                                )
                            )
                            drawText(
                                textLayoutResult = measured,
                                topLeft = Offset(
                                    center.x + (kotlin.math.cos(rad) * rText).toFloat() - measured.size.width / 2f,
                                    center.y + (kotlin.math.sin(rad) * rText).toFloat() - measured.size.height / 2f
                                )
                            )
                        }

                        // Golden Qibla Needle pointing toward qiblaBearingDeg
                        rotate(degrees = qiblaBearingDeg.toFloat(), pivot = center) {
                            val arrowPath = Path().apply {
                                moveTo(center.x, center.y - radius * 0.82f)
                                lineTo(center.x - 16f, center.y - radius * 0.42f)
                                lineTo(center.x - 5f, center.y - radius * 0.42f)
                                lineTo(center.x - 5f, center.y + radius * 0.25f)
                                lineTo(center.x + 5f, center.y + radius * 0.25f)
                                lineTo(center.x + 5f, center.y - radius * 0.42f)
                                lineTo(center.x + 16f, center.y - radius * 0.42f)
                                close()
                            }
                            drawPath(
                                path = arrowPath,
                                color = if (isAligned) palette.emeraldAccent else palette.goldAccent
                            )
                            // Small Kaaba square emblem near tip
                            drawRect(
                                color = Color(0xFF111111),
                                topLeft = Offset(center.x - 11f, center.y - radius * 0.96f),
                                size = androidx.compose.ui.geometry.Size(22f, 22f)
                            )
                            drawLine(
                                color = palette.goldAccent,
                                start = Offset(center.x - 11f, center.y - radius * 0.90f),
                                end = Offset(center.x + 11f, center.y - radius * 0.90f),
                                strokeWidth = 3f,
                                cap = StrokeCap.Butt
                            )
                        }
                    }

                    // Center pivot
                    drawCircle(
                        color = palette.goldAccent,
                        radius = 10f,
                        center = center
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (isAligned) {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = palette.emeraldAccent.copy(alpha = 0.22f),
                    border = BorderStroke(1.5.dp, palette.emeraldAccent)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.CheckCircle,
                            contentDescription = null,
                            tint = palette.emeraldAccent
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "أنت متجه الآن نحو القبلة المشرفة",
                            style = MaterialTheme.typography.titleMedium,
                            color = palette.primaryText
                        )
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
            }

            // Bearing & Distance Info Card
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = palette.cardSurface,
                border = BorderStroke(1.dp, palette.goldBorder.copy(alpha = 0.6f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("زاوية القبلة من الشمال:", style = MaterialTheme.typography.bodyLarge, color = palette.secondaryText)
                        Text(
                            text = "${qiblaBearingDeg.roundToInt()}° (جنوب غرب)",
                            style = MaterialTheme.typography.titleMedium,
                            color = palette.goldAccent
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("المسافة إلى مكة المكرمة:", style = MaterialTheme.typography.bodyLarge, color = palette.secondaryText)
                        Text(
                            text = "${distanceKm.roundToInt()} كم",
                            style = MaterialTheme.typography.titleMedium,
                            color = palette.primaryText
                        )
                    }
                    Text(
                        text = if (sensorAvailable)
                            "ضع الهاتف بشكل أفقي بعيداً عن المعادن، ثم أدر الهاتف حتى يتجه السهم الذهبي للأعلى."
                        else
                            "حساس البوصلة غير متوفر على هذا الجهاز، يمكنك الاسترشاد بالزاوية ${qiblaBearingDeg.roundToInt()}° من الشمال الحقيقي.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = palette.secondaryText,
                        textAlign = TextAlign.Start
                    )
                }
            }
        }
    }
}
