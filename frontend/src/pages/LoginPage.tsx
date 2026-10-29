
import { useState, type FormEvent } from 'react'

type UserRole = 'editor' | 'customer'

type LoginPageProps = {
  onLogin?: (role: UserRole) => void
}

function LoginPage({ onLogin }: LoginPageProps) {
  const [selectedRole, setSelectedRole] = useState<UserRole>('editor')

  function handleSubmit(event: FormEvent<HTMLFormElement>) {
    event.preventDefault()
    onLogin?.(selectedRole)
  }

  return (
    <main className="grid min-h-screen grid-cols-1 font-sans md:grid-cols-[48%_52%]">

      {/* Left panel */}
      <section className="flex flex-col bg-linear-to-br from-[#29263f] to-[#191728] px-7 py-8 text-white md:px-12 md:py-12 lg:px-16">

        {/* Branding */}
        <div className="flex items-center gap-3">
          <div className="flex h-7 w-7 shrink-0 items-center justify-center rounded-lg bg-[#6c5ce7] text-base font-bold">
            N
          </div>

          <span className="text-xs font-bold">
            North Creative Academy
          </span>
        </div>

        {/* Main content */}
        <div className="flex flex-1 flex-col justify-center py-12">

          <p className="text-[11px] font-bold tracking-wide text-[#b8adff]">
            A CLEARER CREATIVE WORKFLOW
          </p>

          <h1 className="mt-4 max-w-[410px] text-3xl leading-[1.15] font-bold tracking-tight lg:text-[40px]">
            Great videos start with better feedback.
          </h1>

          <p className="mt-4 max-w-[340px] text-sm leading-relaxed text-[#c8c6d4]">
            One place to share edits, collect timestamped
            comments, and keep every project moving.
          </p>

          {/* Decorative video preview */}
          <div
            className="mt-10 max-w-[370px] rounded-[14px] bg-[#34314f] p-[11px]"
            aria-hidden="true"
          >

            <div className="relative flex h-[154px] items-center justify-center overflow-hidden rounded-lg bg-linear-to-br from-[#b9aa9f] to-[#7889a1]">

              {/* Video wave */}
              <div className="absolute -bottom-[60px] h-[120px] w-[145%] rounded-[50%_50%_0_0] bg-[#2d364c]" />

              {/* Play button */}
              <div className="relative z-10 flex h-[52px] w-[52px] items-center justify-center rounded-full bg-[#f5f5fa] text-xl text-[#514c75]">
                ▶
              </div>

            </div>

            {/* Video progress */}
            <div className="mx-3 mt-3 mb-1 h-1 overflow-hidden rounded-full bg-[#65617d]">
              <div className="h-full w-[38%] rounded-full bg-[#a899ff]" />
            </div>

          </div>
        </div>

        {/* Footer */}
        <footer className="text-[11px] text-[#9490ac]">
          NCA Video Review Platform
        </footer>

      </section>

      {/* Right panel */}
      <section className="flex items-center justify-center bg-white px-6 py-14 md:px-10">

        <div className="w-full max-w-[340px]">

          {/* Header */}
          <p className="text-[11px] font-bold tracking-wide text-[#6c5ce7]">
            VIDEO REVIEW PLATFORM
          </p>

          <h2 className="mt-4 text-[32px] font-bold tracking-tight text-[#232439]">
            Welcome back
          </h2>

          <p className="mt-2 text-xs text-[#9299ac]">
            Sign in to view your projects and continue working.
          </p>

          {/* Login form */}
          <form
            className="mt-7 flex flex-col gap-2.5"
            onSubmit={handleSubmit}
            >

            <label
              htmlFor="email"
              className="mt-2 text-xs font-semibold text-[#232439]"
            >
              Email address
            </label>

            <input
              type="email"
              id="email"
              placeholder="Enter your email"
              autoComplete="email"
              required
              className="h-11 w-full rounded-lg border border-[#dfe3ed] bg-white px-3.5 text-[13px] text-[#232439] placeholder:text-gray-400 focus:border-[#6859eb] focus:ring-2 focus:ring-[#6859eb]/15 focus:outline-none"
            />

            <label
              htmlFor="password"
              className="mt-2 text-xs font-semibold text-[#232439]"
            >
              Password
            </label>

            <input
              type="password"
              id="password"
              placeholder="Enter your password"
              autoComplete="current-password"
              required
              className="h-11 w-full rounded-lg border border-[#dfe3ed] bg-white px-3.5 text-[13px] text-[#232439] placeholder:text-gray-400 focus:border-[#6859eb] focus:ring-2 focus:ring-[#6859eb]/15 focus:outline-none"
            />

            <button
              type="submit"
              className="mt-3 h-[45px] cursor-pointer rounded-lg bg-[#6859eb] text-xs font-semibold text-white transition-colors hover:bg-[#5748d6] focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-[#6859eb]"
            >
              Sign in
            </button>

          </form>

          {/* Role divider */}
          <div className="mt-7 mb-4 flex items-center gap-3">
            <div className="h-px flex-1 bg-[#e5e7eb]" />

            <span className="text-[11px] whitespace-nowrap text-[#a2a7b5]">
              Choose role
            </span>

            <div className="h-px flex-1 bg-[#e5e7eb]" />
          </div>

          {/* Role selection */}
          <div className="grid grid-cols-1 gap-2 min-[400px]:grid-cols-2">

            <button
              type="button"
              onClick={() => setSelectedRole('editor')}
              aria-pressed={selectedRole === 'editor'}
              className={`flex cursor-pointer flex-col items-start gap-2 rounded-lg border p-3.5 text-left transition-colors hover:border-[#6859eb] ${
                selectedRole === 'editor'
                  ? 'border-[#6859eb] bg-[#f8f7ff]'
                  : 'border-[#e1e5ef] bg-white'
              }`}
            >
              <strong className="text-xs text-[#232439]">
                ✦ Editor
              </strong>

              <small className="text-[10px] text-[#949bad]">
                Upload new versions
              </small>
            </button>

            <button
              type="button"
              onClick={() => setSelectedRole('customer')}
              aria-pressed={selectedRole === 'customer'}
              className={`flex cursor-pointer flex-col items-start gap-2 rounded-lg border p-3.5 text-left transition-colors hover:border-[#6859eb] ${
                selectedRole === 'customer'
                  ? 'border-[#6859eb] bg-[#f8f7ff]'
                  : 'border-[#e1e5ef] bg-white'
              }`}
            >
              <strong className="text-xs text-[#232439]">
                ◉ Customer
              </strong>

              <small className="text-[10px] text-[#949bad]">
                Review &amp; comment
              </small>
            </button>

          </div>
        </div>
      </section>

    </main>
  )
}

export default LoginPage
