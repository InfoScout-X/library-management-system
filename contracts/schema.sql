CREATE TABLE IF NOT EXISTS books (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  isbn VARCHAR(20) NOT NULL,
  title VARCHAR(255) NOT NULL,
  author VARCHAR(255) NOT NULL,
  total_copies INT NOT NULL DEFAULT 0,
  available_copies INT NOT NULL DEFAULT 0,
  status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT uk_books_isbn UNIQUE (isbn),
  CONSTRAINT chk_copies CHECK (available_copies BETWEEN 0 AND total_copies)
);
CREATE TABLE IF NOT EXISTS members (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  name VARCHAR(100) NOT NULL,
  email VARCHAR(255) NOT NULL,
  status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT uk_members_email UNIQUE (email)
);
CREATE TABLE IF NOT EXISTS borrow_records (
  id BIGINT AUTO_INCREMENT PRIMARY KEY,
  book_id BIGINT NOT NULL,
  member_id BIGINT NOT NULL,
  borrow_date DATE NOT NULL,
  due_date DATE NOT NULL,
  return_date DATE,
  status VARCHAR(20) NOT NULL DEFAULT 'BORROWED',
  created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
  CONSTRAINT fk_borrow_book FOREIGN KEY (book_id) REFERENCES books (id),
  CONSTRAINT fk_borrow_member FOREIGN KEY (member_id) REFERENCES members (id),
  CONSTRAINT chk_borrow_status CHECK (status IN ('BORROWED', 'RETURNED', 'OVERDUE')),
  INDEX idx_borrow_book (book_id),
  INDEX idx_borrow_member (member_id),
  INDEX idx_borrow_status (status)
);
