package com.lcube.library.controller;

import jakarta.validation.constraints.NotNull;

// A record = a short way to write a simple data class (Java 16+)
public record IssueRequest(
        @NotNull(message = "Please select a book") Long bookId,
        @NotNull(message = "Please select a member") Long memberId) {
}
