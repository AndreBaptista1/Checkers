package Storage

import com.mongodb.*
import com.mongodb.client.*
import org.litote.kmongo.KMongo


class MongoDB {
    var connectionString: ConnectionString =
        ConnectionString("mongodb+srv://TDSGRUPO11:tdsgrupo11@tds-checkers.mkjdo3m.mongodb.net/?retryWrites=true&w=majority")
    var mongoClient: MongoClient = KMongo.createClient(connectionString)
    var database: MongoDatabase = mongoClient.getDatabase("Checkers")
}