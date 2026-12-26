package com.belltree.readtrackapi.client

/** 指定したidの本がGoogle Booksにない */
class BookNotFoundException(id: String) : Exception("Book not found: $id")

/** Google Booksが時間内に返事をしなかった */
class GoogleBooksTimeoutException(cause: Throwable) : Exception("Google Books timed out", cause)

/** Google Booksにつながらない、または失敗の返事が来た */
class GoogleBooksUnavailableException(cause: Throwable) : Exception("Google Books request failed", cause)
