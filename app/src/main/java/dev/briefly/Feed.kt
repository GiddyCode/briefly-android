package dev.briefly

import androidx.paging.*
import androidx.room.*
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import retrofit2.http.GET
import retrofit2.http.Query as Param

const val SIZE = 6

@Entity
data class Story(@PrimaryKey val id: Long, val section: String, val title: String, val body: String)

@Entity
data class Saved(@PrimaryKey val id: Long)

@Dao
interface Articles {
    @Query("SELECT * FROM Story ORDER BY id DESC")
    fun feed(): PagingSource<Int, Story>

    @Query("SELECT Story.* FROM Story JOIN Saved USING(id) ORDER BY id DESC")
    fun library(): PagingSource<Int, Story>

    @Query("SELECT * FROM Story WHERE id=:id")
    fun article(id: Long): Flow<Story?>

    @Query("SELECT EXISTS(SELECT 1 FROM Saved WHERE id=:id)")
    fun saved(id: Long): Flow<Boolean>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun save(item: Saved)

    @Query("DELETE FROM Saved WHERE id=:id")
    suspend fun remove(id: Long)

    @Query("SELECT MIN(id) FROM Story")
    suspend fun oldest(): Long?

    @Query("SELECT MAX(id) FROM Story")
    suspend fun newest(): Long?

    @Query("SELECT COUNT(*) FROM Story")
    suspend fun count(): Int

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insert(rows: List<Story>)
}

@Database(entities = [Story::class, Saved::class], version = 1)
abstract class NewsDb : RoomDatabase() {
    abstract fun articles(): Articles
}

interface Wire {
    @GET("stories")
    suspend fun fetch(@Param("before") before: Long?, @Param("after") after: Long?): List<Story>
}

// Newer pages arrive oldest first so an interrupted catch-up never skips an ID.
fun validate(rows: List<Story>, before: Long?, after: Long?) {
    require(rows.size <= SIZE)
    var previous = before ?: after
    for (story in rows) {
        require(story.id > 0 && story.section.isNotBlank() && story.title.isNotBlank() && story.body.isNotBlank())
        previous?.let { require(if (after == null) story.id < it else story.id > it) }
        previous = story.id
    }
}

@Singleton
class Repository @Inject constructor(val dao: Articles, private val wire: Wire) {
    private val mutex = Mutex()

    suspend fun download(older: Boolean): Boolean = mutex.withLock {
        val before = if (older) dao.oldest() else null
        var after = if (older) null else dao.newest()
        var rows: List<Story>
        do {
            rows = try {
                wire.fetch(before, after).also { validate(it, before, after) }
            } catch (e: java.util.concurrent.CancellationException) {
                throw e
            } catch (e: RuntimeException) {
                throw IOException("Invalid wire response", e)
            }
            if (rows.isNotEmpty()) dao.insert(rows)
            if (after == null || rows.size < SIZE) break
            after = rows.last().id
        } while (true)
        rows.size < SIZE
    }
}

@OptIn(ExperimentalPagingApi::class)
class Feed(private val repo: Repository) : RemoteMediator<Int, Story>() {
    override suspend fun load(loadType: LoadType, state: PagingState<Int, Story>): MediatorResult {
        if (loadType == LoadType.PREPEND) return MediatorResult.Success(true)
        return try {
            val end = repo.download(loadType == LoadType.APPEND)
            MediatorResult.Success(if (loadType == LoadType.REFRESH) repo.dao.oldest() == null else end)
        } catch (e: IOException) {
            MediatorResult.Error(e)
        }
    }
}
