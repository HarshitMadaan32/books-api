import { useId, useState } from 'react';
import { api } from '../api.js';

export default function AuthForm({ onLoginSuccess }) {
  const [mode, setMode] = useState('login');
  const [username, setUsername] = useState('');
  const [password, setPassword] = useState('');
  const [showPassword, setShowPassword] = useState(false);
  const [status, setStatus] = useState({ type: '', message: '' });
  const [isSubmitting, setIsSubmitting] = useState(false);

  const headingId = useId();
  const usernameId = useId();
  const passwordId = useId();

  const isLogin = mode === 'login';

  async function handleSubmit(event) {
    event.preventDefault();
    setStatus({ type: '', message: '' });
    setIsSubmitting(true);

    try {
      if (isLogin) {
        const user = await api.login(username.trim(), password);
        onLoginSuccess(user);
      } else {
        await api.register(username.trim(), password);
        setStatus({
          type: 'success',
          message: 'Account created with role USER. You can sign in now.',
        });
        setMode('login');
        setPassword('');
      }
    } catch (error) {
      setStatus({ type: 'error', message: error.message });
    } finally {
      setIsSubmitting(false);
    }
  }

  return (
    <section className="card auth-card">
      <div className="mode-tabs" role="tablist" aria-label="Authentication mode">
        <button
          type="button"
          role="tab"
          aria-selected={isLogin}
          className={isLogin ? 'tab active' : 'tab'}
          onClick={() => {
            setMode('login');
            setStatus({ type: '', message: '' });
          }}
        >
          Sign in
        </button>
        <button
          type="button"
          role="tab"
          aria-selected={!isLogin}
          className={!isLogin ? 'tab active' : 'tab'}
          onClick={() => {
            setMode('register');
            setStatus({ type: '', message: '' });
          }}
        >
          Register
        </button>
      </div>

      <h2 id={headingId}>{isLogin ? 'Sign in to your account' : 'Create a USER account'}</h2>

      <form onSubmit={handleSubmit} aria-labelledby={headingId}>
        <div className="field">
          <label htmlFor={usernameId}>
            Username <span aria-hidden="true">*</span>
          </label>
          <input
            id={usernameId}
            name="username"
            type="text"
            value={username}
            onChange={(e) => setUsername(e.target.value)}
            autoComplete="username"
            autoCorrect="off"
            autoCapitalize="none"
            spellCheck={false}
            enterKeyHint="next"
            required
          />
        </div>

        <div className="field">
          <label htmlFor={passwordId}>
            Password <span aria-hidden="true">*</span>
          </label>
          <div className="password-row">
            <input
              id={passwordId}
              name="password"
              type={showPassword ? 'text' : 'password'}
              value={password}
              onChange={(e) => setPassword(e.target.value)}
              autoComplete={isLogin ? 'current-password' : 'new-password'}
              enterKeyHint="done"
              required
            />
            <button
              type="button"
              className="btn btn-secondary"
              aria-pressed={showPassword}
              onClick={() => setShowPassword((prev) => !prev)}
            >
              {showPassword ? 'Hide' : 'Show'}
            </button>
          </div>
        </div>

        {status.message && (
          <p role="status" aria-live="polite" className={`banner ${status.type}`}>
            {status.message}
          </p>
        )}

        <button type="submit" className="btn btn-primary" disabled={isSubmitting}>
          {isSubmitting ? 'Please wait...' : isLogin ? 'Sign in' : 'Create account'}
        </button>
      </form>
    </section>
  );
}
