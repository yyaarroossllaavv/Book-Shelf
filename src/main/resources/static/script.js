function getQueryParam(param) {
    const urlParams = new URLSearchParams(window.location.search);
    return urlParams.get(param);
}

function handleRegisterPage() {
    const registerForm = document.getElementById('registerForm');
    if (!registerForm) return;

    registerForm.addEventListener('submit', async (e) => {
        e.preventDefault();
        const username = document.getElementById('username').value;
        const email = document.getElementById('email').value;
        const password = document.getElementById('password').value;
        const messageDiv = document.getElementById('registerMessage');

        try {
            const response = await fetch('http://localhost:8080/api/users/register', {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify({ username, email, password })
            });

            const data = await response.text();
            if (response.ok) {
                messageDiv.innerHTML = `<div class="alert alert-success">${data}</div>`;
            } else {
                messageDiv.innerHTML = `<div class="alert alert-danger">${data}</div>`;
            }
        } catch (error) {
            messageDiv.innerHTML = `<div class="alert alert-danger">Error: ${error.message}</div>`;
        }
    });
}

function handleLoginPage() {
    const loginForm = document.getElementById('loginForm');
    if (!loginForm) return;

    loginForm.addEventListener('submit', async (e) => {
        e.preventDefault();
        const username = document.getElementById('username').value;
        const password = document.getElementById('password').value;
        const messageDiv = document.getElementById('loginMessage');

        try {
            const response = await fetch('http://localhost:8080/api/users/login', {
                method: 'POST',
                headers: { 'Content-Type': 'application/json' },
                body: JSON.stringify({ username, password })
            });

            const data = await response.json();
            if (response.ok) {
                localStorage.setItem('jwtToken', data.token);
                messageDiv.innerHTML = `<div class="alert alert-success">${data.message}</div>`;
                window.location.href = '/books.html';
            } else {
                messageDiv.innerHTML = `<div class="alert alert-danger">${data.message}</div>`;
            }
        } catch (error) {
            messageDiv.innerHTML = `<div class="alert alert-danger">Error: ${error.message}</div>`;
        }
    });
}

function handleVerifyPage() {
    if (window.location.pathname !== '/verify.html') return;

    const token = getQueryParam('token');
    const messageDiv = document.getElementById('verifyMessage');

    if (!token) {
        messageDiv.innerHTML = `<div class="alert alert-danger">No verification token provided</div>`;
        return;
    }

    fetch(`http://localhost:8080/api/users/verify?token=${token}`)
        .then(response => response.text())
        .then(data => {
            if (response.ok) {
                messageDiv.innerHTML = `<div class="alert alert-success">${data}</div>`;
            } else {
                messageDiv.innerHTML = `<div class="alert alert-danger">${data}</div>`;
            }
        })
        .catch(error => {
            messageDiv.innerHTML = `<div class="alert alert-danger">Error: ${error.message}</div>`;
        });
}

function handleAddBookPage() {
    const addBookForm = document.getElementById('addBookForm');
    if (!addBookForm) return;

    addBookForm.addEventListener('submit', async (e) => {
        e.preventDefault();
        const title = document.getElementById('title').value;
        const author = document.getElementById('author').value;
        const description = document.getElementById('description').value;
        const file = document.getElementById('file').files[0];
        const messageDiv = document.getElementById('bookMessage');
        const token = localStorage.getItem('jwtToken');

        if (!token) {
            messageDiv.innerHTML = `<div class="alert alert-danger">Please login first</div>`;
            window.location.href = '/login.html';
            return;
        }

        if (!file) {
            messageDiv.innerHTML = `<div class="alert alert-danger">Please select a PDF file</div>`;
            return;
        }

        const formData = new FormData();
        // Добавляем JSON-объект book с правильным Content-Type
        formData.append('book', new Blob([JSON.stringify({ title, author, description })], { type: 'application/json' }));
        formData.append('file', file);

        try {
            const response = await fetch('http://localhost:8080/api/books', {
                method: 'POST',
                headers: {
                    'Authorization': `Bearer ${token}`
                    // НЕ добавляйте Content-Type, FormData автоматически устанавливает multipart/form-data
                },
                body: formData
            });

            if (response.ok) {
                const data = await response.json();
                messageDiv.innerHTML = `<div class="alert alert-success">Book added, processing...</div>`;
                setTimeout(() => window.location.href = '/books.html', 1000);
            } else {
                const error = await response.text();
                messageDiv.innerHTML = `<div class="alert alert-danger">Error: ${error}</div>`;
            }
        } catch (error) {
            messageDiv.innerHTML = `<div class="alert alert-danger">Error: ${error.message}</div>`;
        }
    });
}

