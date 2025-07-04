function getQueryParam(param) {
    const urlParams = new URLSearchParams(window.location.search);
    return urlParams.get(param);
}

document.getElementById('registerForm')?.addEventListener('submit', async (e) => {
    e.preventDefault();
    const username = document.getElementById('username').value;
    const email = document.getElementById('email').value;
    const password = document.getElementById('password').value;
    const recaptchaToken = grecaptcha.getResponse();
    const messageDiv = document.getElementById('registerMessage');

    try {
        const response = await fetch('http://localhost:8080/api/users/register', {
            method: 'POST',
            headers: { 'Content-Type': 'application/json' },
            body: JSON.stringify({ username, email, password, recaptchaToken })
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

document.getElementById('loginForm')?.addEventListener('submit', async (e) => {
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
            window.location.href = '/test.html';
        } else {
            messageDiv.innerHTML = `<div class="alert alert-danger">${data.message}</div>`;
        }
    } catch (error) {
        messageDiv.innerHTML = `<div class="alert alert-danger">Error: ${error.message}</div>`;
    }
});

if (window.location.pathname === '/verify.html') {
    const token = getQueryParam('token');
    const messageDiv = document.getElementById('verifyMessage');

    if (token) {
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
    } else {
        messageDiv.innerHTML = `<div class="alert alert-danger">No verification token provided</div>`;
    }
}

document.getElementById('testButton')?.addEventListener('click', async () => {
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

document.getElementById('logoutButton')?.addEventListener('click', () => {
    localStorage.removeItem('jwtToken');
    document.getElementById('testMessage').innerHTML = `<div class="alert alert-info">Logged out successfully</div>`;
    setTimeout(() => {
        window.location.href = '/login.html';
    }, 1000);
});