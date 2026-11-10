import { ArrowLeft } from "lucide-react"
import { Link } from "react-router-dom"

export default function ProjectCustomer() {
  return (
    <main className="min-w-0 flex-1 bg-brand-canvas px-5 py-8 md:px-8">
      <div className="mx-auto max-w-7xl">

        {/* Back to projects */}
        <Link
          to="/projects"
          className="mb-6 inline-flex items-center gap-2 text-sm text-brand-link hover:underline"
        >
          <ArrowLeft className="size-4" />
          Back to projects
        </Link>

        {/* Project header */}
        <div className="mb-6 flex flex-wrap items-center justify-between gap-4">
          <div>
            <h1 className="text-3xl font-bold text-brand">
              How AI is fucking ass
            </h1>

            <p className="mt-1 text-sm text-brand-muted">
              Main brand video · Version 2 · Customer review
            </p>
          </div>

          <span className="rounded-lg bg-brand px-5 py-3 text-sm font-semibold text-brand-accent">
            ✓ Share feedback
          </span>
        </div>

        <div className="grid grid-cols-1 gap-5 xl:grid-cols-[2fr_1fr]">

        {/* Left column */}
        <section className="min-w-0 space-y-4">

            {/* Video placeholder */}
            <div className="relative aspect-video overflow-hidden rounded-xl bg-linear-to-br from-brand-thumb-a to-brand-thumb-b">

            {/* Play icon */}
            <div className="absolute inset-0 flex items-center justify-center">
                <div className="flex size-16 items-center justify-center rounded-full bg-brand-accent shadow-lg">
                <span className="ml-1 text-2xl text-brand">▶</span>
                </div>
            </div>

            {/* Fake video controls */}
            <div className="absolute bottom-0 w-full bg-brand p-4">
                <div className="h-1 w-full rounded-full bg-white/30">
                <div className="h-full w-1/3 rounded-full bg-brand-accent" />
                </div>

                <p className="mt-3 text-xs text-white">
                ▶ 01:15 / 03:45
                </p>
            </div>

            </div>

            {/* About video */}
            <div className="rounded-xl border bg-white p-5">
            <h2 className="text-sm font-semibold text-brand">
                About this video
            </h2>

            <p className="mt-2 text-sm text-brand-muted">
                Main brand film · 03:45 · Version 2
            </p>
            </div>

        </section>

        {/* Right column */}
        <aside className="flex min-h-100 flex-col overflow-hidden rounded-xl border bg-white">

            {/* Header */}
            <div className="border-b p-5">
                <h2 className="text-sm font-semibold text-brand">
                    Review comments
                </h2>

                <p className="mt-1 text-xs text-brand-muted">
                    Comments will appear here.
                </p>
            </div>

            {/* Empty comments area */}
            <div className="flex-1 p-4" />

            {/* Add comment */}
            <div className="border-t p-4">
                <label
                htmlFor="customer-comment"
                className="mb-2 block text-xs font-semibold text-brand"
                >
                    Add comment at 01:15
                </label>

                <textarea
                    id="customer-comment"
                    rows={3}
                    placeholder="What should the editor know?"
                    className="w-full resize-none rounded-lg border border-brand-line p-3 text-sm text-brand outline-none placeholder:text-brand-muted focus:border-brand-link"
                />

                <button
                    type="button"
                    className="mt-3 w-full rounded-lg bg-brand px-4 py-3 text-sm font-semibold text-brand-accent transition-colors hover:bg-brand-hover"
                    >
                    + Add timestamp comment
                </button>
            </div>
        </aside>
        </div>
      </div>
    </main>
  )
}