function handleBooksPage() {
    if (window.location.pathname !== '/books.html') return;

    const token = localStorage.getItem('jwtToken');
    const booksTable = document.getElementById('booksTable');

    if (!token) {
        booksTable.innerHTML = `<tr><td colspan="5" class="text-center">Please <a href="/login.html">login</a> to view your books</td></tr>`;
        return;
    }

    fetch('http://localhost:8080/api/books', {
        headers: { 'Authorization': `Bearer ${token}` }
    })
        .then(response => {
            if (response.ok) return response.json();
            throw new Error('Failed to load books');
        })
        .then(books => {
            if (books.length === 0) {
                booksTable.innerHTML = `<tr><td colspan="5" class="text-center">No books found</td></tr>`;
                return;
            }
            booksTable.innerHTML = books.map(book => `
                <tr>
                    <td>${book.title}</td>
                    <td>${book.author}</td>
                    <td>${book.description || 'No description'}</td>
                    <td>${new Date(book.uploadDate).toLocaleString()}</td>
                    <td>${book.converted ? `<a href="/read-book.html?bookId=${book.id}" class="btn btn-sm btn-primary">Read</a>` : 'Processing'} <a href="/request-access.html?bookId=${book.id}" class="btn btn-sm btn-secondary">Request Access</a></td>
                </tr>
            `).join('');
        })
        .catch(error => {
            booksTable.innerHTML = `<tr><td colspan="5" class="text-center">Error: ${error.message}</td></tr>`;
        });
}

