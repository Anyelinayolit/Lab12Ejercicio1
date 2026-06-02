package com.example.lab12_maps

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.Polygon
import com.google.maps.android.compose.Polyline
import com.google.maps.android.compose.rememberCameraPositionState
import com.google.maps.android.compose.rememberMarkerState

@Composable
fun MapScreen() {
    val miContexto = LocalContext.current

    // TUS PUNTOS REALES
    val plazaDeArmasBlue = LatLng(-16.4040102, -71.559611)
    val marcadorMontana = LatLng(-16.3988, -71.5369)
    val jlbYr = LatLng(-16.433415, -71.5442652)
    val paucarpata = LatLng(-16.4205151, -71.4945209)
    val zamacola = LatLng(-16.3524187, -71.5675994)

    // Ajustamos la cámara para que enfoque de manera perfecta el centro de tus marcadores
    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(plazaDeArmasBlue, 12f)
    }

    // 4.1. Manipulación de la cámara programáticamente (Enfocar tus puntos al iniciar)
    LaunchedEffect(Unit) {
        cameraPositionState.animate(
            update = CameraUpdateFactory.newLatLngZoom(plazaDeArmasBlue, 12f),
            durationMs = 2000
        )
    }

    Box(modifier = Modifier.fillMaxSize()) {
        GoogleMap(
            modifier = Modifier.fillMaxSize(),
            cameraPositionState = cameraPositionState
        ) {
            // Tu lógica exacta de escala adaptada
            val customIcon = remember {
                val originalBitmap = BitmapFactory.decodeResource(miContexto.resources, R.drawable.img)
                val scaledBitmap = Bitmap.createScaledBitmap(originalBitmap, 120, 120, false)
                BitmapDescriptorFactory.fromBitmap(scaledBitmap)
            }

            // 1. MARCADOR AZUL (En el centro de Arequipa)
            Marker(
                state = rememberMarkerState(position = plazaDeArmasBlue),
                icon = BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_BLUE),
                title = "Arequipa, Perú"
            )

            // 2. MARCADOR DE MONTAÑA
            Marker(
                state = rememberMarkerState(position = marcadorMontana),
                icon = customIcon,
                title = "Marcador de Montaña"
            )

            // 3.2. Añadir varios marcadores desde tu lista
            val locations = listOf(jlbYr, paucarpata, zamacola)

            locations.forEach { location ->
                Marker(
                    state = rememberMarkerState(position = location),
                    title = "Ubicación",
                    snippet = "Punto de interés"
                )
            }

            // 5.1. Dibujar polígonos (Código exacto de la guía)
            val mallAventuraPolygon = listOf(
                LatLng(-16.432292, -71.509145),
                LatLng(-16.432757, -71.509626),
                LatLng(-16.433013, -71.509310),
                LatLng(-16.432566, -71.508853)
            )

            val parqueLambramaniPolygon = listOf(
                LatLng(-16.422704, -71.530830),
                LatLng(-16.422920, -71.531340),
                LatLng(-16.423264, -71.531110),
                LatLng(-16.423050, -71.530600)
            )

            val plazaDeArmasPolygon = listOf(
                LatLng(-16.398866, -71.536961),
                LatLng(-16.398744, -71.536529),
                LatLng(-16.399178, -71.536289),
                LatLng(-16.399299, -71.536721)
            )

            Polygon(
                points = plazaDeArmasPolygon,
                strokeColor = Color.Red,
                fillColor = Color.Blue.copy(alpha = 0.4f),
                strokeWidth = 5f
            )
            Polygon(
                points = parqueLambramaniPolygon,
                strokeColor = Color.Red,
                fillColor = Color.Blue.copy(alpha = 0.4f),
                strokeWidth = 5f
            )
            Polygon(
                points = mallAventuraPolygon,
                strokeColor = Color.Red,
                fillColor = Color.Blue.copy(alpha = 0.4f),
                strokeWidth = 5f
            )

            // SOLUCIÓN: La línea conecta SECUENCIALMENTE tus 5 puntos y se cierra volviendo al primero
            val rutaCompleta = listOf(
                plazaDeArmasBlue,  // 1. Inicio
                marcadorMontana,   // 2. Montaña
                jlbYr,             // 3. JLByR
                paucarpata,        // 4. Paucarpata
                zamacola,          // 5. Zamacola
                plazaDeArmasBlue   // 6. Cierre de la figura directo al inicio
            )

            Polyline(
                points = rutaCompleta,
                color = Color.Green,
                width = 8f
            )
        }
    }
}