import { ArrowLeft } from "lucide-react"
import { Link } from "react-router-dom"

export default function ProjectCustomer() {
  return (
    <main className="min-w-0 flex-1 bg-[#F7F8FA] px-5 py-8 md:px-8">
      <div className="mx-auto max-w-7xl">

        {/* Back to projects */}
        <Link
          to="/projects"
          className="mb-6 inline-flex items-center gap-2 text-sm text-[#725A2B] hover:underline"
        >
          <ArrowLeft className="size-4" />
          Back to projects
        </Link>

        {/* Project header */}
        <div className="mb-6 flex flex-wrap items-center justify-between gap-4">
          <div>
            <h1 className="text-3xl font-bold text-[#191919]">
              How AI is fucking ass
            </h1>

            <p className="mt-1 text-sm text-[#777777]">
              Main brand video · Version 2 · Customer review
            </p>
          </div>

          <span className="rounded-lg bg-[#191919] px-5 py-3 text-sm font-semibold text-[#F3DDAA]">
            ✓ Share feedback
          </span>
        </div>

        <div className="grid grid-cols-1 gap-5 xl:grid-cols-[2fr_1fr]">

        {/* Left column */}
        <section className="min-w-0 space-y-4">

            {/* Video placeholder */}
            <div className="relative aspect-video overflow-hidden rounded-xl bg-gradient-to-br from-[#C2B8AC] to-[#65738A]">

            {/* Play icon */}
            <div className="absolute inset-0 flex items-center justify-center">
                <div className="flex size-16 items-center justify-center rounded-full bg-[#F3DDAA] shadow-lg">
                <span className="ml-1 text-2xl text-[#191919]">▶</span>
                </div>
            </div>

            {/* Fake video controls */}
            <div className="absolute bottom-0 w-full bg-[#191919] p-4">
                <div className="h-1 w-full rounded-full bg-white/30">
                <div className="h-full w-1/3 rounded-full bg-[#F3DDAA]" />
                </div>

                <p className="mt-3 text-xs text-white">
                ▶ 01:15 / 03:45
                </p>
            </div>

            </div>

            {/* About video */}
            <div className="rounded-xl border bg-white p-5">
            <h2 className="text-sm font-semibold text-[#191919]">
                About this video
            </h2>

            <p className="mt-2 text-sm text-[#777777]">
                Main brand film · 03:45 · Version 2
            </p>
            </div>

        </section>

        {/* Right column */}
        <aside className="flex min-h-[400px] flex-col overflow-hidden rounded-xl border bg-white">

            {/* Header */}
            <div className="border-b p-5">
                <h2 className="text-sm font-semibold text-[#191919]">
                    Review comments
                </h2>

                <p className="mt-1 text-xs text-[#777777]">
                    Comments will appear here.
                </p>
            </div>

            {/* Empty comments area */}
            <div className="flex-1 p-4" />

            {/* Add comment */}
            <div className="border-t p-4">
                <label
                htmlFor="customer-comment"
                className="mb-2 block text-xs font-semibold text-[#191919]"
                >
                    Add comment at 01:15
                </label>

                <textarea
                    id="customer-comment"
                    rows={3}
                    placeholder="What should the editor know?"
                    className="w-full resize-none rounded-lg border border-[#E5E5E5] p-3 text-sm text-[#191919] outline-none placeholder:text-[#929292] focus:border-[#725A2B]"
                />

                <button
                    type="button"
                    className="mt-3 w-full rounded-lg bg-[#191919] px-4 py-3 text-sm font-semibold text-[#F3DDAA] transition-colors hover:bg-[#303030]"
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