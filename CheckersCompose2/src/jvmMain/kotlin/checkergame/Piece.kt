package checkergame

import isel.leic.tds.checkers.model.*
import kotlin.math.abs

sealed class Piece(val owner: Player) {
    open val player = owner.symbol
    abstract fun eat(list: List<Position>, r1: Int, r2: Int, c1: Int, c2: Int): Position?

    fun get(sqr: Square): Square? {
        return Square.values.find { it == sqr }
    }
}

class Stone(owner: Player) : Piece(owner) {
    override fun eat(list: List<Position>, r1: Int, r2: Int, c1: Int, c2: Int): Position {
        return Position(Square(if (r1 > r2) r1 - 1 else r1 + 1, if (c1 > c2) c1 - 1 else c1 + 1), Stone(Player.NULL))
    }
}

class Queen(owner: Player) : Piece(owner) {
    override val player = owner.symbol.uppercaseChar()
    override fun eat(list: List<Position>, r1: Int, r2: Int, c1: Int, c2: Int): Position? {
        val rowDif = if (r2 > r1) 1 else -1
        val colDif = if (c2 > c1) 1 else -1
        val final = "$r2${c2.indexToColumn().symbol}".toSquareOrNull()
        var i = rowDif
        var j = colDif
        while (r2 != abs(i) || c2 != abs(j)) {
            val sqr = "${r1 + i}${c1.indexToColumn().symbol + j}".toSquareOrNull()
                ?: throw IllegalArgumentException("Not a Valid Square")
            if(sqr==final) return null
            val aux = list.first { it.square == sqr }
            val next = "${sqr.row.number + rowDif}${sqr.column.symbol + colDif}".toSquareOrNull()
                ?: throw IllegalArgumentException("Not a Valid Square")
            val aux2 = list.first { it.square == next }
            if (aux.piece.player != Stone(Player.NULL).player &&
                aux.piece.player.lowercaseChar() != player.lowercaseChar() &&
                aux2.piece.player == Stone(Player.NULL).player
            ){
                return Position(aux.square, Stone(Player.NULL))
            }
            if (aux.piece.player != Stone(Player.NULL).player && aux2.piece.player != Stone(Player.NULL).player)
                throw IllegalArgumentException("Queen can't jump two pieces")
            i += rowDif
            j += colDif
        }
        return null
    }
}

fun String.toPiece(): Piece {
    return when (this) {
        "w" -> Stone(this.toPlayer())
        "b" -> Stone(this.toPlayer())
        "W" -> Queen(this.toPlayer())
        "B" -> Queen(this.toPlayer())
        else -> Stone(this.toPlayer())
    }
}