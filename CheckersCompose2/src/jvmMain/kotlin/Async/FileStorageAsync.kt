package Async

import java.io.File
import kotlin.io.path.Path
import kotlin.io.path.exists
import kotlin.io.path.readText
import kotlin.io.path.writeText

class FileStorageAsync<K, T>(
    private val folder: String,
    private val factory: (K) -> T,
    override val serializer: StringSerializer<T>,
) : StorageAsync<K, T> {
    private fun path(id: K) = "$folder/$id.txt"

    override suspend fun new(id: K): T {
        val file = Path(path(id))
        require(!file.exists()) { "There is already an entity wiht given id $id" }
        val obj = factory(id)
        val objString = serializer.write(obj)
        file.writeText(objString)
        return obj
    }

    override suspend fun load(id: K): T? {
        val file = Path(path(id))
        if (!file.exists()) return null
        val objString = file.readText();
        return serializer.parse(objString)
    }

    override suspend fun save(id: K, obj: T) {
        val file = Path(path(id))
        require(file.exists()) { "There is no entity with given id $id" }
        val objString = serializer.write(obj)
        file.writeText(objString)
    }

    override suspend fun delete(id: K) {
        val file = File(path(id))
        require(file.exists()) { "There no entity with given id $id" }
        file.delete()
    }
}