// function handleReadBookPage() {
//     if (window.location.pathname !== '/read-book.html') return;
//
//     const token = localStorage.getItem('jwtToken');
//     const bookId = getQueryParam('bookId');
//     const bookContent = document.getElementById('bookContent');
//     const bookTitle = document.getElementById('bookTitle');
//     const prevPageBtn = document.getElementById('prevPage');
//     const nextPageBtn = document.getElementById('nextPage');
//     const pageInfo = document.getElementById('pageInfo');
//     const addBookmarkBtn = document.getElementById('addBookmark');
//     const bookmarkNote = document.getElementById('bookmarkNote');
//     const bookmarksList = document.getElementById('bookmarksList');
//     let currentPage = 1;
//     let totalPages = 1;
//
//     if (!token || !bookId) {
//         bookContent.innerHTML = `<div class="alert alert-danger">Please <a href="/login.html">login</a> and select a book</div>`;
//         return;
//     }
//
//     // Инициализация загрузки страницы
//     loadPage(currentPage);
//
//     // Получить информацию о книге
//     fetch(`http://localhost:8080/api/books`, {
//         headers: { 'Authorization': `Bearer ${token}` }
//     })
//         .then(response => response.json())
//         .then(books => {
//             const book = books.find(b => b.id == bookId);
//             if (book) {
//                 bookTitle.textContent = book.title;
//             }
//         });
//
//     // Получить прогресс чтения
//     fetch(`http://localhost:8080/api/reading-progress/${bookId}`, {
//         headers: { 'Authorization': `Bearer ${token}` }
//     })
//         .then(response => response.json())
//         .then(progress => {
//             if (progress && progress.currentPage) {
//                 currentPage = progress.currentPage;
//                 loadPage(currentPage); // Обновляем страницу при наличии прогресса
//             }
//         })
//         .catch(error => {
//             console.error('Error loading progress:', error);
//             // Продолжаем с текущей страницей, если прогресс не загрузился
//         });
//
//     // Получить закладки
//     function loadBookmarks() {
//         fetch(`http://localhost:8080/api/bookmarks/${bookId}`, {
//             headers: { 'Authorization': `Bearer ${token}` }
//         })
//             .then(response => response.json())
//             .then(bookmarks => {
//                 bookmarksList.innerHTML = bookmarks.length === 0 ? 'No bookmarks' : bookmarks.map(b => `
//                     <div class="card mb-2">
//                         <div class="card-body">
//                             <p>Page ${b.pageNumber}${b.note ? `: ${b.note}` : ''}</p>
//                             <button class="btn btn-sm btn-primary go-to-bookmark" data-page="${b.pageNumber}">Go to Page</button>
//                         </div>
//                     </div>
//                 `).join('');
//                 document.querySelectorAll('.go-to-bookmark').forEach(btn => {
//                     btn.addEventListener('click', () => {
//                         currentPage = parseInt(btn.dataset.page);
//                         loadPage(currentPage);
//                     });
//                 });
//             })
//             .catch(error => {
//                 console.error('Error loading bookmarks:', error);
//                 bookmarksList.innerHTML = 'Error loading bookmarks';
//             });
//     }
//     loadBookmarks();
//
//     function loadPage(page) {
//         fetch(`http://localhost:8080/api/books/${bookId}/read?page=${page}`, {
//             headers: { 'Authorization': `Bearer ${token}` }
//         })
//             .then(response => {
//                 if (!response.ok) {
//                     throw new Error(`Failed to load page: ${response.status}`);
//                 }
//                 return response.text();
//             })
//             .then(content => {
//                 // Парсим полный HTML, если сервер возвращает <div class="page">
//                 const parser = new DOMParser();
//                 const doc = parser.parseFromString(content, 'text/html');
//                 const pages = doc.getElementsByClassName('page');
//                 if (pages.length > 0) {
//                     bookContent.innerHTML = content; // Загружаем весь контент
//                     totalPages = pages.length;
//                     showPage(page); // Показываем текущую страницу
//                 } else {
//                     bookContent.innerHTML = `<div class="page active">${content}</div>`;
//                     totalPages = 1; // Если нет страниц, считаем как одну
//                     showPage(1);
//                 }
//                 updatePageInfo();
//             })
//             .catch(error => {
//                 console.error('Error loading page:', error);
//                 bookContent.innerHTML = `<div class="alert alert-danger">Error: ${error.message}</div>`;
//             });
//     }
//
//     function showPage(page) {
//         const pages = document.getElementsByClassName('page');
//         for (let i = 0; i < pages.length; i++) {
//             pages[i].classList.remove('active');
//         }
//         if (page >= 1 && page <= totalPages) {
//             pages[page - 1].classList.add('active');
//             currentPage = page;
//             updatePageInfo();
//             prevPageBtn.disabled = page === 1;
//             nextPageBtn.disabled = page === totalPages;
//
//             // Сохранить прогресс
//             fetch(`http://localhost:8080/api/reading-progress/${bookId}`, {
//                 method: 'POST',
//                 headers: {
//                     'Authorization': `Bearer ${token}`,
//                     'Content-Type': 'application/json'
//                 },
//                 body: JSON.stringify({ currentPage: page })
//             }).catch(error => console.error('Error saving progress:', error));
//         }
//     }
//
//     function updatePageInfo() {
//         pageInfo.textContent = `Page ${currentPage} of ${totalPages}`;
//     }
//
//     prevPageBtn.addEventListener('click', () => {
//         if (currentPage > 1) {
//             currentPage--;
//             loadPage(currentPage);
//         }
//     });
//
//     nextPageBtn.addEventListener('click', () => {
//         if (currentPage < totalPages) {
//             currentPage++;
//             loadPage(currentPage);
//         }
//     });
//
//     addBookmarkBtn.addEventListener('click', async () => {
//         const note = bookmarkNote.value;
//         try {
//             const response = await fetch(`http://localhost:8080/api/bookmarks/${bookId}?pageNumber=${currentPage}${note ? `&note=${encodeURIComponent(note)}` : ''}`, {
//                 method: 'POST',
//                 headers: { 'Authorization': `Bearer ${token}` }
//             });
//             if (response.ok) {
//                 bookmarkNote.value = '';
//                 loadBookmarks();
//             } else {
//                 alert('Failed to add bookmark');
//             }
//         } catch (error) {
//             alert(`Error: ${error.message}`);
//         }
//     });
// }

