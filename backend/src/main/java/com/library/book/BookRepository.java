package com.library.book;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface BookRepository extends JpaRepository<Book, Long> {
  boolean existsByIsbn(String isbn);

  @Query("SELECT b FROM Book b WHERE :q IS NULL OR LOWER(b.title) LIKE :q OR LOWER(b.author) LIKE :q")
  Page<Book> search(@Param("q") String q, Pageable pageable);
}
