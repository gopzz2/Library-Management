package com.lcube.library.service;

import com.lcube.library.exception.BusinessException;
import com.lcube.library.exception.ResourceNotFoundException;
import com.lcube.library.model.Book;
import com.lcube.library.repository.BookRepository;
import com.lcube.library.repository.LoanRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class BookService {

    private final BookRepository bookRepository;
    private final LoanRepository loanRepository;

    public BookService(BookRepository bookRepository, LoanRepository loanRepository) {
        this.bookRepository = bookRepository;
        this.loanRepository = loanRepository;
    }

    public List<Book> getAll(String search) {
        if (search == null || search.isBlank()) {
            return bookRepository.findAll();
        }
        String s = search.trim();
        return bookRepository.findByTitleContainingIgnoreCaseOrAuthorContainingIgnoreCase(s, s);
    }

    public Book getById(Long id) {
        return bookRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Book not found with id " + id));
    }

    public Book create(Book book) {
        book.setId(null);
        book.setAvailableCopies(book.getTotalCopies()); // all copies are on the shelf
        return bookRepository.save(book);
    }

    public Book update(Long id, Book updated) {
        Book existing = getById(id);
        int issuedNow = existing.getTotalCopies() - existing.getAvailableCopies();
        if (updated.getTotalCopies() < issuedNow) {
            throw new BusinessException("Total copies cannot be less than copies currently issued (" + issuedNow + ").");
        }
        existing.setTitle(updated.getTitle());
        existing.setAuthor(updated.getAuthor());
        existing.setCategory(updated.getCategory());
        existing.setTotalCopies(updated.getTotalCopies());
        existing.setAvailableCopies(updated.getTotalCopies() - issuedNow);
        return bookRepository.save(existing);
    }

    public void delete(Long id) {
        Book existing = getById(id);
        if (loanRepository.existsByBookId(id)) {
            throw new BusinessException("This book has loan records and cannot be deleted.");
        }
        bookRepository.delete(existing);
    }
}
