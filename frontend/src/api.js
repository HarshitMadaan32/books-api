const API_BASE_URL = import.meta.env.VITE_API_URL || 'http://localhost:8080';

async function request(path, options = {}) {
  const headers = {
    'Content-Type': 'application/json',
    ...options.headers,
  };

  const response = await fetch(`${API_BASE_URL}${path}`, {
    ...options,
    credentials: 'include',
    headers,
  });

  if (response.status === 204) {
    return null;
  }

  const text = await response.text();
  let data = null;
  if (text) {
    try {
      data = JSON.parse(text);
    } catch {
      data = text;
    }
  }

  if (!response.ok) {
    if (response.status === 401) {
      throw new Error('Unauthorized (401): Invalid credentials or expired session.');
    }
    if (response.status === 403) {
      throw new Error('Forbidden (403): ADMIN role is required to create, edit, or delete records.');
    }
    if (data && typeof data === 'object' && !data.message && !data.error) {
      const messages = Object.entries(data)
        .map(([field, msg]) => `${field}: ${msg}`)
        .join(' | ');
      throw new Error(messages || `Request failed (${response.status})`);
    }
    const detail = data?.message || data?.error || (typeof data === 'string' ? data : '');
    throw new Error(detail || `Request failed (${response.status})`);
  }

  return data;
}

export const api = {
  register: (username, password) =>
    request('/api/v1/auth/register', {
      method: 'POST',
      body: JSON.stringify({ username, password }),
    }),

  login: (username, password) =>
    request('/api/v1/auth/login', {
      method: 'POST',
      body: JSON.stringify({ username, password }),
    }),

  me: () => request('/api/v1/auth/me'),

  logout: () =>
    request('/api/v1/auth/logout', {
      method: 'POST',
    }),

  getBooks: (page = 0, size = 5) => request(`/books?page=${page}&size=${size}`),

  saveBook: (isbn, title, authorId) =>
    request(`/books/${encodeURIComponent(isbn)}`, {
      method: 'PUT',
      body: JSON.stringify({
        isbn,
        title,
        author: authorId ? { id: Number(authorId) } : null,
      }),
    }),

  deleteBook: (isbn) =>
    request(`/books/${encodeURIComponent(isbn)}`, {
      method: 'DELETE',
    }),

  getAuthors: () => request('/authors'),

  createAuthor: (name, age) =>
    request('/authors', {
      method: 'POST',
      body: JSON.stringify({ name, age: Number(age) }),
    }),

  deleteAuthor: (id) =>
    request(`/authors/${id}`, {
      method: 'DELETE',
    }),
};
