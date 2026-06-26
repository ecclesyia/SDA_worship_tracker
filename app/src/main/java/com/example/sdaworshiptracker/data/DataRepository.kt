package com.example.sdaworshiptracker.data

import kotlinx.coroutines.flow.Flow

interface DataRepository {
    // Worship Services
    val worshipServices: Flow<List<WorshipService>>
    fun getWorshipServiceById(id: Int): Flow<WorshipService?>
    suspend fun insertWorshipService(service: WorshipService): Long
    suspend fun updateWorshipService(service: WorshipService)
    suspend fun deleteWorshipService(service: WorshipService)

    // Books
    val books: Flow<List<Book>>
    fun getBooksByStatus(status: String): Flow<List<Book>>
    fun getBookById(id: Int): Flow<Book?>
    suspend fun insertBook(book: Book): Long
    suspend fun updateBook(book: Book)
    suspend fun deleteBook(book: Book)

    // Quotes
    val quotes: Flow<List<Quote>>
    fun getQuotesForBook(bookId: Int): Flow<List<Quote>>
    suspend fun insertQuote(quote: Quote): Long
    suspend fun deleteQuote(quote: Quote)

    // Hymns
    val hymns: Flow<List<Hymn>>
    val favoriteHymns: Flow<List<Hymn>>
    fun searchHymns(query: String): Flow<List<Hymn>>
    suspend fun getHymnById(id: Int): Hymn?
    suspend fun updateHymn(hymn: Hymn)
}

class DefaultDataRepository(
    private val worshipDao: WorshipDao,
    private val bookDao: BookDao,
    private val quoteDao: QuoteDao,
    private val hymnDao: HymnDao
) : DataRepository {
    override val worshipServices: Flow<List<WorshipService>> = worshipDao.getAllWorshipServices()
    override fun getWorshipServiceById(id: Int): Flow<WorshipService?> = worshipDao.getWorshipServiceById(id)
    override suspend fun insertWorshipService(service: WorshipService): Long = worshipDao.insertWorshipService(service)
    override suspend fun updateWorshipService(service: WorshipService) = worshipDao.updateWorshipService(service)
    override suspend fun deleteWorshipService(service: WorshipService) = worshipDao.deleteWorshipService(service)

    override val books: Flow<List<Book>> = bookDao.getAllBooks()
    override fun getBooksByStatus(status: String): Flow<List<Book>> = bookDao.getBooksByStatus(status)
    override fun getBookById(id: Int): Flow<Book?> = bookDao.getBookById(id)
    override suspend fun insertBook(book: Book): Long = bookDao.insertBook(book)
    override suspend fun updateBook(book: Book) = bookDao.updateBook(book)
    override suspend fun deleteBook(book: Book) = bookDao.deleteBook(book)

    override val quotes: Flow<List<Quote>> = quoteDao.getAllQuotes()
    override fun getQuotesForBook(bookId: Int): Flow<List<Quote>> = quoteDao.getQuotesForBook(bookId)
    override suspend fun insertQuote(quote: Quote): Long = quoteDao.insertQuote(quote)
    override suspend fun deleteQuote(quote: Quote) = quoteDao.deleteQuote(quote)

    override val hymns: Flow<List<Hymn>> = hymnDao.getAllHymns()
    override val favoriteHymns: Flow<List<Hymn>> = hymnDao.getFavoriteHymns()
    override fun searchHymns(query: String): Flow<List<Hymn>> {
        val idQuery = query.toIntOrNull() ?: -1
        return hymnDao.searchHymns(query, idQuery)
    }
    override suspend fun getHymnById(id: Int): Hymn? = hymnDao.getHymnById(id)
    override suspend fun updateHymn(hymn: Hymn) = hymnDao.updateHymn(hymn)
}
