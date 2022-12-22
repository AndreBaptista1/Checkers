package ui

import Storage.*
import checkergame.*
import isel.leic.tds.checkers.model.*

interface CommandOop<T> {
    fun action(subject: T?, args: List<String>): T?
    fun show(subject: T)
    val syntax: String
}

fun <T> readCommandsOop(cmds: Map<String, CommandOop<T>>) {
    var model: T? = null
    while (true) {
        print("> ")
        val input = readln()
        val words = input.trim().split(' ') // E.g. ["play", "X", "0", "1"]
        val cmd = cmds[words[0].uppercase()]
        if (cmd == null) {
            println("Invalid command")
            continue
        }

        try {
            model = cmd.action(model, words.drop(1))
            if (model == null) break
            cmd.show(model)
        } catch (e: Exception) {
            println(e.message)
            println(cmd.syntax)
        }
    }
}


object CmdExit : CommandOop<Game> {
    override fun action(subject: Game?, args: List<String>) = null
    override fun show(subject: Game) {}
    override val syntax: String get() = "exit"
}

class CmdStart(private val storage: Storage<String, Board>) : CommandOop<Game> {
    override fun show(subject: Game) = printBoard(subject)
    override val syntax: String get() = "start <name>"
    override fun action(subject: Game?, args: List<String>) = startGame(storage, args)
}

class CmdRefresh(private val storage: Storage<String, Board>) : CommandOop<Game> {
    override fun show(subject: Game) = printBoard(subject)
    override val syntax: String get() = "refresh"
    override fun action(subject: Game?, args: List<String>): Game {
        require(subject != null)
        val b = storage.load(subject.name)
        require(b != null)
        return subject.copy(board = b)
    }
}

/**
 * Represents a command with syntax e.g. play 2 1
 */
class CmdPlay(private val storage: Storage<String, Board>) : CommandOop<Game> {
    override fun show(subject: Game) = printBoard(subject)
    override val syntax: String get() = "play <From> <To>"
    override fun action(subject: Game?, args: List<String>): Game {
        require(subject != null) { "You should start a game to initialize a Board before start playing" }
        return subject.play(storage, args)
    }
}

val divLine = "  +" + "--".repeat(BOARD_DIM - 1) + "-+"

/*
  +---------------+ Turn=
8 |  b   b   b   b| Player=     -- 8b -- 8d -- 8f -- 8h
7 |b   b   b   b  |             7a -- 7c -- 7e -- 7g --
6 |  b   b   b   b|             -- 6b -- 6d -- 6f -- 6h
5 |-   -   -   -  |             -- -- -- -- -- -- -- --
4 |  -   -   -   -|             -- -- -- -- -- -- -- --
3 |w   w   w   w  |             3a -- 3c -- 3e -- 3g --
2 |  w   w   w   w|             -- 2b -- 2d -- 2f -- 2h
1 |w   w   w   w  |             1a -- 1c -- 1e -- 1g --
  +---------------+
   a b c d e f g h
*/

fun printBoard(g: Game) {
    println(divLine + "\tTurn=" + g.board.turn)
    Row.values.forEach { r ->
        print("${r.number} |")
        Column.values.forEach {
            when (Square(r, it).black) {
                true -> {
                    val pos = g.board.positions.first { p -> p.square == Square(r, it) }
                    if (it.symbol == 'h') {
                        if (pos.piece != Stone(Player.NULL)) print("${pos.piece.player}")
                        else print("-")
                    } else if (pos.piece != Stone(Player.NULL)) print("${pos.piece.player} ")
                    else print("- ")
                }

                else -> if (it.symbol == 'h') print(" ") else print("  ")
            }
        }
        if (r.number == 8) println("|\tPlayer=${g.player.symbol.uppercaseChar()}") else println("|")
    }
    println(divLine)
    print("   ")
    Column.values.forEach {
        print("${it.symbol} ")
    }
    println()
}
