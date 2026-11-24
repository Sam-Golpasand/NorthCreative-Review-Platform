import { ArrowLeft, InfoIcon, Upload } from "lucide-react"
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
import {
  Alert,
  AlertDescription,
  AlertTitle,
} from "@/components/ui/alert"
import InviteDialog from "@/components/InviteDialog"
import {
  Empty,
  EmptyContent,
  EmptyDescription,
  EmptyHeader,
  EmptyMedia,
  EmptyTitle,
} from "@/components/ui/empty"
import { uploadVideo } from "@/api/project"
import FakeVideo from "@/components/FakeVideo"
import ProjectMembers from "../../components/ProjectMembers"
import type { ProjectViewProps } from "@/types/project"

export default function ProjectEditor(project: ProjectViewProps) {
  const [uploadOpen, setUploadOpen] = useState(false)
  const [selectedFile, setSelectedFile] = useState<File | null>(null)
  const [uploading, setUploading] = useState(false)

  const latestVersion = project.latestVersion
  const hasVideo = latestVersion !== null

  async function handleUpload() {
    if (!selectedFile) return

    try {
      setUploading(true)
      await uploadVideo(project.id, selectedFile)
      setSelectedFile(null)
      setUploadOpen(false)
    } catch (err) {
      console.error("Failed to upload video:", err)
    } finally {
      setUploading(false)
      window.location.reload();
    }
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
              Main brand video ·{" "}
              {hasVideo
                ? `Version ${project.latestVersion}`
                : "No video uploaded yet"}{" "}
              · Editor workspace
            </p>
          </div>

          <div className="flex flex-wrap items-center gap-2">

            {/* Invite customer */}
            <InviteDialog projectId={project.id} />

            {/* Upload new version */}
            <Dialog open={uploadOpen} onOpenChange={setUploadOpen}>
              <DialogTrigger
                render={
                  <Button className="h-auto gap-2 bg-brand px-4 py-3 text-sm font-semibold text-brand-accent hover:bg-brand-hover" />
                }
              >
                <Upload className="size-4" />
                {hasVideo ? "Upload new version" : "Upload video"}
              </DialogTrigger>

              <DialogContent className="sm:max-w-md">
                <DialogHeader>
                  <DialogTitle className="text-xl font-bold text-brand">
                    {hasVideo ? "Upload new version" : "Upload your first video"}
                  </DialogTitle>

                  <DialogDescription className="text-brand-muted">
                    {hasVideo
                      ? "Choose a replacement cut to add to this project."
                      : "Pick the cut you want your customer to review."}
                  </DialogDescription>
                </DialogHeader>

                {/* File selection */}
                <label className="flex cursor-pointer flex-col items-center rounded-lg border-2 border-brand-line bg-brand-canvas p-8 text-center">
                  <Upload className="mb-3 size-8 text-brand-link" />

                  <span className="text-sm font-semibold text-brand">
                    {selectedFile?.name ?? "Choose a video file"}
                  </span>

                  <span className="mt-2 text-xs text-brand-muted">
                    MP4
                  </span>

                  <input
                    type="file"
                    accept=".mp4"
                    className="sr-only"
                    onChange={(event) =>
                      setSelectedFile(event.target.files?.[0] ?? null)
                    }
                  />
                </label>

                <p className="text-xs text-brand-muted">
                  Version {(project.latestVersion ?? 0) + 1} will be created.
                </p>

                <DialogFooter>
                  <DialogClose render={<Button variant="outline" />}>
                    Cancel
                  </DialogClose>

                  <Button
                    disabled={!selectedFile || uploading}
                    onClick={handleUpload}
                    className="bg-brand text-brand-accent hover:bg-brand-hover"
                  >
                    {uploading ? "Uploading…" : "Upload version"}
                  </Button>
                </DialogFooter>
              </DialogContent>
            </Dialog>

          </div>
        </div>

        <div className="grid grid-cols-1 gap-5 xl:grid-cols-[2fr_1fr]">
          {/* Left column */}
          <section className="min-w-0 space-y-4">

            {hasVideo ? (
              <FakeVideo projectId={project.id} versionNo={latestVersion} />
            ) : (
              <Empty className="min-h-100 border">
                <EmptyHeader>
                  <EmptyMedia variant="icon">
                    <Upload />
                  </EmptyMedia>

                  <EmptyTitle>No video yet</EmptyTitle>

                  <EmptyDescription>
                    Upload a video to start this project. Versions and customer
                    notes only exist once there is something to review.
                  </EmptyDescription>
                </EmptyHeader>

                <EmptyContent>
                  <Button
                    type="button"
                    onClick={() => setUploadOpen(true)}
                    className="bg-brand text-brand-accent hover:bg-brand-hover"
                  >
                    <Upload className="size-4" />
                    Upload video
                  </Button>
                </EmptyContent>
              </Empty>
            )}
            <ProjectMembers members={project.members} />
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
              <Alert>
                <AlertTitle>time</AlertTitle>
                <AlertDescription>
                  You can add components and dependencies to your app using the cli.
                </AlertDescription>
              </Alert>
            </div>

          </aside>
        </div>
      </div>
    </main>
  )
}