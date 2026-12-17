import { useEffect, useState } from 'react';
import { api } from './api.js';
import AuthForm from './components/AuthForm.jsx';
import BooksSection from './components/BooksSection.jsx';
import AuthorsSection from './components/AuthorsSection.jsx';

export default function App() {
  const [user, setUser] = useState(null);
  const [checkingAuth, setCheckingAuth] = useState(true);
  const [activeTab, setActiveTab] = useState('books');

  useEffect(() => {
    api
      .me()
      .then((userData) => setUser(userData))
      .catch(() => setUser(null))
      .finally(() => setCheckingAuth(false));
  }, []);

  const roles = Array.isArray(user?.roles) ? user.roles : [];
  const isAdmin = roles.includes('ROLE_ADMIN');

  function handleLoginSuccess(userData) {
    setUser(userData);
  }

  async function handleLogout() {
    try {
      await api.logout();
    } finally {
      setUser(null);
    }
  }

  return (
    <div className="app-shell">
      <header className="topbar">
        <div>
          <h1>Books &amp; Authors</h1>
        </div>

        {user && (
          <div className="user-bar">
            <span className="badge">
              {user.username} ({isAdmin ? 'ADMIN' : 'USER'})
            </span>
            <button type="button" className="btn btn-secondary" onClick={handleLogout}>
              Sign out
            </button>
          </div>
        )}
      </header>

      <main>
        {checkingAuth ? (
          <p className="muted">Checking session...</p>
        ) : !user ? (
          <AuthForm onLoginSuccess={handleLoginSuccess} />
        ) : (
          <>
            <nav className="nav-tabs" aria-label="Resource sections">
              <button
                type="button"
                className={activeTab === 'books' ? 'tab active' : 'tab'}
                onClick={() => setActiveTab('books')}
              >
                Books
              </button>
              <button
                type="button"
                className={activeTab === 'authors' ? 'tab active' : 'tab'}
                onClick={() => setActiveTab('authors')}
              >
                Authors
              </button>
            </nav>

            {activeTab === 'books' ? (
              <BooksSection isAdmin={isAdmin} />
            ) : (
              <AuthorsSection isAdmin={isAdmin} />
            )}
          </>
        )}
      </main>
    </div>
  );
}
