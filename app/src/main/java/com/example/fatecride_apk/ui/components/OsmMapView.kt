package com.example.fatecride_apk.ui.components

import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import java.io.File

data class MapMarker(
    val lat: Double,
    val lon: Double,
    val title: String,
    val snippet: String = ""
)

@Composable
fun OsmMapView(
    modifier: Modifier = Modifier,
    centerLat: Double,
    centerLon: Double,
    zoom: Double = 14.0,
    markers: List<MapMarker> = emptyList()
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val mapViewRef = remember { mutableStateOf<MapView?>(null) }

    LaunchedEffect(Unit) {
        Configuration.getInstance().apply {
            userAgentValue = context.packageName
            osmdroidBasePath = context.cacheDir
            osmdroidTileCache = File(context.cacheDir, "osmdroid")
        }
    }

    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_RESUME -> mapViewRef.value?.onResume()
                Lifecycle.Event.ON_PAUSE -> mapViewRef.value?.onPause()
                else -> {}
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(observer)
            mapViewRef.value?.onDetach()
        }
    }

    AndroidView(
        modifier = modifier,
        factory = { ctx ->
            MapView(ctx).apply {
                setTileSource(TileSourceFactory.MAPNIK)
                setMultiTouchControls(true)
                controller.setZoom(zoom)
                controller.setCenter(GeoPoint(centerLat, centerLon))
                minZoomLevel = 4.0
                maxZoomLevel = 19.0
            }.also { mapViewRef.value = it }
        },
        update = { mapView ->
            mapView.overlays.clear()
            markers.forEach { data ->
                Marker(mapView).apply {
                    position = GeoPoint(data.lat, data.lon)
                    title = data.title
                    snippet = data.snippet.ifEmpty { null }
                    setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                }.also { mapView.overlays.add(it) }
            }
            mapView.controller.setCenter(GeoPoint(centerLat, centerLon))
            mapView.invalidate()
        }
    )
}
