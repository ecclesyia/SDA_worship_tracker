package com.example.sdaworshiptracker.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

@Database(entities = [WorshipService::class, Book::class, Quote::class, Hymn::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
    abstract fun worshipDao(): WorshipDao
    abstract fun bookDao(): BookDao
    abstract fun quoteDao(): QuoteDao
    abstract fun hymnDao(): HymnDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getDatabase(context: Context, scope: CoroutineScope): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "sda_worship_tracker_database"
                )
                .addCallback(AppDatabaseCallback(scope))
                .build()
                INSTANCE = instance
                instance
            }
        }
    }

    private class AppDatabaseCallback(
        private val scope: CoroutineScope
    ) : RoomDatabase.Callback() {
        override fun onCreate(db: SupportSQLiteDatabase) {
            super.onCreate(db)
            INSTANCE?.let { database ->
                scope.launch(Dispatchers.IO) {
                    prepopulateHymns(database.hymnDao())
                    prepopulateSampleBooks(database.bookDao())
                    prepopulateSampleWorship(database.worshipDao())
                }
            }
        }

        private suspend fun prepopulateHymns(hymnDao: HymnDao) {
            val hymnsList = listOf(
                Hymn(
                    id = 1,
                    title = "Praise to the Lord",
                    category = "Praise and Adoration",
                    lyrics = """
                        Praise to the Lord, the Almighty, the King of creation!
                        O my soul, praise Him, for He is thy health and salvation!
                        All ye who hear, now to His temple draw near;
                        Join ye in glad adoration!

                        Praise to the Lord, who o'er all things so wondrously reigneth,
                        Shelters thee under His wings, yea, so gently sustaineth!
                        Hast thou not seen how thy desires e'er have been
                        Granted in what He ordaineth?

                        Praise to the Lord, who doth prosper thy work and defend thee;
                        Surely His goodness and mercy here daily attend thee.
                        Ponder anew what the Almighty can do,
                        If with His love He befriend thee.
                    """.trimIndent()
                ),
                Hymn(
                    id = 100,
                    title = "Great Is Thy Faithfulness",
                    category = "God's Faithfulness",
                    lyrics = """
                        Great is Thy faithfulness, O God my Father,
                        There is no shadow of turning with Thee;
                        Thou changest not, Thy compassions, they fail not;
                        As Thou hast been Thou forever wilt be.

                        Refrain:
                        Great is Thy faithfulness! Great is Thy faithfulness!
                        Morning by morning new mercies I see;
                        All I have needed Thy hand hath provided—
                        Great is Thy faithfulness, Lord, unto me!

                        Summer and winter, and springtime and harvest,
                        Sun, moon and stars in their courses above,
                        Join with all nature in manifold witness
                        To Thy great faithfulness, mercy and love.
                    """.trimIndent()
                ),
                Hymn(
                    id = 213,
                    title = "Jesus is Coming Again",
                    category = "Second Coming",
                    lyrics = """
                        Lift up the trumpet, and loud let it ring:
                        Jesus is coming again!
                        Cheered by the promise to Jesus we cling:
                        Jesus is coming again!

                        Refrain:
                        Coming again, coming again,
                        Jesus is coming again!

                        Echo it, hilltops; proclaim it, ye plains:
                        Jesus is coming again!
                        Coming in glory, the Savior now reigns:
                        Jesus is coming again!
                    """.trimIndent()
                ),
                Hymn(
                    id = 330,
                    title = "Take My Life and Let It Be",
                    category = "Consecration",
                    lyrics = """
                        Take my life, and let it be
                        Consecrated, Lord, to Thee;
                        Take my moments and my days,
                        Let them flow in ceaseless praise.

                        Take my hands, and let them move
                        At the impulse of Thy love;
                        Take my feet, and let them be
                        Swift and beautiful for Thee.

                        Take my voice, and let me sing
                        Always, only, for my King;
                        Take my lips, and let them be
                        Filled with messages from Thee.
                    """.trimIndent()
                ),
                Hymn(
                    id = 493,
                    title = "Fill My Cup, Lord",
                    category = "Worship and Prayer",
                    lyrics = """
                        Like the woman at the well I was seeking
                        For things that could not satisfy;
                        And then I heard my Savior speaking:
                        "Draw from my well that never shall run dry".

                        Refrain:
                        Fill my cup, Lord, I lift it up, Lord!
                        Come and quench this thirsting of my soul;
                        Bread of heaven, Feed me till I want no more—
                        Fill my cup, fill it up and make me whole!
                    """.trimIndent()
                )
            )
            hymnDao.insertHymns(hymnsList)
        }

        private suspend fun prepopulateSampleBooks(bookDao: BookDao) {
            val booksList = listOf(
                Book(
                    title = "Steps to Christ",
                    author = "Ellen G. White",
                    category = "Spiritual Growth",
                    totalPages = 128,
                    currentPage = 45,
                    status = "READING",
                    dateStarted = System.currentTimeMillis() - 1000L * 60 * 60 * 24 * 7 // 7 days ago
                ),
                Book(
                    title = "The Desire of Ages",
                    author = "Ellen G. White",
                    category = "Life of Christ",
                    totalPages = 866,
                    currentPage = 0,
                    status = "TO_READ"
                ),
                Book(
                    title = "The Great Controversy",
                    author = "Ellen G. White",
                    category = "Prophecy & History",
                    totalPages = 678,
                    currentPage = 678,
                    status = "COMPLETED",
                    rating = 5,
                    dateStarted = System.currentTimeMillis() - 1000L * 60 * 60 * 24 * 30,
                    dateCompleted = System.currentTimeMillis() - 1000L * 60 * 60 * 24 * 10
                )
            )
            booksList.forEach { bookDao.insertBook(it) }
        }

        private suspend fun prepopulateSampleWorship(worshipDao: WorshipDao) {
            val sampleWorship = WorshipService(
                date = System.currentTimeMillis() - 1000L * 60 * 60 * 24 * 7, // 7 days ago (last Sabbath)
                sermonTitle = "Walking in His Steps",
                speaker = "Pastor John Andrews",
                scripturePassage = "1 Peter 2:21-25",
                sermonNotes = "1. Christ is our perfect pattern.\n2. We are called to follow His suffering and service.\n3. The importance of humility in daily Christian walk.",
                specialMusic = "The Church Choir",
                hymns = "1,330"
            )
            worshipDao.insertWorshipService(sampleWorship)
        }
    }
}
