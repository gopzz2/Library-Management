// Frontend JavaScript: talks to the Java backend using fetch()
const messageBox = document.getElementById("message");
let books = [];
let members = [];

function showMessage(text, isError) {
  messageBox.textContent = text;
  messageBox.className = isError ? "err" : "ok";
}

// One helper for all API calls. Returns { ok, data }
async function api(url, method, body) {
  const options = { method: method || "GET", headers: { "Content-Type": "application/json" } };
  if (body) options.body = JSON.stringify(body);
  const response = await fetch(url, options);
  let data = null;
  if (response.status !== 204) {
    try { data = await response.json(); } catch (e) { data = null; }
  }
  return { ok: response.ok, data: data };
}

function addCell(row, text) {
  const cell = document.createElement("td");
  cell.textContent = text;
  row.appendChild(cell);
}

function addButton(row, label, cssClass, onClick) {
  const cell = document.createElement("td");
  const btn = document.createElement("button");
  btn.textContent = label;
  btn.className = cssClass;
  btn.onclick = onClick;
  cell.appendChild(btn);
  row.appendChild(cell);
}

// ---------- BOOKS ----------
async function loadBooks() {
  const search = document.getElementById("search").value.trim();
  const url = search ? "/api/books?search=" + encodeURIComponent(search) : "/api/books";
  const result = await api(url);
  books = result.data || [];

  const body = document.getElementById("bookBody");
  body.innerHTML = "";
  books.forEach(function (b) {
    const row = document.createElement("tr");
    addCell(row, b.id);
    addCell(row, b.title);
    addCell(row, b.author);
    addCell(row, b.category || "");
    addCell(row, b.availableCopies + " / " + b.totalCopies);
    addButton(row, "Delete", "red", function () { deleteBook(b.id); });
    body.appendChild(row);
  });
  fillDropdowns();
}

document.getElementById("bookForm").addEventListener("submit", async function (e) {
  e.preventDefault();
  const result = await api("/api/books", "POST", {
    title: document.getElementById("title").value,
    author: document.getElementById("author").value,
    category: document.getElementById("category").value,
    totalCopies: Number(document.getElementById("copies").value)
  });
  if (result.ok) {
    showMessage("Book added!", false);
    e.target.reset();
    loadBooks();
  } else {
    showMessage(result.data ? result.data.message : "Error", true);
  }
});

async function deleteBook(id) {
  if (!confirm("Delete this book?")) return;
  const result = await api("/api/books/" + id, "DELETE");
  if (result.ok) {
    showMessage("Book deleted.", false);
    loadBooks();
  } else {
    showMessage(result.data ? result.data.message : "Error", true);
  }
}

document.getElementById("search").addEventListener("input", loadBooks);

// ---------- MEMBERS ----------
async function loadMembers() {
  const result = await api("/api/members");
  members = result.data || [];

  const body = document.getElementById("memberBody");
  body.innerHTML = "";
  members.forEach(function (m) {
    const row = document.createElement("tr");
    addCell(row, m.id);
    addCell(row, m.name);
    addCell(row, m.email);
    addButton(row, "Delete", "red", function () { deleteMember(m.id); });
    body.appendChild(row);
  });
  fillDropdowns();
}

document.getElementById("memberForm").addEventListener("submit", async function (e) {
  e.preventDefault();
  const result = await api("/api/members", "POST", {
    name: document.getElementById("memberName").value,
    email: document.getElementById("memberEmail").value
  });
  if (result.ok) {
    showMessage("Member added!", false);
    e.target.reset();
    loadMembers();
  } else {
    showMessage(result.data ? result.data.message : "Error", true);
  }
});

async function deleteMember(id) {
  if (!confirm("Delete this member?")) return;
  const result = await api("/api/members/" + id, "DELETE");
  if (result.ok) {
    showMessage("Member deleted.", false);
    loadMembers();
  } else {
    showMessage(result.data ? result.data.message : "Error", true);
  }
}

// ---------- ISSUE and RETURN ----------
function fillDropdowns() {
  const bookSelect = document.getElementById("bookSelect");
  const memberSelect = document.getElementById("memberSelect");
  bookSelect.innerHTML = "";
  memberSelect.innerHTML = "";

  books.forEach(function (b) {
    const option = document.createElement("option");
    option.value = b.id;
    option.textContent = b.title + " (" + b.availableCopies + " available)";
    bookSelect.appendChild(option);
  });
  members.forEach(function (m) {
    const option = document.createElement("option");
    option.value = m.id;
    option.textContent = m.name;
    memberSelect.appendChild(option);
  });
}

document.getElementById("issueForm").addEventListener("submit", async function (e) {
  e.preventDefault();
  const bookId = Number(document.getElementById("bookSelect").value);
  const memberId = Number(document.getElementById("memberSelect").value);
  const result = await api("/api/loans/issue", "POST", { bookId: bookId, memberId: memberId });
  if (result.ok) {
    showMessage("Book issued! Due date: " + result.data.dueDate, false);
    loadBooks();
    loadLoans();
  } else {
    showMessage(result.data ? result.data.message : "Error", true);
  }
});

async function loadLoans() {
  const result = await api("/api/loans");
  const loans = result.data || [];

  const body = document.getElementById("loanBody");
  body.innerHTML = "";
  loans.forEach(function (l) {
    const row = document.createElement("tr");
    addCell(row, l.id);
    addCell(row, l.book.title);
    addCell(row, l.member.name);
    addCell(row, l.issueDate);
    addCell(row, l.dueDate);
    addCell(row, l.returnDate || "Not returned");
    addCell(row, "Rs." + l.fine);
    if (!l.returnDate) {
      addButton(row, "Return", "green", function () { returnBook(l.id); });
    } else {
      addCell(row, "");
    }
    body.appendChild(row);
  });
}

async function returnBook(id) {
  const result = await api("/api/loans/" + id + "/return", "PUT");
  if (result.ok) {
    const fine = result.data.fine;
    showMessage(fine > 0 ? "Returned. Fine: Rs." + fine : "Returned on time. No fine.", false);
    loadBooks();
    loadLoans();
  } else {
    showMessage(result.data ? result.data.message : "Error", true);
  }
}

// ---------- START ----------
async function start() {
  await loadBooks();
  await loadMembers();
  await loadLoans();
}
start();
