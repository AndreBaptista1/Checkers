package Async

import com.mongodb.client.MongoDatabase
import org.litote.kmongo.coroutine.*
import org.litote.kmongo.deleteOneById
import org.litote.kmongo.findOneById
import org.litote.kmongo.replaceOneById

class DocAsync(val _id: String, val data: String)

class MongoStorageAsync<T>(
    private val collectionName: String,
    private val factory: (String) -> T,
    override val serializer: StringSerializer<T>,
    db: CoroutineDatabase
) : StorageAsync<String, T> {
    private val collection = db.getCollection<DocAsync>(collectionName)

    override suspend fun new(id: String): T {
        /**
         * Validate that id is unique and there is no other file with that path.
         */
        require(load(id) == null) { "There is already a document with given id $id" }
        /**
         * Create a new entity T and save in on file system.
         */
        val obj = factory(id)
        val objStr = serializer.write(obj)
        collection.insertOne(DocAsync(id, objStr))
        return obj
    }

    override suspend fun load(id: String): T? {
        val doc = collection.findOneById(id) ?: return null

        /**
         * 1. read the String content of a document
         * 2. String -> Entity
         */
        val objStr = doc.data
        return serializer.parse(objStr)
    }

    private suspend fun checkExistence(id: String): DocAsync? {
        return collection.findOneById(id)
    }

    override suspend fun save(id: String, obj: T) {
        require(checkExistence(id) != null) { "There is no document with given id $id" }
        val objStr = serializer.write(obj)
        collection.replaceOneById(id, DocAsync(id, objStr))
    }

    override suspend fun delete(id: String) {
        require(load(id) != null) { "There is no document with given id $id" }
        collection.deleteOneById(id)
    }

}