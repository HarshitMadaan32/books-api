import { useEffect, useId, useState } from 'react';
import { api } from '../api.js';

export default function BooksSection({ isAdmin }) {
  const [booksPage, setBooksPage] = useState({ content: [], totalPages: 0, number: 0, totalElements: 0 });
  const [authors, setAuthors] = useState([]);
  const [page, setPage] = useState(0);
  const [loading, setLoading] = useState(true);
  const [status, setStatus] = useState({ type: '', message: '' });

  const [isbn, setIsbn] = useState('');
  const [title, setTitle] = useState('');
  const [authorId, setAuthorId] = useState('');
  const [isSaving, setIsSaving] = useState(false);

  const tableCaptionId = useId();
  const formHeadingId = useId();
  const isbnId = useId();
  const titleId = useId();
  const authorSelectId = useId();

  async function loadData(targetPage = page) {
    setLoading(true);
    try {
      const [booksData, authorsData] = await Promise.all([
        api.getBooks(targetPage, 5),
        api.getAuthors(),
      ]);
      setBooksPage(booksData);
      setAuthors(authorsData);
    } catch (error) {
      setStatus({ type: 'error', message: error.message });
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => {
    loadData(page);
  }, [page]);

  async function handleSaveBook(event) {
    event.preventDefault();
    setStatus({ type: '', message: '' });
    setIsSaving(true);

    try {
      await api.saveBook(isbn.trim(), title.trim(), authorId);
      setStatus({ type: 'success', message: `Saved book "${title.trim()}" (ISBN ${isbn.trim()}).` });
      setIsbn('');
      setTitle('');
      setAuthorId('');
      await loadData(page);
    } catch (error) {
      setStatus({ type: 'error', message: error.message });
    } finally {
      setIsSaving(false);
    }
  }

  async function handleDeleteBook(targetIsbn) {
    setStatus({ type: '', message: '' });
    try {
      await api.deleteBook(targetIsbn);
      setStatus({ type: 'success', message: `Deleted book ${targetIsbn}.` });
      await loadData(page);
    } catch (error) {
      setStatus({ type: 'error', message: error.message });
    }
  }

  function handleSelectForEdit(book) {
    setIsbn(book.isbn);
    setTitle(book.title);
    setAuthorId(book.author?.id ? String(book.author.id) : '');
    setStatus({ type: '', message: '' });
  }

  return (
    <div className="stack">
      <section className="card">
        <div className="section-header">
          <h2 id={tableCaptionId}>Books Catalog</h2>
          <span className="muted">{booksPage.totalElements} total</span>
        </div>

        {status.message && (
          <p role="status" aria-live="polite" className={`banner ${status.type}`}>
            {status.message}
          </p>
        )}

        {loading ? (
          <p className="muted">Loading books...</p>
        ) : booksPage.content.length === 0 ? (
          <p className="muted">No books found in the database yet.</p>
        ) : (
          <div tabIndex={0} role="region" aria-labelledby={tableCaptionId} className="table-wrapper">
            <table className="books-table">
              <caption className="visually-hidden">Books Catalog</caption>
              <thead>
                <tr>
                  <th>ISBN</th>
                  <th>Title</th>
                  <th>Author</th>
                  <th>Actions</th>
                </tr>
              </thead>
              <tbody>
                {booksPage.content.map((book) => (
                  <tr key={book.isbn}>
                    <th>{book.isbn}</th>
                    <td>{book.title}</td>
                    <td>{book.author ? `${book.author.name} (#${book.author.id})` : 'Unassigned'}</td>
                    <td className="actions-cell">
                      <button
                        type="button"
                        className="btn btn-secondary btn-sm"
                        onClick={() => handleSelectForEdit(book)}
                        disabled={!isAdmin}
                      >
                        Edit
                      </button>
                      <button
                        type="button"
                        className="btn btn-danger btn-sm"
                        onClick={() => handleDeleteBook(book.isbn)}
                        disabled={!isAdmin}
                      >
                        Delete
                      </button>
                    </td>
                  </tr>
                ))}
              </tbody>
            </table>
          </div>
        )}

        <div className="pagination">
          <button
            type="button"
            className="btn btn-secondary"
            disabled={page === 0}
            onClick={() => setPage((p) => Math.max(0, p - 1))}
          >
            Previous
          </button>
          <span className="muted">
            Page {booksPage.totalPages === 0 ? 0 : booksPage.number + 1} of {booksPage.totalPages}
          </span>
          <button
            type="button"
            className="btn btn-secondary"
            disabled={page + 1 >= booksPage.totalPages}
            onClick={() => setPage((p) => p + 1)}
          >
            Next
          </button>
        </div>
      </section>

      <section className="card">
        <h2 id={formHeadingId}>Add or Update Book</h2>
        {!isAdmin && (
          <p className="hint">Admin access is required to save or delete books.</p>
        )}
        <form onSubmit={handleSaveBook} aria-labelledby={formHeadingId}>
          <div className="field">
            <label htmlFor={isbnId}>
              ISBN (1–13 chars) <span aria-hidden="true">*</span>
            </label>
            <input
              id={isbnId}
              name="isbn"
              type="text"
              maxLength={13}
              value={isbn}
              onChange={(e) => setIsbn(e.target.value)}
              autoCorrect="off"
              spellCheck={false}
              required
            />
          </div>

          <div className="field">
            <label htmlFor={titleId}>
              Book Title <span aria-hidden="true">*</span>
            </label>
            <input
              id={titleId}
              name="title"
              type="text"
              value={title}
              onChange={(e) => setTitle(e.target.value)}
              required
            />
          </div>

          <div className="field">
            <label htmlFor={authorSelectId}>Author (optional)</label>
            <select
              id={authorSelectId}
              name="authorId"
              value={authorId}
              onChange={(e) => setAuthorId(e.target.value)}
            >
              <option value="">-- No author assigned --</option>
              {authors.map((author) => (
                <option key={author.id} value={author.id}>
                  {author.name} (Age {author.age ?? 'N/A'})
                </option>
              ))}
            </select>
          </div>

          <button type="submit" className="btn btn-primary" disabled={isSaving}>
            {isSaving ? 'Saving...' : 'Save book'}
          </button>
        </form>
      </section>
    </div>
  );
}
