import { Outlet } from "react-router-dom"
import { Play } from "lucide-react"

export default function AuthLayout() {
  return (
    <div className="min-h-screen bg-white lg:grid lg:grid-cols-[48%_52%]">
      {/* Left side */}
      <aside className="relative hidden min-h-screen flex-col overflow-hidden bg-brand px-10 py-9 text-white lg:flex xl:px-16 xl:py-12">
        <div
          aria-hidden
          className="absolute inset-0 bg-[radial-gradient(circle_at_20%_20%,var(--color-primary-foreground)/15,transparent_45%),radial-gradient(circle_at_80%_80%,var(--color-primary-foreground)/10,transparent_50%)]"
        />

        {/* Logo */}
        <div className="relative z-10 flex items-center gap-3">
          <div className="flex size-9 items-center justify-center rounded-lg bg-brand-accent text-lg font-bold text-brand">
            NCE
          </div>

          <span className="text-sm leading-tight font-semibold">
            North Creative
            <br />
            People
          </span>
        </div>

        {/* Text */}
        <div className="relative z-10 my-auto w-full max-w-[500px] py-20">
          <p className="mb-4 text-[11px] font-semibold tracking-[0.15em] text-brand-accent uppercase">
            A clearer creative workflow
          </p>

          <h1 className="max-w-[480px] text-4xl leading-[1.12] font-bold tracking-tight xl:text-5xl">
            A Great video starts
            <br />
            with better feedback.
          </h1>

          <p className="mt-5 max-w-[405px] text-base leading-relaxed text-brand-accent">
            One place to share edits, collect timestamped comments,
            and keep every project moving.
          </p>

          {/* Video preview border */}
          <div
            aria-hidden="true"
            className="relative mt-12 w-full max-w-[465px] overflow-hidden rounded-[18px] border-8 border-brand-accent bg-brand-accent shadow-2xl"
          >
            {/* Video preview */}
            <div className="relative aspect-[1.9/1] overflow-hidden rounded-md bg-[#FFFFFF]">

              {/* Dark curved shape */}
              <div className="absolute -bottom-[61%] -left-[32%] h-[94%] w-[160%] rounded-[50%] bg-brand" />

              {/* Play button */}
              <div className="absolute inset-0 flex items-center justify-center">
                <div className="flex size-14 items-center justify-center rounded-full bg-brand-accent text-white shadow-lg">
                  <Play className="ml-1 size-6 fill-current" />
                </div>
              </div>

            </div>

            {/* Progress bar */}
            <div className="mt-3 h-1.5 w-[88%] overflow-hidden rounded-full bg-[#FFFFFF]">
              <div className="h-full w-[38%] rounded-full bg-brand" />
            </div>
            <div className="h-2" />
          </div> 
        </div>
      </aside>

      {/* Right side*/}
      <main className="flex min-h-screen items-center justify-center bg-white px-6 py-10 sm:px-10 lg:px-12 xl:px-16">
        <Outlet />
      </main>
    </div>
  )
}