function handleReadBookPage() {
    if (window.location.pathname !== '/read-book.html') return;

    const token = localStorage.getItem('jwtToken');
    const bookId = getQueryParam('bookId');
    const bookContent = document.getElementById('bookContent');
    const bookTitle = document.getElementById('bookTitle');
    const prevPageBtn = document.getElementById('prevPage');
    const nextPageBtn = document.getElementById('nextPage');
    const pageInfo = document.getElementById('pageInfo');
    const addBookmarkBtn = document.getElementById('addBookmark');
    const bookmarkNote = document.getElementById('bookmarkNote');
    const bookmarksList = document.getElementById('bookmarksList');
    let currentPage = 1;
    let totalPages = 1;

    if (!token || !bookId) {
        bookContent.innerHTML = `<div class="alert alert-danger">Please <a href="/login.html">login</a> and select a book</div>`;
        return;
    }

    // Загружаем полный HTML
    fetch(`http://localhost:8080/api/books/${bookId}/read?page=0`, {
        method: 'GET',
        headers: { 'Authorization': `Bearer ${token}` }
    })
        .then(response => {
            if (!response.ok) {
                throw new Error(`Failed to load book: ${response.status}`);
            }
            return response.text();
        })
        .then(fullContent => {
            console.log('Full content loaded, length:', fullContent.length);
            bookContent.innerHTML = fullContent; // Вставляем весь HTML
            const pages = document.getElementsByClassName('page');
            totalPages = pages.length;
            console.log('Total pages detected:', totalPages);
            showPage(currentPage);
            updatePageInfo();
        })
        .catch(error => {
            console.error('Error loading book:', error);
            bookContent.innerHTML = `<div class="alert alert-danger">Error: ${error.message}</div>`;
        });

    // Получить информацию о книге
    fetch(`http://localhost:8080/api/books`, {
        headers: { 'Authorization': `Bearer ${token}` }
    })
        .then(response => response.json())
        .then(books => {
            const book = books.find(b => b.id == bookId);
            if (book) {
                bookTitle.textContent = book.title;
            }
        });

    // Получить прогресс чтения
    fetch(`http://localhost:8080/api/reading-progress/${bookId}`, {
        headers: { 'Authorization': `Bearer ${token}` }
    })
        .then(response => response.json())
        .then(progress => {
            if (progress && progress.currentPage) {
                currentPage = progress.currentPage;
                showPage(currentPage);
            }
        })
        .catch(error => {
            console.error('Error loading progress:', error);
        });

    // Получить закладки
    function loadBookmarks() {
        fetch(`http://localhost:8080/api/bookmarks/${bookId}`, {
            headers: { 'Authorization': `Bearer ${token}` }
        })
            .then(response => response.json())
            .then(bookmarks => {
                bookmarksList.innerHTML = bookmarks.length === 0 ? 'No bookmarks' : bookmarks.map(b => `
                    <div class="card mb-2">
                        <div class="card-body">
                            <p>Page ${b.pageNumber}${b.note ? `: ${b.note}` : ''}</p>
                            <button class="btn btn-sm btn-primary go-to-bookmark" data-page="${b.pageNumber}">Go to Page</button>
                        </div>
                    </div>
                `).join('');
                document.querySelectorAll('.go-to-bookmark').forEach(btn => {
                    btn.addEventListener('click', () => {
                        currentPage = parseInt(btn.dataset.page);
                        showPage(currentPage);
                    });
                });
            })
            .catch(error => {
                console.error('Error loading bookmarks:', error);
                bookmarksList.innerHTML = 'Error loading bookmarks';
            });
    }
    loadBookmarks();

    function showPage(page) {
        const pages = document.getElementsByClassName('page');
        for (let i = 0; i < pages.length; i++) {
            pages[i].classList.remove('active');
        }
        if (page >= 1 && page <= totalPages) {
            pages[page - 1].classList.add('active');
            currentPage = page;
            updatePageInfo();
            prevPageBtn.disabled = page === 1;
            nextPageBtn.disabled = page === totalPages;

            // Сохранить прогресс
            fetch(`http://localhost:8080/api/reading-progress/${bookId}`, {
                method: 'POST',
                headers: {
                    'Authorization': `Bearer ${token}`,
                    'Content-Type': 'application/json'
                },
                body: JSON.stringify({ currentPage: page })
            }).catch(error => console.error('Error saving progress:', error));
        }
    }

    function updatePageInfo() {
        pageInfo.textContent = `Page ${currentPage} of ${totalPages}`;
    }

    prevPageBtn.addEventListener('click', () => {
        if (currentPage > 1) {
            currentPage--;
            showPage(currentPage);
        }
    });

    nextPageBtn.addEventListener('click', () => {
        if (currentPage < totalPages) {
            currentPage++;
            showPage(currentPage);
        }
    });

    addBookmarkBtn.addEventListener('click', async () => {
        const note = bookmarkNote.value;
        try {
            const response = await fetch(`http://localhost:8080/api/bookmarks/${bookId}?pageNumber=${currentPage}${note ? `&note=${encodeURIComponent(note)}` : ''}`, {
                method: 'POST',
                headers: { 'Authorization': `Bearer ${token}` }
            });
            if (response.ok) {
                bookmarkNote.value = '';
                loadBookmarks();
            } else {
                alert('Failed to add bookmark');
            }
        } catch (error) {
            alert(`Error: ${error.message}`);
        }
    });
}

