package Async

import com.mongodb.*
import com.mongodb.client.*
import com.mongodb.reactivestreams.client.MongoClient
//import org.litote.kmongo.KMongo
import org.litote.kmongo.coroutine.CoroutineClient
import org.litote.kmongo.coroutine.CoroutineDatabase
import org.litote.kmongo.reactivestreams.KMongo


class MongoDB {
    var connectionString: ConnectionString =
        ConnectionString("mongodb+srv://TDSGRUPO11:tdsgrupo11@tds-checkers.mkjdo3m.mongodb.net/?retryWrites=true&w=majority")
    var mongoClient: CoroutineClient =  CoroutineClient(KMongo.createClient(connectionString))
    var database: CoroutineDatabase = mongoClient.getDatabase("Checkers")

}