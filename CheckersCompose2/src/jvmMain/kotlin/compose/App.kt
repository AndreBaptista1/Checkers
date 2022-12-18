package compose

import Async.FileStorageAsync
import androidx.compose.foundation.layout.Column
import androidx.compose.material.MaterialTheme
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.window.Window
import androidx.compose.ui.window.WindowPosition
import androidx.compose.ui.window.WindowState
import androidx.compose.ui.window.application
import checkergame.Board
import checkergame.BoardRun
import composeStorage.BoardSerializer


fun main() = application {
    Window(
        onCloseRequest = ::exitApplication,
        title = "Compose for Checkers",
        state = WindowState(
            position = WindowPosition(Alignment.Center),
            size = DpSize.Unspecified
        )
    ){
        MaterialTheme {
            val scope = rememberCoroutineScope()
            val game = remember { GameState(
                scope,
                FileStorageAsync("out",{ BoardRun() }, BoardSerializer)
            ) }

            MainMenu(game)
            Column {
                if(game.gameState.value?.board==null){
                    initGameView()
                }
                else{
                    println("here")
                    //StopWatchView(game.formattedTime)
                BoardView(game.gameState.value!!.board, game::play)

            }
                DialogMessage(game.message, game::dismissMessage)
        }

    }

}
}



