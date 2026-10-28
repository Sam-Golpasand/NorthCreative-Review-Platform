
import './LoginPage.css'
import { useState } from 'react'

function LoginPage() {
    const [selectedRole, setSelectedRole] = useState<'editor' | 'customer'>('editor')

  return (
    <main className="login-container">

      {/* Left panel */}
      <section className="login-left">
        <div className="brand">
          <div className="brand-logo">N</div>
          <span>North Creative Academy</span>
        </div>

        <div className="branding-content">
          <p className="subtitle">
            A CLEARER CREATIVE WORKFLOW
          </p>

          <h1>
            Great videos start with better feedback.
          </h1>

          <p>
            One place to share edits, collect timestamped comments, and keep every project moving.
          </p>

            <div className="video-preview" aria-hidden="true">
            <div className="video-thumbnail">
                <div className="play-button">
                <span>▶</span>
                </div>
                <div className="video-wave" />
            </div>

            <div className="video-progress">
                <div className="video-progress-fill" />
            </div>
            </div>

        </div>
      </section>

      {/* Right panel */}
      <section className="login-right">
        <div className="login-content">
          <p className="subtitle">
            VIDEO REVIEW PLATFORM
          </p>

          <h2>Welcome back</h2>

          <p>
            Sign in to view your projects and continue working.
          </p>
          
            <form
                className="login-form"
                onSubmit={(event) => event.preventDefault()}
                >
                <label htmlFor="email">Email address</label>
                <input
                    type="email"
                    id="email"
                    placeholder="Enter your email"
                    autoComplete="email"
                    required
                />

                <label htmlFor="password">Password</label>
                <input
                    type="password"
                    id="password"
                    placeholder="Enter your password"
                    autoComplete="current-password"
                    required
                />

                <button type="submit" className="login-button">
                    Sign in
                </button>
            </form>

            <div className="role-divider">
            <span>Choose demo role</span>
            </div>

            <div className="role-options">
            <button
                type="button"
                className={`role-option ${selectedRole === 'editor' ? 'selected' : ''}`}
                onClick={() => setSelectedRole('editor')}
                aria-pressed={selectedRole === 'editor'}
            >
                <strong>✦ Editor</strong>
                <small>Upload new versions</small>
            </button>

            <button
                type="button"
                className={`role-option ${selectedRole === 'customer' ? 'selected' : ''}`}
                onClick={() => setSelectedRole('customer')}
                aria-pressed={selectedRole === 'customer'}
            >
                <strong>◉ Customer</strong>
                <small>Review & comment</small>
            </button>
            </div>

        </div>
      </section>

    </main>
  )
}

export default LoginPage
