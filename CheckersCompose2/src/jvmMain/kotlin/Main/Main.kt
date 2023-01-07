package Main

import androidx.compose.material.MaterialTheme
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.window.*
import compose.CheckersApp

fun main() = application {
    Window(
        onCloseRequest = ::exitApplication,
        title = "Compose for Checkers",
        state = WindowState(
            position = WindowPosition(Alignment.Center),
            size = DpSize.Unspecified
        )
    ) {
        MaterialTheme {
            CheckersApp(onExit = ::exitApplication)
        }
    }
}