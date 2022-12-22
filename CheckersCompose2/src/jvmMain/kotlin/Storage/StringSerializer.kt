package Storage

/**
 * Given an object obj
 * @param T Type of the entity
 * @param S Type of resulting Stream, e.g ByteArray, String, etc.
 * */

interface StringSerializer<T> {
    fun write(obj: T): String
    fun parse(input: String): T
}