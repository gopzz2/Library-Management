package com.lcube.library.repository;

import com.lcube.library.model.Loan;
import org.springframework.data.jpa.repository.JpaRepository;

public interface LoanRepository extends JpaRepository<Loan, Long> {

    // Spring creates these queries from the method names
    boolean existsByBookId(Long bookId);

    boolean existsByMemberId(Long memberId);

    boolean existsByBookIdAndMemberIdAndReturnDateIsNull(Long bookId, Long memberId);
}
