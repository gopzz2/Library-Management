package com.lcube.library;

import com.lcube.library.model.Book;
import com.lcube.library.model.Member;
import com.lcube.library.service.BookService;
import com.lcube.library.service.MemberService;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

// Runs once when the app starts: adds sample data so the page is not empty
@Component
public class DataLoader implements CommandLineRunner {

    private final BookService bookService;
    private final MemberService memberService;

    public DataLoader(BookService bookService, MemberService memberService) {
        this.bookService = bookService;
        this.memberService = memberService;
    }

    @Override
    public void run(String... args) {
        addBook("Wings of Fire", "A.P.J. Abdul Kalam", "Biography", 3);
        addBook("Head First Java", "Kathy Sierra", "Programming", 2);
        addBook("Clean Code", "Robert C. Martin", "Programming", 1);
        addMember("Arun Kumar", "arun@example.com");
        addMember("Meena S", "meena@example.com");
    }

    private void addBook(String title, String author, String category, int copies) {
        Book b = new Book();
        b.setTitle(title);
        b.setAuthor(author);
        b.setCategory(category);
        b.setTotalCopies(copies);
        bookService.create(b);
    }

    private void addMember(String name, String email) {
        Member m = new Member();
        m.setName(name);
        m.setEmail(email);
        memberService.create(m);
    }
}
