package Async

import com.mongodb.client.MongoDatabase
import org.litote.kmongo.deleteOneById
import org.litote.kmongo.findOneById
import org.litote.kmongo.replaceOneById

class Doc(val _id: String, val data: String)

class MongoStorage<T> (
    private val collectionName: String,
    private val factory: (String) -> T,
    val serializer: StringSerializer<T>,
    database: MongoDatabase
    ) : Storage<String,T>
    {
        val collection = database.getCollection(collectionName, Doc::class.java)

        /**
         * Throws Exception if already exists a document with the same Id.
         */
        override fun new(id: String): T {
            /**
             * Validate that id is unique and there is no other file with that path.
             */
            require(load(id) == null) { "There is already a document with given id $id" }
            /**
             * Create a new entity T and save in on file system.
             */
            val obj = factory(id)
            val objStr = serializer.write(obj)
            collection.insertOne(Doc(id, objStr))
            return obj
        }

        override fun load(id: String): T? {
            val doc = collection.findOneById(id) ?: return null

            /**
             * 1. read the String content of a document
             * 2. String -> Entity
             */
            val objStr = doc.data
            return serializer.parse(objStr)
        }

        private fun checkExistence(id: String): Doc? {
            return collection.findOneById(id)
        }

        override fun save(id: String, obj: T) {
            require(checkExistence(id) != null) { "There is no document with given id $id" }
            val objStr = serializer.write(obj)
            collection.replaceOneById(id, Doc(id, objStr))
        }

        override fun delete(id: String) {
            require(load(id) != null) { "There is no document with given id $id" }
            collection.deleteOneById(id)
        }

}