package com.aleyleo.app.database

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.aleyleo.app.dao.ProductoDao
import com.aleyleo.app.dao.ProductoImagenDao
import com.aleyleo.app.dao.CarritoDao
import com.aleyleo.app.dao.UsuarioDao
import com.aleyleo.app.model.CarritoItem
import com.aleyleo.app.model.Producto
import com.aleyleo.app.model.ProductoImagen
import com.aleyleo.app.model.Usuario

@Database(
    entities = [
        Usuario::class,
        Producto::class,
        ProductoImagen::class,
        CarritoItem::class
    ],
    version = 9,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun usuarioDao(): UsuarioDao
    abstract fun productoDao(): ProductoDao
    abstract fun productoImagenDao(): ProductoImagenDao
    abstract fun carritoDao(): CarritoDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "db_proyecto"
                )
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}
