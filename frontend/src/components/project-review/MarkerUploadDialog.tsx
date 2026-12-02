import { useState } from "react"
import { FileText, FileUp, Upload, XIcon } from "lucide-react"
import { cn } from "cn"

import { importProjectMarkers } from "@/api/project"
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
import { Label } from "@/components/ui/label"
import { getErrorMessage, showErrorToast } from "@/utils/toast"

type MarkerUploadDialogProps = {
  projectId: string
  versionNo: number
}

export default function MarkerUploadDialog({
  projectId,
  versionNo,
}: MarkerUploadDialogProps) {
  const [open, setOpen] = useState(false)
  const [format, setFormat] = useState<"edl" | "xml">("xml")
  const [selectedFile, setSelectedFile] = useState<File | null>(null)
  const [uploading, setUploading] = useState(false)
  const [dragging, setDragging] = useState(false)

  function selectFile(file: File | null | undefined) {
    if (!file) return

    const extension = file.name.slice(file.name.lastIndexOf(".")).toLowerCase()
    const supported =
      format === "edl"
        ? extension === ".edl"
        : extension === ".xml" || extension === ".fcpxml"

    if (!supported) {
      showErrorToast(
        "Unsupported marker file",
        format === "edl" ? "Choose an EDL file." : "Choose an XML or FCPXML file.",
      )
      return
    }

    setSelectedFile(file)
  }

  async function handleUpload() {
    if (!selectedFile || uploading) return

    try {
      setUploading(true)
      await importProjectMarkers(projectId, versionNo, selectedFile)
      setSelectedFile(null)
      setOpen(false)
      window.location.reload()
    } catch (error) {
      console.error("Failed to upload markers:", error)
      showErrorToast(
        "Couldn't upload markers",
        getErrorMessage(error, "Please check the marker file and try again."),
      )
    } finally {
      setUploading(false)
    }
  }

  return (
    <Dialog
      open={open}
      onOpenChange={(nextOpen) => {
        setOpen(nextOpen)
        if (!nextOpen) setDragging(false)
      }}
    >
      <DialogTrigger
        render={
          <Button
            type="button"
            variant="ghost"
            size="icon-sm"
            aria-label="Upload markers"
            title="Upload markers"
            disabled={uploading}
            className="text-brand-muted"
          />
        }
      >
        <FileUp />
      </DialogTrigger>

      <DialogContent className="sm:max-w-md">
        <DialogHeader>
          <DialogTitle className="text-xl font-bold text-brand">
            Upload markers
          </DialogTitle>
          <DialogDescription className="text-brand-muted">
            Import markers into version {versionNo} from an EDL or XML file.
          </DialogDescription>
        </DialogHeader>

        <div className="grid gap-4">
          <div className="grid gap-2">
            <Label htmlFor="marker-format">Marker format</Label>
            <select
              id="marker-format"
              value={format}
              onChange={(event) => {
                const nextFormat = event.currentTarget.value
                if (nextFormat !== "edl" && nextFormat !== "xml") return
                setFormat(nextFormat)
                setSelectedFile(null)
              }}
              disabled={uploading}
              className="h-9 w-full rounded-lg border border-brand-line bg-white px-3 text-sm text-brand outline-none focus:border-brand-link focus:ring-2 focus:ring-brand-link/15 disabled:opacity-60"
            >
              <option value="edl">EDL (.edl)</option>
              <option value="xml">XML (.xml or .fcpxml)</option>
            </select>
          </div>

          <label
            htmlFor="marker-file"
            onDragOver={(event) => {
              event.preventDefault()
              if (!uploading) setDragging(true)
            }}
            onDragLeave={(event) => {
              if (
                !event.currentTarget.contains(
                  event.relatedTarget as Node | null,
                )
              ) {
                setDragging(false)
              }
            }}
            onDrop={(event) => {
              event.preventDefault()
              setDragging(false)
              if (!uploading) selectFile(event.dataTransfer.files?.[0])
            }}
            className={cn(
              "flex cursor-pointer flex-col items-center rounded-lg border-2 border-dashed p-8 text-center transition-colors",
              uploading && "pointer-events-none opacity-60",
              dragging
                ? "border-brand-link bg-brand-accent/20"
                : "border-brand-line bg-brand-canvas hover:border-brand-link",
            )}
          >
            <Upload
              className={cn(
                "mb-3 size-8",
                dragging ? "text-brand" : "text-brand-link",
              )}
            />
            <span className="text-sm font-semibold text-brand">
              {dragging
                ? "Drop your marker file here"
                : "Drag and drop a marker file, or click to browse"}
            </span>
            <span className="mt-2 text-xs text-brand-muted">
              {format === "edl" ? "EDL" : "XML or FCPXML"}
            </span>

            <input
              id="marker-file"
              type="file"
              accept={format === "edl" ? ".edl" : ".xml,.fcpxml"}
              className="sr-only"
              disabled={uploading}
              onChange={(event) => {
                selectFile(event.currentTarget.files?.[0])
                event.currentTarget.value = ""
              }}
            />
          </label>

          {selectedFile && (
            <Attachment
              state={uploading ? "uploading" : "done"}
              className="w-full bg-white"
            >
              <AttachmentMedia>
                <FileText />
              </AttachmentMedia>
              <AttachmentContent>
                <AttachmentTitle title={selectedFile.name}>
                  {selectedFile.name}
                </AttachmentTitle>
                <AttachmentDescription>
                  {format === "edl" ? "EDL marker file" : "XML marker file"}
                </AttachmentDescription>
              </AttachmentContent>
              <AttachmentActions>
                <AttachmentAction
                  type="button"
                  aria-label="Remove selected marker file"
                  disabled={uploading}
                  onClick={() => setSelectedFile(null)}
                >
                  <XIcon />
                </AttachmentAction>
              </AttachmentActions>
            </Attachment>
          )}
        </div>

        <DialogFooter>
          <DialogClose render={<Button variant="outline" />}>
            Cancel
          </DialogClose>
          <Button
            type="button"
            disabled={!selectedFile || uploading}
            onClick={() => void handleUpload()}
            className="bg-brand text-brand-accent hover:bg-brand-hover"
          >
            {uploading ? "Uploading…" : "Upload markers"}
          </Button>
        </DialogFooter>
      </DialogContent>
    </Dialog>
  )
}
