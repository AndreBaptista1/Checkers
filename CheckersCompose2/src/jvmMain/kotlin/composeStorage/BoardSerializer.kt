package composeStorage

import  Storage.StringSerializer
import checkergame.Board
import Storage.*
import checkergame.deserializeToBoard

typealias BoardStorage = Storage<String, Board>

object BoardSerializer : Async.StringSerializer<Board> {
    override fun write(obj: Board): String = obj.serialize()

    override fun parse(input: String): Board = input.deserializeToBoard()

}