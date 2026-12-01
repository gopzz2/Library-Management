package com.lcube.library.service;

import com.lcube.library.exception.BusinessException;
import com.lcube.library.exception.ResourceNotFoundException;
import com.lcube.library.model.Book;
import com.lcube.library.model.Loan;
import com.lcube.library.model.Member;
import com.lcube.library.repository.BookRepository;
import com.lcube.library.repository.LoanRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
public class LoanService {

    private static final int LOAN_DAYS = 14;        // a book can be kept for 14 days
    private static final double FINE_PER_DAY = 5.0; // Rs.5 for every late day

    private final LoanRepository loanRepository;
    private final BookRepository bookRepository;
    private final BookService bookService;
    private final MemberService memberService;

    public LoanService(LoanRepository loanRepository, BookRepository bookRepository,
                       BookService bookService, MemberService memberService) {
        this.loanRepository = loanRepository;
        this.bookRepository = bookRepository;
        this.bookService = bookService;
        this.memberService = memberService;
    }

    public List<Loan> getAll() {
        return loanRepository.findAll();
    }

    // @Transactional: both changes (book copies and new loan) are saved together or not at all
    @Transactional
    public Loan issueBook(Long bookId, Long memberId) {
        Book book = bookService.getById(bookId);
        Member member = memberService.getById(memberId);

        if (book.getAvailableCopies() <= 0) {
            throw new BusinessException("No copies available for '" + book.getTitle() + "'.");
        }
        if (loanRepository.existsByBookIdAndMemberIdAndReturnDateIsNull(bookId, memberId)) {
            throw new BusinessException("This member already has this book.");
        }

        book.setAvailableCopies(book.getAvailableCopies() - 1);
        bookRepository.save(book);

        Loan loan = new Loan();
        loan.setBook(book);
        loan.setMember(member);
        loan.setIssueDate(LocalDate.now());
        loan.setDueDate(LocalDate.now().plusDays(LOAN_DAYS));
        return loanRepository.save(loan);
    }

    @Transactional
    public Loan returnBook(Long loanId) {
        Loan loan = loanRepository.findById(loanId)
                .orElseThrow(() -> new ResourceNotFoundException("Loan not found with id " + loanId));

        if (loan.getReturnDate() != null) {
            throw new BusinessException("This book is already returned.");
        }

        LocalDate today = LocalDate.now();
        long lateDays = ChronoUnit.DAYS.between(loan.getDueDate(), today);
        loan.setFine(lateDays > 0 ? lateDays * FINE_PER_DAY : 0);
        loan.setReturnDate(today);

        Book book = loan.getBook();
        book.setAvailableCopies(book.getAvailableCopies() + 1);
        bookRepository.save(book);

        return loanRepository.save(loan);
    }
}
