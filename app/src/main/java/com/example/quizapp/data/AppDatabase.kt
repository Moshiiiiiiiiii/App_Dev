package com.example.quizapp.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverter
import androidx.room.TypeConverters
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

class Converters {
    @TypeConverter
    fun fromRole(role: Role): String = role.name

    @TypeConverter
    fun toRole(value: String): Role = Role.valueOf(value)

    @TypeConverter
    fun fromQuizType(type: QuizType): String = type.name

    @TypeConverter
    fun toQuizType(value: String): QuizType = QuizType.valueOf(value)
}

@Database(
    entities = [User::class, Quiz::class, Question::class, QuizResult::class],
    version = 4,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {

    abstract fun userDao(): UserDao
    abstract fun quizDao(): QuizDao
    abstract fun questionDao(): QuestionDao
    abstract fun resultDao(): ResultDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        // Default accounts so the app is usable on first launch.
        const val DEFAULT_ADMIN_USERNAME = "admin"
        const val DEFAULT_ADMIN_PASSWORD = "admin123"
        const val DEFAULT_TEACHER_USERNAME = "teacher"
        const val DEFAULT_TEACHER_PASSWORD = "teacher123"

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "quizapp.db"
                )
                .fallbackToDestructiveMigration()
                .addCallback(object : Callback() {
                    override fun onCreate(db: androidx.sqlite.db.SupportSQLiteDatabase) {
                        super.onCreate(db)
                        seedDefaultUsers()
                    }

                    override fun onOpen(db: androidx.sqlite.db.SupportSQLiteDatabase) {
                        super.onOpen(db)
                        seedDefaultUsers()
                    }
                }).build()
                INSTANCE = instance
                instance
            }
        }

        private fun seedDefaultUsers() {
            CoroutineScope(Dispatchers.IO).launch {
                val dao = INSTANCE?.userDao() ?: return@launch
                
                // Ensure Admin exists
                if (dao.findByUsername(DEFAULT_ADMIN_USERNAME) == null) {
                    dao.insert(
                        User(
                            username = DEFAULT_ADMIN_USERNAME,
                            password = DEFAULT_ADMIN_PASSWORD,
                            fullName = "System Administrator",
                            role = Role.ADMIN
                        )
                    )
                }

                // Ensure Teacher exists
                if (dao.findByUsername(DEFAULT_TEACHER_USERNAME) == null) {
                    dao.insert(
                        User(
                            username = DEFAULT_TEACHER_USERNAME,
                            password = DEFAULT_TEACHER_PASSWORD,
                            fullName = "Teacher User",
                            role = Role.TEACHER
                        )
                    )
                }
            }
        }
    }
}
