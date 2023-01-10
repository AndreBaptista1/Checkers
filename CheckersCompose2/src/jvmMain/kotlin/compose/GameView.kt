package compose

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.DpSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.*
import checkergame.*
import isel.leic.tds.checkers.model.*


val BEIGE = Color(240, 235, 210)

val LBROWN = Color(129, 97, 62)

val MOSS = Color(138, 154, 91)

@Composable
fun initGameView() {
    Box(
        modifier = Modifier.size((74 * (BOARD_DIM + 1)).dp, (74 * (BOARD_DIM + 1)).dp),
        contentAlignment = Alignment.Center
    ) {
        Text("MUST INITIALIZE A GAME FIRST", fontStyle = FontStyle(1))
    }
}

@Composable
fun DialogMessage(msg: String?, onClose: () -> Unit) {
    if (msg != null)
        Dialog(
            onCloseRequest = onClose,
            state = rememberDialogState(
                position = WindowPosition(Alignment.Center),
                size = DpSize.Unspecified
            )
        ) {
            Text(msg)
        }
}


@Composable
fun BoardView(board: Board?, owner: Player?, gameState: Boolean, onCellClick: (Position, Position) -> Unit) {
    Box(
        modifier = Modifier.size((74 * (BOARD_DIM + 1)).dp, (74 * (BOARD_DIM + 1)).dp).background(MOSS)
    ) {
        RowView()
        ColumnView(board, owner, gameState, onCellClick)
    }
}

@Composable
fun RowView() {
    Row {
        Text(
            "",
            modifier = Modifier.size(67.dp),
            fontSize = 2.em,
            textAlign = TextAlign.Center,
            lineHeight = 75.sp
        )
        repeat(BOARD_DIM) { line ->
            val i = line
            Text(
                "${Column.values[i].symbol}",
                modifier = Modifier.size(70.dp),
                fontSize = 2.em,
                textAlign = TextAlign.Center,
                lineHeight = 75.sp
            )
        }
    }
}

@Composable
fun ColumnView(board: Board?, owner: Player?, gameState: Boolean, onCellClick: (Position, Position) -> Unit) {
    val from: MutableState<Position?> = remember { mutableStateOf(null) }
    val to: MutableState<Position?> = remember { mutableStateOf(null) }
    Column {
        Text(
            "",
            modifier = Modifier.size(67.dp),
            fontSize = 2.em,
            textAlign = TextAlign.Center,
            lineHeight = 75.sp
        )
        repeat(BOARD_DIM) { line ->
            Row {
                val i = if (owner == Player.W) BOARD_DIM - line else line + 1
                Text(
                    i.toString(),
                    modifier = Modifier.size(67.dp),
                    fontSize = 2.em,
                    textAlign = TextAlign.Center,
                    lineHeight = 75.sp
                )
                repeat(BOARD_DIM) { col ->
                    val j = if (owner == Player.W) line else BOARD_DIM - line - 1
                    val sqr = Square(j, col)
                    val move = board?.positions?.first { it.square == sqr }
                    DrawBoard(move, from, to, onCellClick, board, owner, gameState)
                }
            }
        }
    }
}

@Composable
fun DrawBoard(
    move: Position?,
    from: MutableState<Position?>,
    to: MutableState<Position?>,
    onCellClick: (Position, Position) -> Unit,
    board: Board?,
    owner: Player?,
    gameState: Boolean
) {
    val h = if (from.value != null && gameState) HighlightMoves(from.value, board) else null
    move?.piece?.player?.let {
        Cell(it, move, h, from.value) { pos ->
            if (from.value == null || pos.piece.owner == from.value?.piece?.owner) {
                if (pos.piece.player != Player.NULL.symbol && pos.piece.player.lowercaseChar() == owner?.symbol) {
                    from.value = pos
                }
            } else if (to.value == null) {
                to.value = pos
            }
            if (from.value != null && to.value != null) {
                val fromPos = from.value ?: throw IllegalArgumentException("Something went wrong")
                val toPos = to.value ?: throw IllegalArgumentException("Something went wrong")
                onCellClick(fromPos, toPos)
                from.value = null
                to.value = null
            }
        }
    }
}

