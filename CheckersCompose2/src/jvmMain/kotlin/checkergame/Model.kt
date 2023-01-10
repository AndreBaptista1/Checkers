package checkergame

import isel.leic.tds.checkers.model.*
import kotlin.math.abs

const val MAX_MOVES = BOARD_DIM * BOARD_DIM

enum class Player(val symbol: Char) {
    B('b'), W('w'), NULL('-');

    fun turn() = if (this == W) B else W
}

fun String.toPlayer(): Player {
    require(this.length == 1 || this == "NULL") { "Illegal symbol with more than a single char." }
    return Player.values().find { it.symbol == this[0].lowercaseChar() || "$it" == this }
        ?: throw IllegalArgumentException("There is no player for symbol $this")
}

fun String.deserializeToBoard(): Board {
    val words = this.split("\n")
    val moves = words.dropLast(1).last().toInt()
    val turn = if (moves == 0) Player.W else words.last().toPlayer()
    val list = words.drop(1).dropLast(2).filter { it.isNotEmpty() }.map { it.deserializeToSquare() }
    return when (words[0]) {
        BoardRun::class.simpleName -> BoardRun(list, turn, moves)
        BoardDraw::class.simpleName -> BoardDraw(list, turn, moves)
        BoardWin::class.simpleName -> BoardWin(list, turn, moves)
        else -> throw IllegalStateException("There is no board type for ${words[0]}")
    }
}

fun String.deserializeToSquare(): Position {
    this.split(";").let {
        val sqr = Square.values.firstOrNull() { s -> s == it[0].toSquareOrNull() }
        require(sqr != null) { "Square must exist" }
        return Position(sqr, it[1].toPiece())
    }
}

sealed class Board(val positions: List<Position>, val turn: Player, val mvs: Int) {
    abstract fun play(sqr: Square, sqr2: Square, p: Player): Board
    fun get(sqr: Square): Square? {
        return Square.values.find { it == sqr }
    }

    /** Returns a String representation with one line per Move object. */
    fun serialize(): String {
        val klassName = this::class.simpleName
        //println("pos"+positions.filter{ it.square.black || !it.square.black }.joinToString("\n" ){it.serialize()})
        val piecesStr = positions.filter { it.square.black || !it.square.black }.joinToString("\n") { it.serialize() }
        return "$klassName\n$piecesStr\n$mvs\n$turn"
    }
}

class BoardWin(pos: List<Position>, val winner: Player, moves: Int) : Board(pos, winner, moves) {
    override fun play(sqr: Square, sqr2: Square, p: Player) =
        throw IllegalStateException("Player $winner has won the game!")
}

class BoardDraw(pos: List<Position>, turn: Player, moves: Int) : Board(pos, turn, moves) {
    override fun play(sqr: Square, sqr2: Square, p: Player) = throw IllegalStateException("This game ended in a draw!")
}

class BoardRun(
    pos: List<Position> = Position.initValues,
    turn: Player = Player.W, private val moves: Int = 0
) : Board(pos, turn, moves) {
    /**
     * If it is a valid move then it creates a new
     * Board with all previous moves and the new one.
     */
    override fun play(sqr: Square, sqr2: Square, p: Player): Board {
        require(p == turn) { "Wrong player. Should play the $turn" }
        val aux = positions.first { it.square == sqr }
        require(aux.piece.player != Player.NULL.symbol && aux.piece.player.lowercaseChar() == turn.symbol)
        { "Position $sqr does not have your piece" }
        val aux2 = positions.first { it.square == sqr2 }
        require(aux2.piece.player == Player.NULL.symbol) { "Position $sqr2 is occupied" }
        mandatoryMoves(positions, sqr, sqr2, turn)
        val posf = pieceMove(aux, aux2)
        var eatSecond = false
        val list = when {
            abs(sqr.column.index - sqr2.column.index) == 1 -> positions.filter { it != aux && it != aux2 } +
                    posf + Position(sqr, Stone(Player.NULL))

            aux.piece.player == Stone(aux.piece.owner).player -> {
                val posEat = Stone(aux.piece.owner).eat(
                    positions, sqr.row.index,
                    sqr2.row.index, sqr.column.index, sqr2.column.index
                )
                val temp = positions.firstOrNull{ it.square==posEat.square}
                require(temp!=null && temp.piece.player!=Player.NULL.symbol) { "Can't Move There" }
                val auxList = positions.filter { it != aux && it != aux2 && it.square != posEat.square } + posf +
                        posEat + Position(sqr, Stone(Player.NULL))
                eatSecond = checkSecondEat(sqr2,auxList)
                auxList
            }

            else -> {
                val posEatQueen = Queen(aux.piece.owner).eat(
                    positions, sqr.row.number, sqr2.row.number, sqr.column.index, sqr2.column.index
                )
                if (posEatQueen == null) positions.filter { it != aux && it != aux2 } + posf + Position(
                    sqr, Stone(Player.NULL)
                )
                else {
                    val auxList = positions.filter { it != aux && it != aux2 && it.square != posEatQueen.square } + posf +
                            posEatQueen + Position(sqr, Stone(Player.NULL))
                    eatSecond = checkSecondEat(sqr2,auxList)
                    auxList
                }
            }
        }
        val temp = moves + 1
        return when {
            checkWin(list) -> BoardWin(list, p, temp)
            MAX_MOVES + 1 == moves -> BoardDraw(list, p, temp)
            eatSecond -> BoardRun(list, p, temp)
            else -> BoardRun(list, p.turn(), temp)
        }
    }

    private fun checkWin(list: List<Position>) = list.none { it.piece.player == Player.W.symbol } ||
            list.none { it.piece.player == Player.B.symbol }
}

fun checkSecondEat(sqr: Square,list: List<Position>):Boolean{
    val pos = list.first { sqr == it.square }
    val move = if(pos.piece.player==Queen(pos.piece.owner).player) checkSecondEatQueen(pos,list)
        else checkSecondEatStone(pos,list)
    return move.isNotEmpty()
}

fun checkSecondEatQueen(pos: Position,list: List<Position>):List<Pair<Square,Square>>{
    val possibleDiagonals = listOf<Pair<Square, Square>>().toMutableList()
    diagonalQueen(list, pos, 1, -1, pos.piece.owner, possibleDiagonals)
    diagonalQueen(list, pos, 1, 1, pos.piece.owner, possibleDiagonals)
    diagonalQueen(list, pos, -1, 1, pos.piece.owner, possibleDiagonals)
    diagonalQueen(list, pos, -1, -1, pos.piece.owner, possibleDiagonals)
    return possibleDiagonals
}

fun checkSecondEatStone(pos: Position,list: List<Position>):List<Pair<Square,Square>>{
    val possibleDiagonals = listOf<Pair<Square, Square>>().toMutableList()
    diagonal(list, pos, 1, -1, pos.piece.owner, possibleDiagonals)
    diagonal(list, pos, 1, 1, pos.piece.owner, possibleDiagonals)
    diagonal(list, pos, -1, 1, pos.piece.owner, possibleDiagonals)
    diagonal(list, pos, -1, -1, pos.piece.owner, possibleDiagonals)
    return possibleDiagonals
}