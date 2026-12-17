import { useEffect, useId, useState } from 'react';
import { api } from '../api.js';

export default function AuthorsSection({ isAdmin }) {
  const [authors, setAuthors] = useState([]);
  const [loading, setLoading] = useState(true);
  const [status, setStatus] = useState({ type: '', message: '' });

  const [name, setName] = useState('');
  const [age, setAge] = useState('');
  const [isSaving, setIsSaving] = useState(false);

  const tableCaptionId = useId();
  const formHeadingId = useId();
  const nameId = useId();
  const ageId = useId();

  async function loadAuthors() {
    setLoading(true);
    try {
      const data = await api.getAuthors();
      setAuthors(data);
    } catch (error) {
      setStatus({ type: 'error', message: error.message });
    } finally {
      setLoading(false);
    }
  }

  useEffect(() => {
    loadAuthors();
  }, []);

  async function handleCreateAuthor(event) {
    event.preventDefault();
    setStatus({ type: '', message: '' });
    setIsSaving(true);

    try {
      const created = await api.createAuthor(name.trim(), age);
      setStatus({ type: 'success', message: `Created author "${created.name}" (ID #${created.id}).` });
      setName('');
      setAge('');
      await loadAuthors();
    } catch (error) {
      setStatus({ type: 'error', message: error.message });
    } finally {
      setIsSaving(false);
    }
  }

  async function handleDeleteAuthor(id) {
    setStatus({ type: '', message: '' });
    try {
      await api.deleteAuthor(id);
      setStatus({ type: 'success', message: `Deleted author #${id}.` });
      await loadAuthors();
    } catch (error) {
      setStatus({ type: 'error', message: error.message });
    }
  }

  return (
    <div className="stack">
      <section className="card">
        <div className="section-header">
          <h2 id={tableCaptionId}>Authors Directory</h2>
          <span className="muted">{authors.length} total</span>
        </div>

        {status.message && (
          <p role="status" aria-live="polite" className={`banner ${status.type}`}>
            {status.message}
          </p>
        )}

        {loading ? (
          <p className="muted">Loading authors...</p>
        ) : authors.length === 0 ? (
          <p className="muted">No authors found yet.</p>
        ) : (
          <div tabIndex={0} role="region" aria-labelledby={tableCaptionId} className="table-wrapper">
            <table className="authors-table">
              <caption className="visually-hidden">Authors Directory</caption>
              <thead>
                <tr>
                  <th>ID</th>
                  <th>Name</th>
                  <th>Age</th>
                  <th>Actions</th>
                </tr>
              </thead>
              <tbody>
                {authors.map((author) => (
                  <tr key={author.id}>
                    <th>#{author.id}</th>
                    <td>{author.name}</td>
                    <td>{author.age ?? 'N/A'}</td>
                    <td className="actions-cell">
                      <button
                        type="button"
                        className="btn btn-danger btn-sm"
                        onClick={() => handleDeleteAuthor(author.id)}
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
      </section>

      <section className="card">
        <h2 id={formHeadingId}>Add Author</h2>
        {!isAdmin && (
          <p className="hint">Admin access is required to add or delete authors.</p>
        )}
        <form onSubmit={handleCreateAuthor} aria-labelledby={formHeadingId}>
          <div className="field">
            <label htmlFor={nameId}>
              Author Name <span aria-hidden="true">*</span>
            </label>
            <input
              id={nameId}
              name="name"
              type="text"
              autoComplete="name"
              value={name}
              onChange={(e) => setName(e.target.value)}
              required
            />
          </div>

          <div className="field">
            <label htmlFor={ageId}>
              Age (min 1) <span aria-hidden="true">*</span>
            </label>
            <input
              id={ageId}
              name="age"
              type="number"
              min={1}
              value={age}
              onChange={(e) => setAge(e.target.value)}
              required
            />
          </div>

          <button type="submit" className="btn btn-primary" disabled={isSaving}>
            {isSaving ? 'Adding...' : 'Add author'}
          </button>
        </form>
      </section>
    </div>
  );
}
