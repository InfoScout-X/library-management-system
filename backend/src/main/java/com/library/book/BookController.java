package com.library.book;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.util.List;
import java.util.Map;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import com.library.common.ApiResponse;
import com.library.common.BusinessException;

@RestController
@RequestMapping("/api/v1/books")
public class BookController {
  private final BookRepository books;

  public BookController(BookRepository books) {
    this.books = books;
  }

  @PostMapping
  public ResponseEntity<ApiResponse<Map<String, Object>>> create(@Valid @RequestBody BookCreateRequest request) {
    if (books.existsByIsbn(request.isbn())) {
      throw new BusinessException("CONFLICT", "ISBN already exists");
    }
    // shortcut: check-then-insert is not atomic; add a unique-constraint catch if concurrent creates are expected.
    Book saved = books.save(new Book(request.isbn(), request.title(), request.author(), request.totalCopies()));
    return ResponseEntity.status(HttpStatus.CREATED).body(ApiResponse.ok(toMap(saved)));
  }

  @GetMapping
  public ApiResponse<Map<String, Object>> list(
      @RequestParam(defaultValue = "0") @Min(0) int page,
      @RequestParam(defaultValue = "20") @Min(1) int size,
      @RequestParam(required = false) String q) {
    // shortcut: cap page size at 100 to bound memory on this box; raise when larger pages are needed.
    String pattern = blankToNull(q) == null ? null : "%" + q.toLowerCase() + "%";
    Page<Book> result = books.search(pattern, PageRequest.of(page, Math.min(size, 100)));
    List<Map<String, Object>> items = result.getContent().stream().map(BookController::toMap).toList();
    return ApiResponse.ok(Map.of(
        "items", items,
        "page", page,
        "size", size,
        "totalElements", result.getTotalElements()));
  }

  private static String blankToNull(String value) {
    return value == null || value.isBlank() ? null : value;
  }

  private static Map<String, Object> toMap(Book book) {
    return Map.of(
        "id", book.getId(),
        "isbn", book.getIsbn(),
        "title", book.getTitle(),
        "author", book.getAuthor(),
        "totalCopies", book.getTotalCopies(),
        "availableCopies", book.getAvailableCopies(),
        "status", book.getStatus());
  }

  public record BookCreateRequest(
      @NotBlank String isbn,
      @NotBlank String title,
      @NotBlank String author,
      @NotNull @Min(0) Integer totalCopies) {
  }
}