function handleAddBookshelfPage() {
    const addBookshelfForm = document.getElementById('addBookshelfForm');
    if (!addBookshelfForm) return;

    addBookshelfForm.addEventListener('submit', async (e) => {
        e.preventDefault();
        const name = document.getElementById('name').value;
        const messageDiv = document.getElementById('bookshelfMessage');
        const token = localStorage.getItem('jwtToken');

        if (!token) {
            messageDiv.innerHTML = `<div class="alert alert-danger">Please login first</div>`;
            window.location.href = '/login.html';
            return;
        }

        try {
            const response = await fetch('http://localhost:8080/api/bookshelves', {
                method: 'POST',
                headers: {
                    'Content-Type': 'application/json',
                    'Authorization': `Bearer ${token}`
                },
                body: JSON.stringify({ name })
            });

            const data = await response.json();
            if (response.ok) {
                messageDiv.innerHTML = `<div class="alert alert-success">Bookshelf created successfully</div>`;
                setTimeout(() => window.location.href = '/bookshelves.html', 1000);
            } else {
                messageDiv.innerHTML = `<div class="alert alert-danger">Error: ${data.message || 'Failed to create bookshelf'}</div>`;
            }
        } catch (error) {
            messageDiv.innerHTML = `<div class="alert alert-danger">Error: ${error.message}</div>`;
        }
    });
}

function handleBookshelvesPage() {
    if (window.location.pathname !== '/bookshelves.html') return;

    const token = localStorage.getItem('jwtToken');
    const bookshelvesList = document.getElementById('bookshelvesList');

    if (!token) {
        bookshelvesList.innerHTML = `<div class="alert alert-danger text-center">Please <a href="/login.html">login</a> to view your bookshelves</div>`;
        return;
    }

    fetch('http://localhost:8080/api/bookshelves', {
        headers: { 'Authorization': `Bearer ${token}` }
    })
        .then(response => {
            if (response.ok) return response.json();
            throw new Error('Failed to load bookshelves');
        })
        .then(bookshelves => {
            if (bookshelves.length === 0) {
                bookshelvesList.innerHTML = `<div class="alert alert-info text-center">No bookshelves found</div>`;
                return;
            }
            bookshelvesList.innerHTML = bookshelves.map(shelf => `
                <div class="card mb-3">
                    <div class="card-body">
                        <h5 class="card-title">${shelf.name}</h5>
                        <p class="card-text">Books: ${shelf.bookshelfBooks.length === 0 ? 'No books' : shelf.bookshelfBooks.map(bb => bb.book.title).join(', ')}</p>
                        <form class="add-book-to-shelf" data-shelf-id="${shelf.id}">
                            <select class="form-select d-inline w-auto" name="bookId">
                                <option value="">Select a book</option>
                            </select>
                            <button type="submit" class="btn btn-primary btn-sm ms-2">Add Book</button>
                        </form>
                        <button class="btn btn-danger btn-sm mt-2 delete-shelf" data-shelf-id="${shelf.id}">Delete Bookshelf</button>
                    </div>
                </div>
            `).join('');

            document.querySelectorAll('.add-book-to-shelf').forEach(form => {
                const shelfId = form.dataset.shelfId;
                const select = form.querySelector('select');
                fetch('http://localhost:8080/api/books', {
                    headers: { 'Authorization': `Bearer ${token}` }
                })
                    .then(response => response.json())
                    .then(books => {
                        select.innerHTML += books.map(book => `
                            <option value="${book.id}">${book.title}</option>
                        `).join('');
                    });
            });

            document.querySelectorAll('.add-book-to-shelf').forEach(form => {
                form.addEventListener('submit', async (e) => {
                    e.preventDefault();
                    const shelfId = form.dataset.shelfId;
                    const bookId = form.querySelector('select').value;
                    if (!bookId) return;

                    try {
                        const response = await fetch(`http://localhost:8080/api/bookshelves/${shelfId}/books/${bookId}`, {
                            method: 'POST',
                            headers: { 'Authorization': `Bearer ${token}` }
                        });
                        if (response.ok) {
                            window.location.reload();
                        } else {
                            alert('Failed to add book to bookshelf');
                        }
                    } catch (error) {
                        alert(`Error: ${error.message}`);
                    }
                });
            });

            document.querySelectorAll('.delete-shelf').forEach(btn => {
                btn.addEventListener('click', async () => {
                    const shelfId = btn.dataset.shelfId;
                    if (confirm('Are you sure you want to delete this bookshelf?')) {
                        try {
                            const response = await fetch(`http://localhost:8080/api/bookshelves/${shelfId}`, {
                                method: 'DELETE',
                                headers: { 'Authorization': `Bearer ${token}` }
                            });
                            if (response.ok) {
                                window.location.reload();
                            } else {
                                alert('Failed to delete bookshelf');
                            }
                        } catch (error) {
                            alert(`Error: ${error.message}`);
                        }
                    }
                });
            });
        })
        .catch(error => {
            bookshelvesList.innerHTML = `<div class="alert alert-danger text-center">Error: ${error.message}</div>`;
        });
}

