package jp.studyreward.app.data

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Dao
interface QuestionDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(questions: List<QuestionEntity>)

    @Query("SELECT COUNT(*) FROM questions")
    suspend fun count(): Int

    @Query("SELECT * FROM questions WHERE gradeIndex = :grade AND subjectIndex = :subject AND (:unit = '' OR unit = :unit)")
    suspend fun forCategory(grade: Int, subject: Int, unit: String = ""): List<QuestionEntity>

    @Query("SELECT DISTINCT unit FROM questions WHERE gradeIndex = :grade AND subjectIndex = :subject AND unit != '' ORDER BY unit")
    suspend fun unitsFor(grade: Int, subject: Int): List<String>
}

@Dao
interface AttemptDao {
    @Insert
    suspend fun insert(attempt: AttemptEntity)

    @Query("SELECT * FROM attempts ORDER BY timestamp DESC")
    fun all(): Flow<List<AttemptEntity>>

    @Query("SELECT subjectIndex, COUNT(*) as attempts, SUM(correct) as correct, SUM(total) as total FROM attempts GROUP BY subjectIndex")
    fun subjectStats(): Flow<List<SubjectStatRow>>
}

data class SubjectStatRow(
    val subjectIndex: Int,
    val attempts: Int,
    val correct: Int,
    val total: Int
)

@Database(entities = [QuestionEntity::class, AttemptEntity::class], version = 2, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun questionDao(): QuestionDao
    abstract fun attemptDao(): AttemptDao

    companion object {
        @Volatile private var instance: AppDatabase? = null

        fun get(context: Context): AppDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(context, AppDatabase::class.java, "study_reward.db")
                    .fallbackToDestructiveMigration()
                    .build().also { instance = it }
            }
    }
}
