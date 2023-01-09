package compose

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.MaterialTheme
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.*
import checkergame.*
import isel.leic.tds.checkers.model.BOARD_DIM

val cellViewSize = 74.dp
val gridLineSize = 4.dp
val gridViewSize = cellViewSize * (BOARD_DIM + 1) + gridLineSize * (BOARD_DIM - 1)

@Composable
fun StatusBar(g: Board?, p: Player?, sw: StopWatch, name:String?) {
    Row(
        Modifier
            .background(MaterialTheme.colors.primary)
            .width(gridViewSize),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        val console = "Game: $name Player: $p "
        val (txt, player) = when (g) {
            is BoardRun -> "Turn: " to g.turn
            is BoardWin -> "Winner: " to g.winner
            is BoardDraw -> "Game tied" to null
            null -> "Start a new game" to null
        }
        val style: TextStyle = MaterialTheme.typography.h5
        val height = with(LocalDensity.current) { style.fontSize.toDp() }
        Row {
            if (player != null) Text(console + txt + player, color = MaterialTheme.colors.onPrimary, style = style)
            else Text(txt, color = MaterialTheme.colors.onPrimary, style = style)
        }
        StopWatchView(Modifier.height(height), sw)
    }
}

@Composable
fun StopWatchView(modifier: Modifier, sw: StopWatch) {
    Text(
        sw.formattedTime,
        modifier = modifier,
        style = MaterialTheme.typography.h6,
        color = MaterialTheme.colors.onPrimary
    )
}