function handleRequestAccessPage() {
    if (window.location.pathname !== '/request-access.html') return;

    const token = localStorage.getItem('jwtToken');
    const bookId = getQueryParam('bookId');
    const requestAccessForm = document.getElementById('requestAccessForm');
    const requestMessage = document.getElementById('requestMessage');

    if (!token || !bookId) {
        requestMessage.innerHTML = `<div class="alert alert-danger">Please <a href="/login.html">login</a> and select a book</div>`;
        return;
    }

    requestAccessForm.addEventListener('submit', async (e) => {
        e.preventDefault();
        const comment = document.getElementById('comment').value;

        try {
            const response = await fetch(`http://localhost:8080/api/book-access-requests/${bookId}`, {
                method: 'POST',
                headers: {
                    'Authorization': `Bearer ${token}`,
                    'Content-Type': 'application/json'
                },
                body: JSON.stringify({ comment })
            });

            const data = await response.json();
            if (response.ok) {
                requestMessage.innerHTML = `<div class="alert alert-success">Request sent successfully</div>`;
                setTimeout(() => window.location.href = '/books.html', 1000);
            } else {
                requestMessage.innerHTML = `<div class="alert alert-danger">Error: ${data.message || 'Failed to send request'}</div>`;
            }
        } catch (error) {
            requestMessage.innerHTML = `<div class="alert alert-danger">Error: ${error.message}</div>`;
        }
    });
}

function handleTestPage() {
    const testButton = document.getElementById('testButton');
    if (!testButton) return;

    testButton.addEventListener('click', async () => {
        const token = localStorage.getItem('jwtToken');
        const messageDiv = document.getElementById('testMessage');

        if (!token) {
            messageDiv.innerHTML = `<div class="alert alert-danger">Access denied: Please login first</div>`;
            return;
        }

        try {
            const response = await fetch('http://localhost:8080/api/test', {
                method: 'GET',
                headers: {
                    'Authorization': `Bearer ${token}`,
                    'Content-Type': 'application/json'
                }
            });

            const data = await response.text();
            if (response.ok) {
                messageDiv.innerHTML = `<div class="alert alert-success">Access granted: ${data}</div>`;
            } else if (response.status === 401) {
                messageDiv.innerHTML = `<div class="alert alert-danger">Access denied: Invalid or expired token</div>`;
            } else if (response.status === 403) {
                messageDiv.innerHTML = `<div class="alert alert-danger">Access denied: Insufficient permissions</div>`;
            } else {
                messageDiv.innerHTML = `<div class="alert alert-danger">Error: ${data}</div>`;
            }
        } catch (error) {
            messageDiv.innerHTML = `<div class="alert alert-danger">Error: ${error.message}</div>`;
        }
    });
}

function handleLogout() {
    const logoutButton = document.getElementById('logoutButton');
    if (!logoutButton) return;

    logoutButton.addEventListener('click', () => {
        localStorage.removeItem('jwtToken');
        document.getElementById('testMessage').innerHTML = `<div class="alert alert-info">Logged out successfully</div>`;
        setTimeout(() => {
            window.location.href = '/login.html';
        }, 1000);
    });
}

// Инициализация обработчиков
handleRegisterPage();
handleLoginPage();
handleVerifyPage();
handleAddBookPage();
handleBooksPage();
handleReadBookPage();
handleAddBookshelfPage();
handleBookshelvesPage();
handleRequestAccessPage();
handleTestPage();
handleLogout();