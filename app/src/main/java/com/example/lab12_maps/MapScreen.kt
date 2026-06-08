package com.example.lab12_maps

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.model.BitmapDescriptorFactory
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.MapProperties
import com.google.maps.android.compose.MapType // <- COMPRESIÓN EXACTA PARA COMPOSE
import com.google.maps.android.compose.Marker
import com.google.maps.android.compose.Polygon
import com.google.maps.android.compose.Polyline
import com.google.maps.android.compose.rememberCameraPositionState
import com.google.maps.android.compose.rememberMarkerState

@Composable
fun MapScreen() {
    val miContexto = LocalContext.current

    // Tus 5 puntos del laboratorio
    val plazaDeArmasBlue = LatLng(-16.4040102, -71.559611)
    val marcadorMontana = LatLng(-16.3988, -71.5369)
    val jlbYr = LatLng(-16.433415, -71.5442652)
    val paucarpata = LatLng(-16.4205151, -71.4945209)
    val zamacola = LatLng(-16.3524187, -71.5675994)

    // Estado reactivo inicializado con el MapType correcto de Compose
    var tipoMapaActual by remember { mutableStateOf(MapType.NORMAL) }

    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(plazaDeArmasBlue, 12f)
    }

    LaunchedEffect(Unit) {
        cameraPositionState.animate(
            update = CameraUpdateFactory.newLatLngZoom(plazaDeArmasBlue, 12f),
            durationMs = 2000
        )
    }

    Box(modifier = Modifier.fillMaxSize()) {
        GoogleMap(
            modifier = Modifier.fillMaxSize(),
            cameraPositionState = cameraPositionState,
            properties = MapProperties(mapType = tipoMapaActual)
        ) {
            val customIcon = remember {
                val originalBitmap = BitmapFactory.decodeResource(miContexto.resources, R.drawable.img)
                val scaledBitmap = Bitmap.createScaledBitmap(originalBitmap, 120, 120, false)
                BitmapDescriptorFactory.fromBitmap(scaledBitmap)
            }

            // Tus Marcadores
            Marker(
                state = rememberMarkerState(position = plazaDeArmasBlue),
                icon = BitmapDescriptorFactory.defaultMarker(BitmapDescriptorFactory.HUE_BLUE),
                title = "Arequipa, Perú"
            )
            Marker(
                state = rememberMarkerState(position = marcadorMontana),
                icon = customIcon,
                title = "Marcador de Montaña"
            )

            val locations = listOf(jlbYr, paucarpata, zamacola)
            locations.forEach { location ->
                Marker(
                    state = rememberMarkerState(position = location),
                    title = "Ubicación",
                    snippet = "Punto de interés"
                )
            }

            // Tus Polígonos
            val mallAventuraPolygon = listOf(LatLng(-16.432292, -71.509145), LatLng(-16.432757, -71.509626), LatLng(-16.433013, -71.509310), LatLng(-16.432566, -71.508853))
            val parqueLambramaniPolygon = listOf(LatLng(-16.422704, -71.530830), LatLng(-16.422920, -71.531340), LatLng(-16.423264, -71.531110), LatLng(-16.423050, -71.530600))
            val plazaDeArmasPolygon = listOf(LatLng(-16.398866, -71.536961), LatLng(-16.398744, -71.536529), LatLng(-16.399178, -71.536289), LatLng(-16.399299, -71.536721))

            Polygon(points = plazaDeArmasPolygon, strokeColor = Color.Red, fillColor = Color.Blue.copy(alpha = 0.4f), strokeWidth = 5f)
            Polygon(points = parqueLambramaniPolygon, strokeColor = Color.Red, fillColor = Color.Blue.copy(alpha = 0.4f), strokeWidth = 5f)
            Polygon(points = mallAventuraPolygon, strokeColor = Color.Red, fillColor = Color.Blue.copy(alpha = 0.4f), strokeWidth = 5f)

            // Tu figura de Polilínea cerrada
            val rutaCompleta = listOf(plazaDeArmasBlue, marcadorMontana, jlbYr, paucarpata, zamacola, plazaDeArmasBlue)
            Polyline(points = rutaCompleta, color = Color.Green, width = 8f)
        }

        // Botón flotante para alternar capas de mapas
        FloatingActionButton(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp),
            onClick = {
                tipoMapaActual = when (tipoMapaActual) {
                    MapType.NORMAL -> MapType.SATELLITE
                    MapType.SATELLITE -> MapType.TERRAIN
                    MapType.TERRAIN -> MapType.HYBRID
                    MapType.HYBRID -> MapType.NORMAL
                    else -> MapType.NORMAL
                }
            }
        ) {
            Text(
                text = when(tipoMapaActual) {
                    MapType.NORMAL -> "Ver: Satélite"
                    MapType.SATELLITE -> "Ver: Terreno"
                    MapType.TERRAIN -> "Ver: Híbrido"
                    MapType.HYBRID -> "Ver: Normal"
                    else -> "Cambiar Mapa"
                },
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }
    }
}