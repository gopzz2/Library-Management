LIBRARY MANAGEMENT SYSTEM - FULL STACK
======================================
Frontend : HTML + CSS + JavaScript (src/main/resources/static)
Backend  : Java 17 + Spring Boot (REST APIs)
ORM      : Hibernate / Spring Data JPA
Database : H2 (in-memory, no setup). MySQL steps are in application.properties

FEATURES
- Add / search / delete books (with number of copies)
- Add / delete members
- Issue a book (14 days) and return it
- Fine of Rs.5 per day for late return
- Sample books and members are added automatically on start

HOW TO RUN
1. Install JDK 17+ and Maven (check: java -version, mvn -version)
2. Open a terminal in this folder (where pom.xml is)
3. Run:   mvn spring-boot:run
   (first run needs internet: Maven downloads the libraries)
4. Open in browser: http://localhost:8080
5. Stop with Ctrl + C

OR use an IDE (IntelliJ / VS Code / Eclipse):
   Open this folder as a Maven project, then run LibraryApplication.java

NOTE: H2 is in-memory, so data resets each time you restart the app.

API ENDPOINTS
GET    /api/books?search=...      list / search books
POST   /api/books                 add book
PUT    /api/books/{id}            update book
DELETE /api/books/{id}            delete book
GET    /api/members               list members
POST   /api/members               add member
DELETE /api/members/{id}          delete member
GET    /api/loans                 list loans
POST   /api/loans/issue           issue a book  {"bookId":1,"memberId":1}
PUT    /api/loans/{id}/return     return a book (calculates fine)

NEW CONCEPTS (compared to a simple CRUD project)
- @ManyToOne relationships between Loan, Book and Member
- @Transactional (issue/return change two tables together)
- Business rules + custom BusinessException (no copies, already issued)
- LocalDate and ChronoUnit for due date and fine
- Derived queries: existsByBookIdAndMemberIdAndReturnDateIsNull
- Java record (IssueRequest) as request body
- CommandLineRunner to load sample data
