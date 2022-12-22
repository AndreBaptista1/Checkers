package isel.leic.tds.checkers.model

const val BOARD_DIM = 8

class Row constructor(val number: Int) {
    val index get() = values.indexOf(this)

    companion object {
        val values = (BOARD_DIM downTo 1).map { Row(it) }
    }
}

fun Int.toRowOrNull() = Row.values.firstOrNull { this == it.number }

fun Int.indexToRow() = Row.values.elementAt(this)
