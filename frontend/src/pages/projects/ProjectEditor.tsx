import {
  ArrowLeft,
  FileVideo,
  LoaderCircle,
  Upload,
  XIcon,
} from "lucide-react"
import { useEffect, useRef, useState } from "react"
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
  Empty,
  EmptyContent,
  EmptyDescription,
  EmptyHeader,
  EmptyMedia,
  EmptyTitle,
} from "@/components/ui/empty"
import { uploadVideo } from "@/api/project"
import ProjectMembers from "@/components/project-review/ProjectMembers"
import ProjectReview from "@/components/project-review/ProjectReview"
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
  const [uploadProgress, setUploadProgress] = useState<number | null>(null)
  const [dragging, setDragging] = useState(false)
  const allowUnloadRef = useRef(false)
  const latestVersion = project.latestVersion
  const hasVideo = latestVersion !== null

  useEffect(() => {
    if (!uploading) return

    function warnBeforeLeaving(event: BeforeUnloadEvent) {
      if (allowUnloadRef.current) return
      event.preventDefault()
      event.returnValue = ""
    }

    window.addEventListener("beforeunload", warnBeforeLeaving)
    return () => window.removeEventListener("beforeunload", warnBeforeLeaving)
  }, [uploading])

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
      allowUnloadRef.current = false
      setUploading(true)
      setUploadProgress(0)
      await uploadVideo(project.id, selectedFile, (progress) => {
        setUploadProgress(progress)
      })
      setSelectedFile(null)
      setUploadOpen(false)
      allowUnloadRef.current = true
      window.location.reload()
    } catch (err) {
      console.error("Failed to upload video:", err)
      showErrorToast(
        "Couldn't upload video",
        getErrorMessage(err, "Please check the video file and try again.")
      )
    } finally {
      setUploading(false)
      setUploadProgress(null)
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

            {/* Upload new version */}
            <Dialog
              open={uploadOpen}
              onOpenChange={(open) => {
                if (!open && uploading) return
                setUploadOpen(open)
                if (!open) setDragging(false)
              }}
            >
              <DialogTrigger
                render={
                  <Button className="h-auto gap-2 bg-brand px-4 py-3 text-sm font-semibold text-brand-accent hover:bg-brand-hover" />
                }
                disabled={uploading}
              >
                <Upload className="size-4" />
                {hasVideo ? "Upload new version" : "Upload video"}
              </DialogTrigger>

              <DialogContent
                className="sm:max-w-md"
                showCloseButton={!uploading}
              >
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

                <p className="rounded-lg border border-brand-line bg-brand-canvas px-3 py-2 text-xs text-brand-muted">
                  This upload will be added as{" "}
                  <span className="font-semibold text-brand">
                    version {(project.latestVersion ?? 0) + 1}
                  </span>
                  .
                </p>

                {uploading && (
                  <div
                    role="status"
                    aria-live="polite"
                    className="flex items-start gap-3 rounded-lg border border-brand-line bg-brand-canvas p-3"
                  >
                    <span className="mt-0.5 flex size-8 shrink-0 items-center justify-center rounded-full bg-white text-brand-link">
                      <LoaderCircle className="size-4 animate-spin" />
                    </span>
                    <div className="min-w-0 flex-1">
                      <div className="flex items-center justify-between gap-3">
                        <p className="text-sm font-medium text-brand">
                          {uploadProgress === 1
                            ? "Preparing your video"
                            : "Uploading your video"}
                        </p>
                        {uploadProgress !== null && uploadProgress < 1 && (
                          <span className="shrink-0 text-xs tabular-nums text-brand-muted">
                            {Math.round(uploadProgress * 100)}%
                          </span>
                        )}
                      </div>
                      <p className="mt-1 text-xs leading-relaxed text-brand-muted">
                        {uploadProgress === 1
                          ? "Transfer complete. The server is compressing and preparing your new version."
                          : "Keep this page open while the upload completes. It can’t be canceled once started."}
                      </p>
                      <div
                        role="progressbar"
                        aria-label={
                          uploadProgress === 1
                            ? "Preparing video"
                            : "Uploading video"
                        }
                        aria-valuemin={0}
                        aria-valuemax={100}
                        aria-valuenow={
                          uploadProgress === null
                            ? undefined
                            : Math.round(uploadProgress * 100)
                        }
                        className="mt-3 h-1.5 overflow-hidden rounded-full bg-brand-line"
                      >
                        <div
                          className={`h-full rounded-full bg-brand-link transition-[width] duration-300 ${
                            uploadProgress === 1
                              ? "w-1/3 animate-pulse"
                              : ""
                          }`}
                          style={
                            uploadProgress !== null && uploadProgress < 1
                              ? { width: `${uploadProgress * 100}%` }
                              : undefined
                          }
                        />
                      </div>
                    </div>
                  </div>
                )}

                <DialogFooter>
                  {uploading ? (
                    <Button type="button" variant="outline" disabled>
                      Upload in progress
                    </Button>
                  ) : (
                    <DialogClose render={<Button variant="outline" />}>
                      Cancel
                    </DialogClose>
                  )}

                  <Button
                    disabled={!selectedFile || uploading}
                    onClick={handleUpload}
                    className="bg-brand text-brand-accent hover:bg-brand-hover"
                  >
                    {uploading ? (
                      <>
                        <LoaderCircle className="size-4 animate-spin" />
                        {uploadProgress === 1 ? "Processing…" : "Uploading…"}
                      </>
                    ) : (
                      "Upload version"
                    )}
                  </Button>
                </DialogFooter>
              </DialogContent>
            </Dialog>

          </div>
        </div>

        <div className="space-y-5">
          {/* Left column */}
          {hasVideo ? (
            <ProjectReview
              projectId={project.id}
              versionNo={latestVersion}
              members={project.members}
              currentUserEmail={project.currentUserEmail}
              canInvite
              canDownloadMarkers
              canUploadMarkers
            />
          ) : (
            <section className="min-w-0 space-y-4">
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
              <ProjectMembers
                members={project.members}
                inviteProjectId={project.id}
              />
            </section>
          )}
        </div>
      </div>
    </main>
  )
}