package compose

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.Button
import androidx.compose.material.Switch
import androidx.compose.material.Text
import androidx.compose.material.ripple.rememberRipple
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
import checkergame.Board
import checkergame.Player
import checkergame.Position
import isel.leic.tds.checkers.model.*
import kotlin.system.exitProcess


val BEIGE = Color(240,235,210)

val LBROWN = Color(129,97,62)

@Composable
fun initGameView(){
    Box(modifier = Modifier.size((74* (BOARD_DIM+1)).dp,(74* (BOARD_DIM+1)).dp), contentAlignment = Alignment.Center){
        Text("MUST INITIALIZE A GAME FIRST", fontStyle = FontStyle(1))
    }

}

@Composable
fun DialogMessage(msg:String?, onClose: ()-> Unit){
    if(msg != null)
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
fun BoardView(board: Board?, onCellClick: (Position,Position)->Unit){
    Row {
        Text(
            "",
            modifier = Modifier.size(67.dp),
            fontSize = 2.em,
            textAlign = TextAlign.Center,
            lineHeight = 75.sp)
        repeat(BOARD_DIM){ line->
            Text(
                "${Column.values[line].symbol}",
                modifier = Modifier.size(70.dp),
                fontSize = 2.em,
                textAlign = TextAlign.Center,
                lineHeight = 75.sp)}
    }
    var from:  Position? = null
    var to: Position? = null
    Column {
        repeat(BOARD_DIM) { line ->
            Row {
                Text((BOARD_DIM -line).toString(),
                    modifier = Modifier.size(67.dp),
                    fontSize = 2.em,
                    textAlign = TextAlign.Center,
                    lineHeight = 75.sp)
                repeat(BOARD_DIM) { col ->
                    val sqr = Square(line,col)
                    val move = board?.positions?.first { it.square == sqr }
                    val symbol = move?.piece?.owner?.symbol ?: ' '
                    move?.piece?.player?.let {
                        Cell(it, move){ pos->
                            if (from == null) {
                                if(pos.piece.owner != Player.NULL){
                                    from = pos
                                    println("from: ${from?.square}")
                                }
                            }else {
                                to = pos
                                println("to: ${to?.square}")
                                onCellClick(from!!,to!!)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun Cell(player:Char, position: Position, onClick: (Position)->Unit) {
    val pressed: MutableState<Boolean> = remember { mutableStateOf(false) }
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier =
        if (position.square.black)
            Modifier
                .size(70.dp)
                .border(2.dp, Color.Gray)
                .background(LBROWN)
                .clickable(onClick = {
                    println("hello from ${position.square}")
                    pressed.value=!pressed.value
                    onClick(position)
                })
        else
            Modifier
                .size(70.dp)
                .border(2.dp, Color.Gray)
                .background(BEIGE)
    ) {
        val name = if(player=='w') "piece_w.png"
        else if (player=='b') "piece_b.png"
        //else if (player=='B' && player.toString().toPiece()==Queen(player.toString().toPlayer())) "piece_bk.png"
        //else if ((player.toString()=='W') "piece_wk.png"
        else ""
        if(name!="")
            if(pressed.value) Image(
                painter = painterResource(name),
                contentDescription = name,
                modifier = Modifier.fillMaxSize().border(4.dp,Color.Yellow)
            )
            else Image(
                painter = painterResource(name),
                contentDescription = name,
                modifier = Modifier.fillMaxSize()
            )
    }
}