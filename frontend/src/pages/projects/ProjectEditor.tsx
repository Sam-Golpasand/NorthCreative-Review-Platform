import { ArrowLeft, FileVideo, Upload, XIcon } from "lucide-react"
import { useState } from "react"
import { Link } from "react-router-dom"
import { cn } from "cn"

import { Button } from "@/components/ui/button"
import {
  Attachment,
  AttachmentAction,
  AttachmentActions,
  AttachmentContent,
  AttachmentDescription,
  AttachmentMedia,
  AttachmentTitle,
} from "@/components/ui/attachment"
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
import VideoPlayer from "@/components/VideoPlayer"
import ProjectMembers from "@/components/ProjectMembers"
import type { ProjectViewProps } from "@/types/project"
import { getErrorMessage, showErrorToast } from "@/utils/toast"

function formatFileSize(bytes: number) {
  if (bytes < 1024 * 1024) {
    return `${Math.max(1, Math.round(bytes / 1024))} KB`
  }

  return `${(bytes / (1024 * 1024)).toFixed(1)} MB`
}

export default function ProjectEditor(project: ProjectViewProps) {
  const [uploadOpen, setUploadOpen] = useState(false)
  const [selectedFile, setSelectedFile] = useState<File | null>(null)
  const [uploading, setUploading] = useState(false)
  const [dragging, setDragging] = useState(false)

  const latestVersion = project.latestVersion
  const hasVideo = latestVersion !== null

  function selectFile(file: File | null | undefined) {
    if (!file) return

    if (file.type !== "video/mp4" && !file.name.toLowerCase().endsWith(".mp4")) {
      showErrorToast("Unsupported file", "Choose an MP4 video file.")
      return
    }

    setSelectedFile(file)
  }

  async function handleUpload() {
    if (!selectedFile) return

    try {
      setUploading(true)
      await uploadVideo(project.id, selectedFile)
      setSelectedFile(null)
      setUploadOpen(false)
      window.location.reload()
    } catch (err) {
      console.error("Failed to upload video:", err)
      showErrorToast(
        "Couldn't upload video",
        getErrorMessage(err, "Please check the video file and try again.")
      )
    } finally {
      setUploading(false)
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
            <Dialog
              open={uploadOpen}
              onOpenChange={(open) => {
                setUploadOpen(open)
                if (!open) setDragging(false)
              }}
            >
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
                <div className="grid gap-3">
                  <label
                    htmlFor="video-file"
                    onDragOver={(event) => {
                      event.preventDefault()
                      if (!uploading) setDragging(true)
                    }}
                    onDragLeave={(event) => {
                      if (
                        !event.currentTarget.contains(
                          event.relatedTarget as Node | null
                        )
                      ) {
                        setDragging(false)
                      }
                    }}
                    onDrop={(event) => {
                      event.preventDefault()
                      setDragging(false)
                      if (uploading) return
                      selectFile(event.dataTransfer.files?.[0])
                    }}
                    className={cn(
                      "flex cursor-pointer flex-col items-center rounded-lg border-2 border-dashed p-8 text-center transition-colors",
                      uploading && "pointer-events-none opacity-60",
                      dragging
                        ? "border-brand-link bg-brand-accent/20"
                        : "border-brand-line bg-brand-canvas hover:border-brand-link"
                    )}
                  >
                    <Upload
                      className={cn(
                        "mb-3 size-8",
                        dragging ? "text-brand" : "text-brand-link"
                      )}
                    />

                    <span className="text-sm font-semibold text-brand">
                      {dragging
                        ? "Drop your video here"
                        : "Drag and drop a video, or click to browse"}
                    </span>

                    <span className="mt-2 text-xs text-brand-muted">
                      MP4
                    </span>

                    <input
                      id="video-file"
                      type="file"
                      accept=".mp4,video/mp4"
                      className="sr-only"
                      disabled={uploading}
                      onChange={(event) => {
                        selectFile(event.target.files?.[0])
                        event.target.value = ""
                      }}
                    />
                  </label>

                  {selectedFile && (
                    <Attachment
                      state={uploading ? "uploading" : "done"}
                      className="w-full bg-white"
                    >
                      <AttachmentMedia>
                        <FileVideo />
                      </AttachmentMedia>

                      <AttachmentContent>
                        <AttachmentTitle title={selectedFile.name}>
                          {selectedFile.name}
                        </AttachmentTitle>

                        <AttachmentDescription>
                          {formatFileSize(selectedFile.size)} · MP4
                        </AttachmentDescription>
                      </AttachmentContent>

                      <AttachmentActions>
                        <AttachmentAction
                          type="button"
                          aria-label="Remove selected video"
                          disabled={uploading}
                          onClick={() => setSelectedFile(null)}
                        >
                          <XIcon />
                        </AttachmentAction>
                      </AttachmentActions>
                    </Attachment>
                  )}
                </div>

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
                <VideoPlayer projectId={project.id} versionNo={latestVersion} />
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