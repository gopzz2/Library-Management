package com.lcube.library.controller;

import com.lcube.library.model.Loan;
import com.lcube.library.service.LoanService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/loans")
public class LoanController {

    private final LoanService service;

    public LoanController(LoanService service) {
        this.service = service;
    }

    @GetMapping
    public List<Loan> getAll() {
        return service.getAll();
    }

    // POST /api/loans/issue   body: {"bookId":1,"memberId":2}
    @PostMapping("/issue")
    public ResponseEntity<Loan> issue(@Valid @RequestBody IssueRequest request) {
        Loan loan = service.issueBook(request.bookId(), request.memberId());
        return ResponseEntity.status(HttpStatus.CREATED).body(loan);
    }

    // PUT /api/loans/5/return
    @PutMapping("/{id}/return")
    public Loan returnBook(@PathVariable Long id) {
        return service.returnBook(id);
    }
}
