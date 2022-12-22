package ui

import Storage.*
import checkergame.*
import isel.leic.tds.checkers.model.*

data class Game(
    val name: String,
    val board: Board = BoardRun(),
    val player: Player = Player.W
)

/**
 * If given arguments comply to <line> <col> then it will:
 * 1. create a new Board object through play() operation.
 * 2. save the board on storage, and
 * 3. return the new Game object with that board.
 */

fun Game.play(storage: Storage<String, Board>, args: List<String>): Game {
    require(args.size >= 2) { "Missing position" }
    require(args.size <= 2) { "To many positions" }
    val posInit = args[0].toSquareOrNull()
    require(posInit != null && posInit.black) { "Invalid initial position ${args.first()} " }
    val posFinal = args[1].toSquareOrNull()
    require(posFinal != null && posFinal.black) { "Invalid final position ${args[1]} " }
    return board.play(posInit, posFinal, player).also { storage.save(name, it) }.let { copy(board = it) }
}

fun startGame(storage: Storage<String, Board>, args: List<String>): Game { //perceber o erro na criaçao de jogo
    require(args.size == 1) { "You should provide a single argument with a unique name!" }
    val name = args[0]
    val board = storage.load(name) ?: return Game(name, storage.new(name))
    if (board.mvs <= 2) return Game(name, board, Player.B)
    storage.delete(name)
    return Game(name, storage.new(name))
}