@Composable
fun Cell(player: Char, position: Position, h: List<Square>?, from: Position?, onClick: (Position) -> Unit) {
    val aux = h?.firstOrNull { it == position.square }
    val pressed = position == from
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = when {
            position.square.black && aux != null -> Modifier.size(70.dp).border(5.dp, Color.Yellow, shape = CircleShape)
                .background(LBROWN).clickable(onClick = {
                onClick(position)
            })

            position.square.black && pressed -> Modifier.size(70.dp).border(2.dp, Color.Red).background(LBROWN)
                .clickable(onClick = {
                    onClick(position)
                })

            position.square.black && !pressed -> Modifier.size(70.dp).border(2.dp, Color.Gray).background(LBROWN)
                .clickable(onClick = {
                    onClick(position)
                })

            else -> Modifier.size(70.dp).background(BEIGE)
        }
    ) {
        val name = decidePiece(player)
        if (name != "") Image(
            painter = painterResource(name),
            contentDescription = name,
            modifier = Modifier.fillMaxSize()
        )
    }
}

fun decidePiece(p: Char) = when (p) {
    'w' -> "piece_w.png"
    'b' -> "piece_b.png"
    'B' -> "piece_bk.png"
    'W' -> "piece_wk.png"
    else -> ""
}

@Composable
fun HighlightMoves(pos: Position?, board: Board?): List<Square> {
    val list = pos?.piece?.owner?.let { board?.positions?.let { it1 -> mandatoryMovesCompose(it1, it) } }
    val move = if (pos?.piece?.player == pos?.piece?.owner?.let { Queen(it).player }) pos?.let {
        HighlightQueen(
            it,
            board,
            list
        )
    }
    else pos?.let { HighlightStone(it, board, list) }
    return move as List<Square>
}

fun mandatoryMovesCompose(positions: List<Position>, p: Player): List<Pair<Square, Square>> {
    val list = positions.filter {
        it.piece != Stone(Player.NULL) &&
                it.piece.player.lowercaseChar() == p.symbol
    }
    val possibleDiagonals = listOf<Pair<Square, Square>>().toMutableList()
    mandatoryMovesStone(p, list, positions, possibleDiagonals)
    mandatoryMovesQueen(p, list, positions, possibleDiagonals)
    return possibleDiagonals
}

fun HighlightStone(pos: Position, board: Board?, list: List<Pair<Square, Square>>?): List<Square> {
    val moves = listOf<Square>().toMutableList()
    if (list?.size != 0) {
        val aux = list?.filter { pos.square == it.first }
        aux?.forEach { moves.add(it.second) }
    } else {
        val sqr1 = if (pos.piece.owner == Player.W)
            "${pos.square.row.number + 1}${pos.square.column.symbol + 1}".toSquareOrNull()
        else "${pos.square.row.number.minus(1)}${pos.square.column.symbol.plus(1)}".toSquareOrNull()
        val sqr2 = if (pos.piece.owner == Player.W)
            "${pos.square.row.number + 1}${pos.square.column.symbol - 1}".toSquareOrNull()
        else "${pos.square.row.number.minus(1)}${pos.square.column.symbol.minus(1)}".toSquareOrNull()
        val aux = board?.positions?.filter { sqr1 == it.square || sqr2 == it.square }
        aux?.forEach { if (it.piece.player.lowercaseChar() != pos.piece.player.lowercaseChar() &&
                it.piece.player == Player.NULL.symbol) moves.add(it.square) }
    }
    return moves
}

fun HighlightQueen(pos: Position, board: Board?, list: List<Pair<Square, Square>>?): List<Square> {
    val moves = listOf<Square>().toMutableList()
    val temp = listOf<Position>().toMutableList()
    if (list?.size != 0) {
        val aux = list?.filter { pos.square == it.first }
        aux?.forEach { moves.add(it.second) }
    } else {
        board?.positions?.let { HighlightMovesQueen(pos.piece.owner, it, temp) }
        temp.forEach { moves.add(it.square) }
    }
    return moves
}

fun HighlightMovesQueen(
    p: Player, list: List<Position>,
    possibleMoves: MutableList<Position>
) = list.filter { it.piece.player == Queen(p).player }.forEach { pos ->
    HighlightDiagonalQueen(list, pos, 1, -1, possibleMoves)
    HighlightDiagonalQueen(list, pos, 1, 1, possibleMoves)
    HighlightDiagonalQueen(list, pos, -1, 1, possibleMoves)
    HighlightDiagonalQueen(list, pos, -1, -1, possibleMoves)
}

fun HighlightDiagonalQueen(
    positions: List<Position>, pos: Position, rowDif: Int, colDif: Int,
    diagonals: MutableList<Position>
) {
    var aux: Position? = pos
    while (aux != null) {
        val sqr = "${aux.square.row.number + rowDif}${aux.square.column.symbol + colDif}".toSquareOrNull()
        aux = positions.firstOrNull { it.square == sqr }
        if (aux != null) {
            if (aux.piece.player != Player.NULL.symbol) break
            diagonals.add(aux)
        }
    }
}