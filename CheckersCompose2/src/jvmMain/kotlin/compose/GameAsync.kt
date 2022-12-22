package compose

import Async.StorageAsync
import checkergame.*
import isel.leic.tds.checkers.model.*

data class GameAsync(
    val name: String,
    val board: Board,
    val player: Player = Player.W
)

suspend fun startGame(name: String, storageAsync: StorageAsync<String, Board>): GameAsync {
    val board = storageAsync.load(name) ?: return GameAsync(name, storageAsync.new(name))
    if (board.mvs <= 2) return GameAsync(name, board, Player.B)
    storageAsync.delete(name)
    return GameAsync(name, storageAsync.new(name))
}

suspend fun GameAsync.play(storageAsync: StorageAsync<String, Board>, from: Position, to: Position): GameAsync {
    val board = this.board.play(from.square, to.square, this.player)
    storageAsync.save(this.name, board)
    return this.copy(board = board)

}