package checkergame

import isel.leic.tds.checkers.model.*

class Position constructor(val square: Square, val piece: Piece) {
    companion object {
        val values = Square.values.map {
            if (it.row.index >= 5 && it.black) Position(it, Stone(Player.W))
            else if (it.row.index <= 2 && it.black) Position(it, Stone(Player.B))
            else Position(it, Stone(Player.NULL))
        }
        val initValues = Square.values.map {
            if (it.row.index >= 5 && it.black) Position(it, Stone(Player.W))
            else if (it.row.index <= 2 && it.black) Position(it, Stone(Player.B))
            else Position(it, Stone(Player.NULL))

        }

        operator fun invoke(sqr: Square) = values.first { it.square == sqr }
    }

    fun serialize() = "${square};${piece.player}"
}