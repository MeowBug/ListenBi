package app.cat.listen.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import app.cat.listen.data.model.ListenSourceType

@Database(
    entities = [
        ListenItemEntity::class,
        PlaybackProgressEntity::class,
        PlaybackBookmarkEntity::class
    ],
    version = 3,
    exportSchema = false
)
@TypeConverters(ListenBiTypeConverters::class)
abstract class ListenBiDatabase : RoomDatabase() {
    abstract fun listenBiDao(): ListenBiDao

    companion object {
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE listen_items ADD COLUMN bvid TEXT")
                db.execSQL("ALTER TABLE listen_items ADD COLUMN aid INTEGER")
            }
        }

        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    DELETE FROM listen_items
                    WHERE id IN ('listen-android-architecture', 'listen-history-night')
                       OR sourceFavoriteItemId IN ('video-android-architecture', 'video-history-night')
                    """.trimIndent()
                )
            }
        }
    }
}

class ListenBiTypeConverters {
    @TypeConverter
    fun listenSourceTypeToString(type: ListenSourceType): String = type.name

    @TypeConverter
    fun listenSourceTypeFromString(value: String): ListenSourceType {
        return ListenSourceType.valueOf(value)
    }
}
