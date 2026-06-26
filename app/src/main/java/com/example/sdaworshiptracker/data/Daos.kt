package com.example.sdaworshiptracker.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface WorshipDao {
    @Query("SELECT * FROM worship_services ORDER BY date DESC")
    fun getAllWorshipServices(): Flow<List<WorshipService>>

    @Query("SELECT * FROM worship_services WHERE id = :id")
    fun getWorshipServiceById(id: Int): Flow<WorshipService?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWorshipService(service: WorshipService): Long

    @Update
    suspend fun updateWorshipService(service: WorshipService)

    @Delete
    suspend fun deleteWorshipService(service: WorshipService)
}

@Dao
interface BookDao {
    @Query("SELECT * FROM books ORDER BY id DESC")
    fun getAllBooks(): Flow<List<Book>>

    @Query("SELECT * FROM books WHERE status = :status ORDER BY id DESC")
    fun getBooksByStatus(status: String): Flow<List<Book>>

    @Query("SELECT * FROM books WHERE id = :id")
    fun getBookById(id: Int): Flow<Book?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBook(book: Book): Long

    @Update
    suspend fun updateBook(book: Book)

    @Delete
    suspend fun deleteBook(book: Book)
}

@Dao
interface QuoteDao {
    @Query("SELECT * FROM quotes ORDER BY dateAdded DESC")
    fun getAllQuotes(): Flow<List<Quote>>

    @Query("SELECT * FROM quotes WHERE bookId = :bookId ORDER BY dateAdded DESC")
    fun getQuotesForBook(bookId: Int): Flow<List<Quote>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertQuote(quote: Quote): Long

    @Delete
    suspend fun deleteQuote(quote: Quote)
}

@Dao
interface HymnDao {
    @Query("SELECT * FROM hymns ORDER BY id ASC")
    fun getAllHymns(): Flow<List<Hymn>>

    @Query("SELECT * FROM hymns WHERE isFavorite = 1 ORDER BY id ASC")
    fun getFavoriteHymns(): Flow<List<Hymn>>

    @Query("SELECT * FROM hymns WHERE title LIKE '%' || :query || '%' OR lyrics LIKE '%' || :query || '%' OR id = :idQuery ORDER BY id ASC")
    fun searchHymns(query: String, idQuery: Int): Flow<List<Hymn>>

    @Query("SELECT * FROM hymns WHERE id = :id")
    suspend fun getHymnById(id: Int): Hymn?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertHymns(hymns: List<Hymn>)

    @Update
    suspend fun updateHymn(hymn: Hymn)
}
