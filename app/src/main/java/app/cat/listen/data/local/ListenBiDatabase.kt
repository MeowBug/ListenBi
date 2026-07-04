package app.cat.listen.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import app.cat.listen.data.model.ListenSourceType

@Database(
    entities = [
        ListenItemEntity::class,
        PlaybackProgressEntity::class,
        PlaybackBookmarkEntity::class
    ],
    version = 1,
    exportSchema = false
)
@TypeConverters(ListenBiTypeConverters::class)
abstract class ListenBiDatabase : RoomDatabase() {
    abstract fun listenBiDao(): ListenBiDao
}

class ListenBiTypeConverters {
    @TypeConverter
    fun listenSourceTypeToString(type: ListenSourceType): String = type.name

    @TypeConverter
    fun listenSourceTypeFromString(value: String): ListenSourceType {
        return ListenSourceType.valueOf(value)
    }
}
