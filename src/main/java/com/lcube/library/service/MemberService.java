package com.lcube.library.service;

import com.lcube.library.exception.BusinessException;
import com.lcube.library.exception.ResourceNotFoundException;
import com.lcube.library.model.Member;
import com.lcube.library.repository.LoanRepository;
import com.lcube.library.repository.MemberRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class MemberService {

    private final MemberRepository memberRepository;
    private final LoanRepository loanRepository;

    public MemberService(MemberRepository memberRepository, LoanRepository loanRepository) {
        this.memberRepository = memberRepository;
        this.loanRepository = loanRepository;
    }

    public List<Member> getAll() {
        return memberRepository.findAll();
    }

    public Member getById(Long id) {
        return memberRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Member not found with id " + id));
    }

    public Member create(Member member) {
        member.setId(null);
        return memberRepository.save(member);
    }

    public void delete(Long id) {
        Member existing = getById(id);
        if (loanRepository.existsByMemberId(id)) {
            throw new BusinessException("This member has loan records and cannot be deleted.");
        }
        memberRepository.delete(existing);
    }
}
