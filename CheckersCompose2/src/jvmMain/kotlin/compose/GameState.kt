package compose

import Async.StorageAsync
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import checkergame.*

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import ui.Game

class GameState (val scope: CoroutineScope, val Storage:StorageAsync<String,Board>){
    private var jobRefresh: Job? = null
    val gameState : MutableState<GameAsync?> = mutableStateOf(null)
    private val messageState : MutableState<String?> = mutableStateOf(null)
    private val stopWatch = StopWatch()

    val board = gameState.value?.board
    val message = messageState.value
    val formattedTime get() = stopWatch.formattedTime

    fun startGame(name:String){
        scope.launch {
            gameState.value = compose.startGame(name,Storage)
            stopWatch.reset()
            stopWatch.start()
            jobRefresh = scope.launch {
                val (game,setGame) = gameState
                if(game != null){
                    while (true){
                        delay(500)
                        val newBoard = Storage.load(game.name)
                        if(newBoard != null && newBoard.mvs != game.board.mvs)
                            setGame(game.copy(board = newBoard))
                    }
                }
            }
        }
    }

    fun dismissMessage(){
        messageState.value = null
    }

    fun play(from:Position, to:Position){
        val (game, setGame) = gameState
        if(game == null){
            messageState.value = "You should start a new Game before playing!"
            return
        }
        val moves = game.board.mvs
        val lastPlayer = if (moves==0) Player.W else game.board.turn.turn()
        scope.launch {
            try {
                val newGame = game.play(Storage,from, to)
                setGame(newGame)
                messageState.value = boardMessage(newGame.board)
                if(message!=null) stopWatch.pause()
            }catch (ex:Exception){
                messageState.value = ex.message
                val newBoard = Storage.load(game.name)
                if(newBoard != null && newBoard.mvs != game.board.mvs)
                    setGame(game.copy(board=newBoard))
            }
        }
    }

    fun boardMessage(board: Board): String? {
        return when (board) {
            is BoardWin -> "Game finished with winner ${board.winner}"
            is BoardDraw -> "Game finished with DRAW!"
            is BoardRun -> null
        }
    }
}


