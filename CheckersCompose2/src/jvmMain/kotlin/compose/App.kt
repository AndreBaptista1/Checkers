package compose

import Async.FileStorageAsync
import androidx.compose.desktop.ui.tooling.preview.Preview
import androidx.compose.foundation.layout.Column
import androidx.compose.material.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.window.*
import checkergame.BoardRun
import composeStorage.BoardSerializer

@Composable
@Preview
fun FrameWindowScope.CheckersApp(onExit: () -> Unit) {
    val scope = rememberCoroutineScope()
    val viewModel = remember {
        GameState(
            scope,
            FileStorageAsync("out", { BoardRun() }, BoardSerializer)
        )
    }
    MainMenu(viewModel, onExit)
    Column {
        if (viewModel.gameState.value?.board == null) {
            initGameView()
        } else {
            StatusBar(viewModel.gameState.value?.board, viewModel.gameState.value?.player, viewModel.stopWatch)
            BoardView(viewModel.gameState.value?.board, viewModel.gameState.value?.player, viewModel::play)
        }
        DialogMessage(viewModel.messageState.value, viewModel::dismissMessage)
    }
}

@Composable
fun FrameWindowScope.MainMenu(onNew: GameState, onExit: () -> Unit) {
    val (newGameDialog, setNewGameDialog) = remember { mutableStateOf(false) }
    if (newGameDialog)
        DialogInput({ name ->
            onNew.startGame(name)
            setNewGameDialog(false)
        }) {
            setNewGameDialog(false)
        }
    MenuBar {
        Menu("Checkers", mnemonic = 'C') {
            Item("New", onClick = { setNewGameDialog(true) })
            Item("Exit", onClick = onExit)
        }
    }
}

fun main() = application {//old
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
            //MainMenu(game)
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



