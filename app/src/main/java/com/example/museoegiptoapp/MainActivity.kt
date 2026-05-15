package com.example.museoegiptoapp

import android.media.MediaPlayer
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.VolumeUp
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import coil.compose.AsyncImage
import com.example.museoegiptoapp.ui.theme.MuseoEgiptoAppTheme


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MuseoEgiptoAppTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    val navController = rememberNavController()

                    NavHost(navController, startDestination = "home") {
                        composable("home") { HomeScreen(navController) }
                        composable("vida") { VidaScreen(navController) }
                        composable("arquitectura") { ArquitecturaScreen(navController) }
                        composable("arte") { ArteScreen(navController) }
                    }
                }
            }
        }
    }
}

var globalTextSize by mutableStateOf(1f)

var highContrastMode by mutableStateOf(false)

@Composable
fun GlassButton(text: String, onClick: () -> Unit) {

    Button(
        onClick = onClick,
        colors = ButtonDefaults.buttonColors(
            containerColor = Color.White.copy(alpha = 0.15f)
        ),
        border = BorderStroke(1.dp, Color.White.copy(alpha = 0.4f)),
        modifier = Modifier
            .fillMaxWidth(0.8f)
    ) {
        Text(
            text = text,
            color = if (highContrastMode)
                Color.Yellow
            else
                Color.White
        )
    }
}
@Composable
fun HomeScreen(navController: NavHostController) {

    val context = LocalContext.current

    Box(
        modifier = Modifier
            .fillMaxSize()
    ) {

        // Fondo
        Image(
            painter = painterResource(id = R.drawable.piramides),
            contentDescription = "Fondo Egipto",
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        // Capa para mejorar legibilidad del texto
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    if (highContrastMode)
                        Color.Black
                    else
                        Color.Black.copy(alpha = 0.4f)
                )
        )

        // 📱 CONTENIDO ENCIMA
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(16.dp)

                // Gestos
                .pointerInput(Unit) {
                    detectDragGestures { _, dragAmount ->

                        // 👈 izquierda = ir a vida
                        if (dragAmount.x < -50) {
                            navController.navigate("vida")
                        }
                    }
                },
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            //Titulo
            Text(
                text = stringResource(R.string.museo),
                fontSize = (24 * globalTextSize).sp,
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center,
                color = if (highContrastMode)
                    Color.Yellow
                else
                    Color.White
            )

            Spacer(modifier = Modifier.height(20.dp))

            // Texto explicativo
            Text(
                text = stringResource(R.string.explicacion_home),
                fontSize = (14 * globalTextSize).sp,
                color = if (highContrastMode)
                    Color.Yellow
                else
                    Color.White,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(30.dp))

            GlassButton(
                text = stringResource(R.string.vida_cotidiana),
                onClick = { navController.navigate("vida") }
            )

            Spacer(modifier = Modifier.height(12.dp))

            GlassButton(
                text = stringResource(R.string.arquitectura),
                onClick = { navController.navigate("arquitectura") }
            )

            Spacer(modifier = Modifier.height(12.dp))

            GlassButton(
                text = stringResource(R.string.arte),
                onClick = { navController.navigate("arte") }
            )

            Spacer(modifier = Modifier.height(20.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {

                Button(onClick = {
                    globalTextSize += 0.1f
                }) {
                    Text("A+")
                }

                Button(onClick = {
                    if (globalTextSize > 0.8f) {
                        globalTextSize -= 0.1f
                    }
                }) {
                    Text("A-")
                }

                Button(onClick = {
                    highContrastMode = !highContrastMode
                }) {
                    Text("🌗 Contraste")
                }
            }
        }
    }
}

