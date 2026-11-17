import { ArrowLeft, Download, Upload, UserPlus } from "lucide-react"
import { useState } from "react"
import { Link } from "react-router-dom"

import { Button } from "@/components/ui/button"
import {
  Dialog,
  DialogClose,
  DialogContent,
  DialogDescription,
  DialogFooter,
  DialogHeader,
  DialogTitle,
  DialogTrigger,
} from "@/components/ui/dialog"
import type { Project } from "@/types/project"

export default function ProjectEditor(project: Project) {
  const [uploadOpen, setUploadOpen] = useState(false)
  const [selectedFile, setSelectedFile] = useState<File | null>(null)

  function handleUpload() {
    if (!selectedFile) return

    // TODO: send selectedFile to the API, then refresh the project versions.
    setSelectedFile(null)
    setUploadOpen(false)
  }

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
              {project.title}
            </h1>

            <p className="mt-1 text-sm text-brand-muted">
              Main brand video · Version {project.latestVersion} · Editor workspace
            </p>
          </div>

          <div className="flex flex-wrap items-center gap-2">

            {/* Invite customer */}
            <Button className="h-auto gap-2 bg-brand px-4 py-3 text-sm font-semibold text-brand-accent hover:bg-brand-hover">
              <UserPlus className="size-4" />
              Invite customer
            </Button>

            {/* Upload new version */}
            <Dialog open={uploadOpen} onOpenChange={setUploadOpen}>
              <DialogTrigger
                render={
                  <Button className="h-auto gap-2 bg-brand px-4 py-3 text-sm font-semibold text-brand-accent hover:bg-brand-hover" />
                }
              >
                <Upload className="size-4" />
                Upload new version
              </DialogTrigger>

              <DialogContent className="sm:max-w-md">
                <DialogHeader>
                  <DialogTitle className="text-xl font-bold text-brand">
                    Upload new version
                  </DialogTitle>

                  <DialogDescription className="text-brand-muted">
                    Choose a replacement cut to add to this project.
                  </DialogDescription>
                </DialogHeader>

                {/* File selection */}
                <label className="flex cursor-pointer flex-col items-center rounded-lg border-2 border-brand-line bg-brand-canvas p-8 text-center">
                  <Upload className="mb-3 size-8 text-brand-link" />

                  <span className="text-sm font-semibold text-brand">
                    {selectedFile?.name ?? "Choose a video file"}
                  </span>

                  <span className="mt-2 text-xs text-brand-muted">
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

                <p className="text-xs text-brand-muted">
                  Version 3 will be created.
                </p>

                <DialogFooter>
                  <DialogClose render={<Button variant="outline" />}>
                    Cancel
                  </DialogClose>

                  <Button
                    disabled={!selectedFile}
                    onClick={handleUpload}
                    className="bg-brand text-brand-accent hover:bg-brand-hover"
                  >
                    Upload version
                  </Button>
                </DialogFooter>
              </DialogContent>
            </Dialog>

          </div>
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
                  Main brand film · 03:45 · Version {project.latestVersion}
              </p>
              </div>

              {/* Export video */}
              <div className="flex justify-end">
                <button
                  type="button"
                  className="inline-flex items-center gap-2 rounded-lg bg-[#191919] px-5 py-3 text-sm font-semibold text-[#F3DDAA] transition-colors hover:bg-[#303030]"
                >
                  <Download className="size-4" />
                  Export Markers
                </button>
              </div>
              
          </section>

          {/* Right column */}
          <aside className="min-h-100 overflow-hidden rounded-xl border bg-white">

            <div className="border-b p-5">
              <h2 className="text-sm font-semibold text-brand">
                  Customer feedback
              </h2>

              <p className="mt-1 text-xs text-brand-muted">
                  Only shared notes appear here.
              </p>
            </div>

              <div className="p-4">
                {/* Comments will go here */}
              </div>

          </aside>
        </div>
      </div>
    </main>
  )
}