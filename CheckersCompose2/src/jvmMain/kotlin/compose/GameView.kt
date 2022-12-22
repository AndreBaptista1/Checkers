package compose

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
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
import kotlin.system.exitProcess


val BEIGE = Color(240, 235, 210)

val LBROWN = Color(129, 97, 62)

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
fun BoardView(board: Board?, owner: Player?, onCellClick: (Position, Position) -> Unit) {
    RowView(owner)
    ColumnView(board, owner, onCellClick)
}

@Composable
fun RowView(owner: Player?) {
    Row {
        Text(
            "",
            modifier = Modifier.size(67.dp),
            fontSize = 2.em,
            textAlign = TextAlign.Center,
            lineHeight = 75.sp
        )
        repeat(BOARD_DIM) { line ->
            val i = if (owner == Player.W) line else BOARD_DIM - 1 - line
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
fun ColumnView(board: Board?, owner: Player?, onCellClick: (Position, Position) -> Unit) {
    val from: MutableState<Position?> = remember { mutableStateOf(null) }
    val to: MutableState<Position?> = remember { mutableStateOf(null) }
    Column {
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
                    DrawBoard(move, from, to, onCellClick)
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
    onCellClick: (Position, Position) -> Unit
) {
    move?.piece?.player?.let {
        Cell(it, move) { pos ->
            if (from.value == null || pos.piece.owner == from.value?.piece?.owner) {
                if (pos.piece.owner != Player.NULL) {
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
fun Cell(player: Char, position: Position, onClick: (Position) -> Unit) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = if (position.square.black)
            Modifier.size(70.dp).border(2.dp, Color.Gray).background(LBROWN).clickable(onClick = {
                onClick(position)
            })
        else Modifier.size(70.dp).border(2.dp, Color.Gray).background(BEIGE)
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