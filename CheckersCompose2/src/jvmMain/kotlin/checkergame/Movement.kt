package checkergame

import isel.leic.tds.checkers.model.*
import kotlin.math.abs

/** Movement */

fun pieceMove(pos: Position, pos2: Position): Position {
    val piece = pos.piece
    val sqr = pos.square
    val sqr2 = pos2.square

    if (piece == Stone(piece.owner)) {
        require(stoneValidMove(piece.owner, sqr.row.index, sqr.column.index, sqr2.row.index, sqr2.column.index))
        { "Can't move there position ${Square(sqr2.row, sqr2.column)} occupied" }
    }
    if (piece.player == Queen(piece.owner).player) {
        require(queenValidMove(sqr, sqr2)) { "Can't move there" }
    }
    return if ((sqr2.row.index == 0 && pos.piece.player == Player.W.symbol)
        || (sqr2.row.index == BOARD_DIM - 1 && pos.piece.player == Player.B.symbol)
    ) {
        Position(sqr2, Queen(piece.owner))
    } else {
        Position(sqr2, piece)
    }
}

fun stoneValidMove(p: Player, row1: Int, col1: Int, row2: Int, col2: Int) = when {
    (p.symbol.lowercaseChar() == Player.W.symbol && row1 == row2 + 1 && abs(col1 - col2) == 1) ||
            (p.symbol.lowercaseChar() == Player.B.symbol && row1 == row2 - 1 && abs(col1 - col2) == 1) ||
            (p.symbol.lowercaseChar() == Player.W.symbol && row1 == row2 + 2 && abs(col1 - col2) == 2) ||
            (p.symbol.lowercaseChar() == Player.B.symbol && row1 == row2 - 2 && abs(col1 - col2) == 2) ||
            (p.symbol.lowercaseChar() == Player.W.symbol && row1 == row2 - 2 && abs(col1 - col2) == 2) ||
            (p.symbol.lowercaseChar() == Player.B.symbol && row1 == row2 + 2 && abs(col1 - col2) == 2) -> true

    else -> false
}

fun queenValidMove(sqr1: Square, sqr2: Square): Boolean {
    val row = sqr2.row.number - sqr1.row.number
    val col = sqr2.column.symbol - sqr1.column.symbol
    if (abs(row) != abs(col)) return false
    return true
}

/** Validations */

fun mandatoryMoves(positions: List<Position>, sqr1: Square, sqr2: Square, p: Player) {
    val list = positions.filter {
        it.piece != Stone(Player.NULL) &&
                it.piece.player.lowercaseChar() == p.symbol
    }
    val possibleDiagonals = listOf<Pair<Square, Square>>().toMutableList()
    mandatoryMovesStone(p, list, positions, possibleDiagonals)
    mandatoryMovesQueen(p, list, positions, possibleDiagonals)
    if (possibleDiagonals.isNotEmpty()) {
        val i = possibleDiagonals.firstOrNull { it == Pair(sqr1, sqr2) }
        require(i != null) {
            "There's a mandatory move at: ${
                possibleDiagonals.joinToString(",")
                { it.first.toString() }
            }"
        }
    }
}

fun mandatoryMovesStone(
    p: Player, list: List<Position>, positions: List<Position>,
    diagonals: MutableList<Pair<Square, Square>>
) =
    list.filter { it.piece.player != Queen(p).player }.forEach { pos ->
        diagonal(positions, pos, 1, -1, p, diagonals)
        diagonal(positions, pos, 1, 1, p, diagonals)
        diagonal(positions, pos, -1, 1, p, diagonals)
        diagonal(positions, pos, -1, -1, p, diagonals)
    }

fun diagonal(
    positions: List<Position>, pos: Position, rowDif: Int, colDif: Int,
    p: Player, diagonals: MutableList<Pair<Square, Square>>
) {
    val sqr2 = "${pos.square.row.number + rowDif}${pos.square.column.symbol + colDif}".toSquareOrNull() ?: return
    val pos2 = positions.first { it.square == sqr2 }
    if (pos2.piece.player != Stone(Player.NULL).player && pos2.piece.player.lowercaseChar() != p.symbol) {
        val sqr3 = "${sqr2.row.number + rowDif}${sqr2.column.symbol + colDif}".toSquareOrNull() ?: return
        val pos3 = positions.first { it.square == sqr3 }
        if (pos3.piece.player == Stone(Player.NULL).player) {
            diagonals.add(Pair(pos.square, sqr3))
        }
    }
}

fun mandatoryMovesQueen(
    p: Player, list: List<Position>, positions: List<Position>,
    possibleDiagonals: MutableList<Pair<Square, Square>>
) =
    list.filter { it.piece.player == Queen(p).player }.forEach { pos ->
        diagonalQueen(positions, pos, 1, -1, p, possibleDiagonals)
        diagonalQueen(positions, pos, 1, 1, p, possibleDiagonals)
        diagonalQueen(positions, pos, -1, 1, p, possibleDiagonals)
        diagonalQueen(positions, pos, -1, -1, p, possibleDiagonals)
    }

fun diagonalQueen(
    positions: List<Position>, pos: Position, rowDif: Int, colDif: Int,
    p: Player, diagonals: MutableList<Pair<Square, Square>>
) {
    var aux: Position? = pos
    val size = diagonals.size
    while (aux != null) {
        val temp = aux
        val sqr = "${aux.square.row.number + rowDif}${aux.square.column.symbol + colDif}".toSquareOrNull()
        aux = positions.firstOrNull { it.square == sqr } //&& temp.piece.player!=Player.NULL.symbol  && aux.piece.player==Player.NULL.symbol
        if(aux==null) break
        diagonal(positions, temp, rowDif, colDif, p, diagonals)
        if (diagonals.size != size) break
    }
    if(size!=diagonals.size) {
        val temp = diagonals[diagonals.lastIndex].second
        diagonals.removeLast()
        diagonals.add(Pair(pos.square,temp))
    }
}