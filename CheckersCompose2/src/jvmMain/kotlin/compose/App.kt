package compose

import Async.FileStorageAsync
import Async.MongoDB
import Async.MongoStorageAsync
import androidx.compose.desktop.ui.tooling.preview.Preview
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.window.*
import checkergame.Board
import checkergame.BoardRun
import composeStorage.BoardSerializer

@Composable
@Preview
fun FrameWindowScope.CheckersApp(onExit: () -> Unit) {
    //val db = MongoDB()
    val scope = rememberCoroutineScope()
    val viewModel = remember {
        GameState(
            scope,
            //MongoStorageAsync("TDS-GRUPO11", { BoardRun() }, BoardSerializer,db.database)
            FileStorageAsync("out", { BoardRun() }, BoardSerializer)
        )
    }
    MainMenu(viewModel, onExit)
    Column {
        if (viewModel.gameState.value?.board == null) {
            initGameView()
        } else {
            StatusBar(viewModel.gameState.value?.board, viewModel.gameState.value?.player, viewModel.stopWatch, viewModel.gameState.value?.name)
            BoardView(
                viewModel.gameState.value?.board, viewModel.gameState.value?.player,
                viewModel.showTargets.value, viewModel::play
            )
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
        Menu("Game", mnemonic = 'G') {
            Item("Start", onClick = { setNewGameDialog(true) })
            Item("Refresh", enabled = (onNew.gameState.value != null), onClick = { onNew.refresh() })
            Item("Exit", onClick = onExit)
        }
        Menu("Options", mnemonic = 'O') {
            CheckboxItem(
                "Show targets",
                checked = onNew.showTargets.value,
                onCheckedChange = { onNew.showTargets.value = it })
            CheckboxItem(
                "Auto-refresh",
                checked = onNew.autoRefresh.value,
                onCheckedChange = { onNew.autoRefresh.value = it })
        }
    }
}