@Composable
fun VidaScreen(navController: NavHostController) {

    val context = LocalContext.current

    var isPlaying by remember { mutableStateOf(false) }
    val mediaPlayer = remember {
        MediaPlayer.create(context, R.raw.egipto_musica)
    }

    var isAudioDescPlaying by remember { mutableStateOf(false) }
    val audioDesc = remember {
        MediaPlayer.create(context, R.raw.vida_cotidiana)
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
    ) {

        // Fondo
        Image(
            painter = painterResource(id = R.drawable.figuras),
            contentDescription = stringResource(R.string.figuras_descripcion),
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        // Overlay oscuro
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    if (highContrastMode)
                        Color.Black
                    else
                        Color.Black.copy(alpha = 0.4f)
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(16.dp)

                // Gestos
                .pointerInput(Unit) {
                    detectDragGestures { _, dragAmount ->

                        // 👈 volver home
                        if (dragAmount.x > 50) {
                            navController.navigate("home")
                        }

                        // 👉 siguiente sala
                        if (dragAmount.x < -50) {
                            navController.navigate("arquitectura")
                        }
                    }
                },
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            // Titulo
            Text(
                text = stringResource(R.string.titulo_vida_cotidiana),
                fontSize = (26 * globalTextSize).sp,
                color = if (highContrastMode)
                    Color.Yellow
                else
                    Color.White,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Vida cotidiana ilustrada
            AsyncImage(
                model = R.drawable.vida_cotidiana,
                contentDescription = stringResource(R.string.vida_en_egipto),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))

            AsyncImage(
                model = R.drawable.dibujo_vida,
                contentDescription = stringResource(R.string.descripción_dibujo_vida),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Boton para reproucir audio
            Button(
                onClick = {
                    if (!isPlaying) {
                        mediaPlayer.start()
                        isPlaying = true
                    } else {
                        mediaPlayer.pause()
                        mediaPlayer.seekTo(0)
                        isPlaying = false
                    }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color.White.copy(alpha = 0.15f)
                ),
                border = BorderStroke(1.dp, Color.White.copy(alpha = 0.4f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text = if (isPlaying)
                        "⏹ Detener audio"
                    else
                        "🔊 Reproducir audio",
                    color = if (highContrastMode)
                        Color.Yellow
                    else
                        Color.White
                )
            }

            IconButton(
                onClick = {
                    if (!isAudioDescPlaying) {
                        audioDesc.start()
                        isAudioDescPlaying = true
                    } else {
                        audioDesc.pause()
                        audioDesc.seekTo(0)
                        isAudioDescPlaying = false
                    }
                }
            ) {
                Icon(
                    imageVector = if (isAudioDescPlaying)
                        Icons.Default.Stop
                    else
                        Icons.Default.VolumeUp,
                    contentDescription = if (isAudioDescPlaying)
                        "Detener audio descriptivo"
                    else
                        "Reproducir audio descriptivo",
                    tint = if (highContrastMode)
                        Color.Yellow
                    else
                        Color.White,
                    modifier = Modifier.size(40.dp)
                )
            }
        }
    }
}

@Composable
fun ArquitecturaScreen(navController: NavHostController) {

    val context = LocalContext.current

    val exoPlayer = remember {
        ExoPlayer.Builder(context).build().apply {
            setMediaItem(
                MediaItem.fromUri(
                    "android.resource://${context.packageName}/${R.raw.egipto_video}"
                )
            )
            prepare()
        }
    }

    var isAudioDescPlaying by remember { mutableStateOf(false) }
    val audioDesc = remember {
        MediaPlayer.create(context, R.raw.arquitectura_audio)
    }

    Box(
        modifier = Modifier.fillMaxSize()
    ) {

        // Fondo
        Image(
            painter = painterResource(id = R.drawable.columnas),
            contentDescription = stringResource(R.string.descripcion_columnas),
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        // Overlay
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    if (highContrastMode)
                        Color.Black
                    else
                        Color.Black.copy(alpha = 0.4f)
                )
        )

        // 📱 CONTENIDO
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(16.dp)

                // Gestos
                .pointerInput(Unit) {
                    detectDragGestures { _, dragAmount ->

                        if (dragAmount.x < -50) {
                            navController.navigate("arte")
                        }

                        if (dragAmount.x > 50) {
                            navController.navigate("home")
                        }
                    }
                },
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Text(
                text = stringResource(R.string.titulo_arquitectura_egipcia),
                fontSize = (26 * globalTextSize).sp,
                color = if (highContrastMode)
                    Color.Yellow
                else
                    Color.White,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = stringResource(R.string.texto_arquitectura),
                color = if (highContrastMode)
                    Color.Yellow
                else
                    Color.White,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Video
            AndroidView(
                factory = {
                    PlayerView(it).apply {
                        player = exoPlayer
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp)
            )

            IconButton(
                onClick = {
                    if (!isAudioDescPlaying) {
                        audioDesc.start()
                        isAudioDescPlaying = true
                    } else {
                        audioDesc.pause()
                        audioDesc.seekTo(0)
                        isAudioDescPlaying = false
                    }
                }
            ) {
                Icon(
                    imageVector = if (isAudioDescPlaying)
                        Icons.Default.Stop
                    else
                        Icons.Default.VolumeUp,
                    contentDescription = if (isAudioDescPlaying)
                        "Detener audio descriptivo"
                    else
                        "Reproducir audio descriptivo",
                    tint = if (highContrastMode)
                        Color.Yellow
                    else
                        Color.White,
                    modifier = Modifier.size(40.dp)
                )
            }
        }
    }
}

@Composable
fun ArteScreen(navController: NavHostController) {

    val context = LocalContext.current

    val exoPlayer = remember {
        ExoPlayer.Builder(context).build().apply {
            setMediaItem(
                MediaItem.fromUri(
                    "android.resource://${context.packageName}/${R.raw.jeroglificos}"
                )
            )
            prepare()
        }
    }

    var isAudioDescPlaying by remember { mutableStateOf(false) }
    val audioDesc = remember {
        MediaPlayer.create(context, R.raw.arte_audio)
    }

    Box(
        modifier = Modifier.fillMaxSize()
    ) {

        // Fondo
        Image(
            painter = painterResource(id = R.drawable.arte),
            contentDescription = stringResource(R.string.descripcion_arte),
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )

        // Overlay
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    if (highContrastMode)
                        Color.Black
                    else
                        Color.Black.copy(alpha = 0.4f)
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .padding(16.dp)

                // Gestos
                .pointerInput(Unit) {
                    detectDragGestures { _, dragAmount ->

                        // 👈 volver home
                        if (dragAmount.x > 50) {
                            navController.navigate("home")
                        }
                    }
                },
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Text(
                text = stringResource(R.string.titulo_arte),
                fontSize = (26 * globalTextSize).sp,
                color = if (highContrastMode)
                    Color.Yellow
                else
                    Color.White,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = stringResource(R.string.explicacion_arte),
                color = if (highContrastMode)
                    Color.Yellow
                else
                    Color.White,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Video
            AndroidView(
                factory = {
                    PlayerView(it).apply {
                        player = exoPlayer
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp)
            )

            IconButton(
                onClick = {
                    if (!isAudioDescPlaying) {
                        audioDesc.start()
                        isAudioDescPlaying = true
                    } else {
                        audioDesc.pause()
                        audioDesc.seekTo(0)
                        isAudioDescPlaying = false
                    }
                }
            ) {
                Icon(
                    imageVector = if (isAudioDescPlaying)
                        Icons.Default.Stop
                    else
                        Icons.Default.VolumeUp,
                    contentDescription = if (isAudioDescPlaying)
                        "Detener audio descriptivo"
                    else
                        "Reproducir audio descriptivo",
                    tint = if (highContrastMode)
                        Color.Yellow
                    else
                        Color.White,
                    modifier = Modifier.size(40.dp)
                )
            }
        }
    }
}

