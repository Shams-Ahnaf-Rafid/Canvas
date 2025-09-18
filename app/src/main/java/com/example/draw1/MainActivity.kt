package com.example.draw1

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.tooling.data.position
import androidx.compose.ui.unit.dp

private const val PENCIL_STROKE_WIDTH = 8f

data class PathWrapper(val path: Path)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            DrawingBoard()
        }
    }
}

@Composable
fun DrawingBoard() {
    var paths by remember { mutableStateOf(listOf<PathWrapper>()) }
    var pathVersion by remember { mutableIntStateOf(0) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        Canvas(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .pointerInput(Unit) {
                    var currentPath: Path? = null
                    var lastPosition: Offset? = null

                    detectDragGestures(
                        onDragStart = { offset ->
                            currentPath = Path().apply { moveTo(offset.x, offset.y) }
                            lastPosition = offset

                            paths = paths + PathWrapper(currentPath!!)
                        },
                        onDrag = { change, _ ->
                            val path = currentPath ?: return@detectDragGestures
                            val lastPos = lastPosition ?: return@detectDragGestures

                            val midpoint = Offset(
                                (change.position.x + lastPos.x) / 2,
                                (change.position.y + lastPos.y) / 2
                            )

                            path.quadraticBezierTo(
                                lastPos.x,
                                lastPos.y,
                                midpoint.x,
                                midpoint.y
                            )

                            lastPosition = change.position
                            pathVersion++
                        },
                        onDragEnd = {
                            val path = currentPath ?: return@detectDragGestures
                            val lastPos = lastPosition ?: return@detectDragGestures
                            path.lineTo(lastPos.x, lastPos.y)
                            pathVersion++ // Final redraw trigger

                            // Reset for the next gesture
                            currentPath = null
                            lastPosition = null
                        },
                        onDragCancel = {
                            if (currentPath != null) {
                                paths = paths.dropLast(1)
                            }
                            currentPath = null
                            lastPosition = null
                        }
                    )
                }
        ) {
            val version = pathVersion
            paths.forEach { wrapper ->
                drawPath(
                    path = wrapper.path,
                    color = Color.Black,
                    style = Stroke(width = PENCIL_STROKE_WIDTH)
                )
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            Button(onClick = { paths = emptyList() }) {
                Text("Clear")
            }
        }
    }
}
