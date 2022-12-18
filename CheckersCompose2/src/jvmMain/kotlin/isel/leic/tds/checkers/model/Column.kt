package isel.leic.tds.checkers.model
class Column private constructor(val symbol:Char) {
    val index get() = symbol-'a'
    companion object{
        operator fun invoke(symbol: Char) = symbol.toColumnOrNull()
        val values = (0 until BOARD_DIM).map{ Column('a' + it) }
    }
}

fun Char.toColumnOrNull() = Column.values.firstOrNull{ this == it.symbol }

fun Int.indexToColumn() = Column.values.elementAt(this)