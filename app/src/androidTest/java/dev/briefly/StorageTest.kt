package dev.briefly

import androidx.paging.*
import androidx.room.Room
import androidx.test.platform.app.InstrumentationRegistry
import java.io.IOException
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.first
import org.junit.*
import org.junit.Assert.*

@OptIn(ExperimentalPagingApi::class)
class StorageTest {
    private val context = InstrumentationRegistry.getInstrumentation().targetContext
    private val file = "test-${System.nanoTime()}"
    private fun open() = Room.databaseBuilder(context, NewsDb::class.java, file).build()
    private var db = open()
    private val dao get() = db.articles()
    private var high = 14L
    private var failAt: Long? = -1
    private fun story(i: Long) = Story(i, "City", "Story $i", "Full body $i")
    private val wire = object : Wire {
        override suspend fun fetch(before: Long?, after: Long?): List<Story> {
            if (after == failAt) throw IOException("offline")
            val range = if (after != null) (after + 1)..high else ((before ?: (high + 1)) - 1) downTo 1L
            return range.take(SIZE).map(::story)
        }
    }

    @After fun close() {
        db.close()
        context.deleteDatabase(file)
    }

    @Test fun pagination() = runBlocking {
        val mediator = Feed(Repository(dao, wire))
        val state = PagingState<Int, Story>(emptyList(), null, PagingConfig(SIZE), 0)
        for (count in listOf(6, 12, 14, 14)) {
            val type = if (count == 6) LoadType.REFRESH else LoadType.APPEND
            val result = mediator.load(type, state) as RemoteMediator.MediatorResult.Success
            assertEquals(count == 14, result.endOfPaginationReached)
            assertEquals(count, dao.count())
        }
        assertEquals(1L, dao.oldest()!!)
    }

    @Test fun diskReopen() = runBlocking {
        Repository(dao, wire).download(false)
        dao.save(Saved(14))
        db.close()
        db = open()
        assertEquals(story(14), dao.article(14).first())
        assertTrue(dao.saved(14).first())
    }

    @Test fun interruptedCatchUpAndConcurrentReplay() = runBlocking {
        val repo = Repository(dao, wire)
        repo.download(false)
        dao.save(Saved(14))
        high = 28
        failAt = 20
        try {
            repo.download(false)
            fail("Expected interruption")
        } catch (e: IOException) {
            assertEquals(20L, dao.newest()!!)
        }
        failAt = -1
        List(4) { async(Dispatchers.IO) { repo.download(false) } }.awaitAll()
        dao.insert(listOf(story(14)))
        assertEquals(20, dao.count())
        assertEquals(28L, dao.newest()!!)
        assertTrue(dao.saved(14).first())
    }
}
