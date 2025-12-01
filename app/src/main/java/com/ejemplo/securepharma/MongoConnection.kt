package com.ejemplo.securepharma

import android.util.Log
import com.mongodb.kotlin.client.coroutine.MongoClient
import com.mongodb.kotlin.client.coroutine.MongoDatabase
import org.bson.Document

object MongoConnection {

    private const val CONNECTION_STRING = "mongodb://admin:eva4@ac-1keiwpv-shard-00-00.s94knac.mongodb.net:27017/?ssl=true&authSource=admin&retryWrites=true&w=majority&tlsInsecure=true"
    private const val DB_NAME = "SecurePharma"

    private val client by lazy {
        try {
            MongoClient.create(CONNECTION_STRING)
        } catch (e: Exception) {
            Log.e("MongoConnection", "Client creation failed: ${e.message}")
            throw e
        }
    }

    val database: MongoDatabase by lazy {
        client.getDatabase(DB_NAME)
    }

    suspend fun probarConexion(): Boolean {
        return try {
            Log.d("MongoConnection", "Attempting connection...")
            val cantidad = database.getCollection<Document>("sensor_data").countDocuments()
            Log.d("MongoConnection", "Connection established. Document count: $cantidad")
            true
        } catch (e: Exception) {
            Log.e("MongoConnection", "Connection failed: ${e.message}")
            false
        }
    }
}