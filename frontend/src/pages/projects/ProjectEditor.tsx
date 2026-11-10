import { ArrowLeft, Upload, UserPlus } from "lucide-react"
import { useRef, useState } from "react"
import { Link } from "react-router-dom"

export default function ProjectEditor() {
  const dialogRef = useRef<HTMLDialogElement>(null)
  const [selectedFile, setSelectedFile] = useState<File | null>(null)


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
              Main brand video · Version 2 · Editor workspace
            </p>
          </div>

          <div className="flex flex-wrap items-center gap-2">

            {/* Invite customer */}
            <button
              type="button"
              className="inline-flex items-center gap-2 rounded-lg bg-[#191919] px-4 py-3 text-sm font-semibold text-[#F3DDAA] hover:bg-[#303030]"
            >
              <UserPlus className="size-4" />
              Invite customer
            </button>

            {/* Upload new version */}
            <button
              type="button"
              onClick={() => dialogRef.current?.showModal()}
              className="inline-flex items-center gap-2 rounded-lg bg-[#191919] px-4 py-3 text-sm font-semibold text-[#F3DDAA] hover:bg-[#303030]"
            >
              <Upload className="size-4" />
              Upload new version
            </button>

          </div>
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
          <aside className="min-h-[400px] overflow-hidden rounded-xl border bg-white">

            <div className="border-b p-5">
              <h2 className="text-sm font-semibold text-[#191919]">
                  Customer feedback
              </h2>

              <p className="mt-1 text-xs text-[#777777]">
                  Only shared notes appear here.
              </p>
            </div>

              <div className="p-4">
                {/* Comments will go here */}
              </div>

          </aside>
        </div>

        {/* Upload dialog */}
        <dialog
          ref={dialogRef}
          aria-labelledby="upload-title"
          onClose={() => setSelectedFile(null)}
          className="m-auto w-full max-w-md rounded-xl border bg-white p-6 shadow-2xl backdrop:bg-black/60"
        >
          <h2
            id="upload-title"
            className="text-xl font-bold text-[#191919]"
          >
            Upload new version
          </h2>

          <p className="mt-1 text-sm text-[#777777]">
            Choose a replacement cut to add to this project.
          </p>

          {/* File selection */}
          <label className="mt-6 flex cursor-pointer flex-col items-center rounded-lg border-2 border-[#D9CCB0] bg-[#FAF8F2] p-8 text-center">
            <Upload className="mb-3 size-8 text-[#725A2B]" />

            <span className="text-sm font-semibold text-[#191919]">
              {selectedFile?.name ?? "Choose a video file"}
            </span>

            <span className="mt-2 text-xs text-[#929292]">
              MP4, MOV or WEBM
            </span>

            <input
              type="file"
              accept=".mp4,.mov,.webm"
              className="sr-only"
              onChange={(event) =>
                setSelectedFile(event.target.files?.[0] ?? null)
              }
            />
          </label>

          <p className="mt-4 text-xs text-[#929292]">
            Version 3 will be created.
          </p>

          {/* Buttons */}
          <div className="mt-6 flex justify-end gap-2">
            <button
              type="button"
              onClick={() => dialogRef.current?.close()}
              className="rounded-lg border px-4 py-2 text-sm"
            >
              Cancel
            </button>

            <button
              type="button"
              disabled={!selectedFile}
              onClick={() => dialogRef.current?.close()}
              className="rounded-lg bg-[#191919] px-4 py-2 text-sm font-semibold text-[#F3DDAA] disabled:opacity-50"
            >
              Upload version
            </button>
          </div>
        </dialog>
      </div>
    </main>
  )
}