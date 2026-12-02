import { useState } from "react"
import {
    Clock3,
    Download,
    MessageSquare,
    Plus,
    Send,
    Trash2,
} from "lucide-react"

import { Button } from "@/components/ui/button"
import MarkerUploadDialog from "@/components/MarkerUploadDialog"
import { type Note, NOTE_COLORS } from "@/types/note"

function formatTime(seconds: number) {
    const value = Math.max(0, Math.floor(seconds))
    const minutes = Math.floor(value / 60)
    return `${minutes}:${String(value % 60).padStart(2, "0")}`
}

type ProjectCommentsProps = {
    projectId: string
    versionNo: number
    currentUserEmail: string
    notes: Note[]
    currentTime: number
    isPlaying: boolean
    saving: boolean
    loading: boolean
    error: string | null
    publishingId: string | null
    deletingId: string | null
    canDownloadMarkers: boolean
    canUploadMarkers: boolean
    downloadingMarkers: boolean
    onCreateNote: (text: string, color: string, isDraft: boolean) => Promise<boolean>
    onJumpToNote: (note: Note) => void
    onHoverNote: (note: Note | null) => void
    onPublishNote: (noteId: string) => void
    onDeleteNote: (noteId: string) => void
    onDownloadMarkers: () => void
}

export default function ProjectComments({
    projectId,
    versionNo,
    currentUserEmail,
    notes,
    currentTime,
    isPlaying,
    saving,
    loading,
    error,
    publishingId,
    deletingId,
    canDownloadMarkers,
    canUploadMarkers,
    downloadingMarkers,
    onCreateNote,
    onJumpToNote,
    onHoverNote,
    onPublishNote,
    onDeleteNote,
    onDownloadMarkers,
}: ProjectCommentsProps) {
    const [note, setNote] = useState({
        text: "",
        isDraft: false,
        color: "#4f46e5",
    })

    async function submitNote() {
        const created = await onCreateNote(note.text, note.color, note.isDraft)
        if (created) setNote((previous) => ({ ...previous, text: "" }))
    }

    return (
        <aside className="flex h-[min(44rem,96vh)] min-w-0 flex-col overflow-hidden rounded-xl border border-brand-line bg-white shadow-sm">
            <div className="border-b border-brand-line p-5">
                <div className="flex items-center gap-2">
                    <MessageSquare className="size-4 text-brand-link" />

                    <h2 className="text-sm font-semibold text-brand">
                        Review comments
                    </h2>

                    <div className="ml-auto flex items-center gap-1">
                        {canUploadMarkers && (
                            <MarkerUploadDialog
                                projectId={projectId}
                                versionNo={versionNo}
                            />
                        )}

                        {canDownloadMarkers && (
                            <Button
                                type="button"
                                variant="ghost"
                                size="icon-sm"
                                aria-label={
                                    downloadingMarkers
                                        ? "Downloading markers"
                                        : "Download markers"
                                }
                                title={
                                    downloadingMarkers
                                        ? "Downloading markers"
                                        : "Download markers"
                                }
                                disabled={downloadingMarkers}
                                onClick={onDownloadMarkers}
                                className="text-brand-muted"
                            >
                                <Download
                                    className={downloadingMarkers ? "animate-pulse" : ""}
                                />
                            </Button>
                        )}

                        <span className="rounded-full bg-brand-canvas px-2 py-0.5 text-xs text-brand-muted">
                            {notes.length}
                        </span>
                    </div>
                </div>

                <p className="mt-2 text-xs text-brand-muted">
                    Select a timestamp to jump to that moment.
                </p>
            </div>

            <div className="min-h-0 max-h-120 flex-1 overflow-y-auto p-3">
                {loading ? (
                    <p
                        role="status"
                        className="py-8 text-center text-sm text-brand-muted"
                    >
                        Loading notes…
                    </p>
                ) : notes.length === 0 ? (
                    <div className="rounded-lg border border-dashed border-brand-line bg-brand-canvas px-4 py-8 text-center">
                        <MessageSquare className="mx-auto mb-3 size-6 text-brand-muted" />
                        <p className="text-sm font-medium text-brand">
                            No comments yet
                        </p>
                        <p className="mt-1 text-xs text-brand-muted">
                            Pause the video to leave your first note.
                        </p>
                    </div>
                ) : (
                    <div className="space-y-2">
                        {notes.map((item, index) => (
                            <article
                                key={item.id ?? index}
                                className="rounded-lg border border-brand-line bg-white"
                            >
                                <div className="flex items-start gap-2 p-2">
                                    <div className="min-w-0 flex-1">
                                        <div className="mb-1 flex items-center gap-2">
                                            <div className="inline-flex min-w-0 items-center gap-1.5">
                                                <span
                                                    role="img"
                                                    aria-label={`Marker color ${item.color || "#4f46e5"}`}
                                                    title={`Marker color ${item.color || "#4f46e5"}`}
                                                    className="size-2.5 shrink-0 rounded-full ring-1 ring-black/10"
                                                    style={{
                                                        backgroundColor: item.color || "#4f46e5",
                                                    }}
                                                />
                                                <button
                                                    type="button"
                                                    onClick={() => onJumpToNote(item)}
                                                    onPointerEnter={() => onHoverNote(item)}
                                                    onPointerLeave={() => onHoverNote(null)}
                                                    onFocus={() => onHoverNote(item)}
                                                    onBlur={() => onHoverNote(null)}
                                                    className="inline-flex shrink-0 items-center gap-1.5 rounded-md bg-brand-canvas px-2 py-1 font-mono text-xs font-semibold text-brand-link hover:underline focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-brand-link"
                                                >
                                                    <Clock3 className="size-3" />
                                                    {formatTime(item.timeStamp)}
                                                </button>
                                            </div>

                                            <span
                                                className={`ml-auto rounded-full px-2 py-0.5 text-[11px] font-medium ${
                                                    item.published
                                                        ? "bg-green-50 text-green-700"
                                                        : "bg-amber-50 text-amber-700"
                                                }`}
                                            >
                                                {item.published ? "Published" : "Draft"}
                                            </span>
                                        </div>

                                        <p className="mb-0.5 text-xs font-semibold text-brand">
                                            {item.authorName || "Unknown user"}
                                        </p>

                                        <p className="whitespace-pre-wrap break-words text-xs leading-snug text-brand">
                                            {item.comment}
                                        </p>
                                    </div>

                                    <div className="flex shrink-0 flex-col gap-1">
                                        {!item.published && item.id && (
                                            <Button
                                                type="button"
                                                variant="ghost"
                                                size="icon-sm"
                                                aria-label={
                                                    publishingId === item.id
                                                        ? "Publishing note"
                                                        : "Publish note"
                                                }
                                                title={
                                                    publishingId === item.id
                                                        ? "Publishing note"
                                                        : "Publish note"
                                                }
                                                disabled={
                                                    publishingId !== null || deletingId !== null
                                                }
                                                onClick={() => {
                                                    if (item.id) onPublishNote(item.id)
                                                }}
                                                className="text-brand-muted"
                                            >
                                                <Send
                                                    className={
                                                        publishingId === item.id
                                                            ? "animate-pulse"
                                                            : ""
                                                    }
                                                />
                                            </Button>
                                        )}

                                        {item.id &&
                                            item.authorName?.toLowerCase() ===
                                                currentUserEmail.toLowerCase() && (
                                                <Button
                                                    type="button"
                                                    variant="ghost"
                                                    size="icon-sm"
                                                    aria-label={`Delete note at ${formatTime(item.timeStamp)}`}
                                                    title="Delete note"
                                                    disabled={deletingId !== null}
                                                    onClick={() => {
                                                        if (item.id) onDeleteNote(item.id)
                                                    }}
                                                    className="text-brand-muted hover:bg-red-50 hover:text-red-600"
                                                >
                                                    <Trash2
                                                        className={
                                                            deletingId === item.id
                                                                ? "animate-pulse"
                                                                : ""
                                                        }
                                                    />
                                                </Button>
                                            )}
                                    </div>
                                </div>
                            </article>
                        ))}
                    </div>
                )}
            </div>

            <div className="border-t border-brand-line bg-brand-canvas p-4">
                <div className="mb-3 flex items-center justify-between gap-2">
                    <label
                        htmlFor="video-note"
                        className="flex items-center gap-1.5 text-xs font-semibold text-brand"
                    >
                        <span aria-live="polite">
                            {isPlaying ? "Pause to add a comment" : "Add a timestamp comment"}
                        </span>
                    </label>

                    <span className="rounded-md border border-brand-line bg-white px-2 py-1 font-mono text-xs text-brand-link">
                        {formatTime(currentTime)}
                    </span>
                </div>

                <fieldset disabled={isPlaying || saving || loading}>
                    <textarea
                        id="video-note"
                        rows={3}
                        placeholder="What should the editor know?"
                        value={note.text}
                        onChange={(event) =>
                            setNote((previous) => ({
                                ...previous,
                                text: event.target.value,
                            }))
                        }
                        className="w-full resize-y rounded-lg border border-brand-line bg-white p-3 text-sm text-brand outline-none transition-colors placeholder:text-brand-muted focus:border-brand-link focus:ring-2 focus:ring-brand-link/15 disabled:cursor-not-allowed disabled:opacity-60"
                    />

                    <div
                        role="group"
                        aria-label="Note marker color"
                        className="mt-3 flex items-center gap-2"
                    >
                        {NOTE_COLORS.map((color) => (
                            <button
                                key={color.value}
                                type="button"
                                aria-label={color.name}
                                aria-pressed={note.color === color.value}
                                onClick={() =>
                                    setNote((previous) => ({
                                        ...previous,
                                        color: color.value,
                                    }))
                                }
                                className={`size-6 rounded-full border-2 transition-transform hover:scale-110 focus-visible:outline-2 focus-visible:outline-offset-4 focus-visible:outline-brand-link disabled:cursor-not-allowed disabled:opacity-50 ${
                                    note.color === color.value
                                        ? "border-white ring-2 ring-brand"
                                        : "border-transparent"
                                }`}
                                style={{ backgroundColor: color.value }}
                            />
                        ))}
                    </div>

                    <div className="mt-3 flex items-center justify-between gap-3">
                        <label className="flex items-center gap-2 text-xs text-brand-muted">
                            <input
                                type="checkbox"
                                checked={note.isDraft}
                                onChange={(event) =>
                                    setNote((previous) => ({
                                        ...previous,
                                        isDraft: event.target.checked,
                                    }))
                                }
                                className="size-4 accent-brand-link"
                            />
                            Save as draft instead
                        </label>

                        <Button
                            type="button"
                            onClick={() => void submitNote()}
                            disabled={!note.text.trim() || saving || isPlaying || loading}
                            className="gap-2 bg-brand px-3 text-brand-accent hover:bg-brand-hover"
                        >
                            <Plus className="size-4" />
                            {saving ? "Saving…" : note.isDraft ? "Save draft" : "Publish"}
                        </Button>
                    </div>
                </fieldset>

                {error && (
                    <p role="alert" className="mt-3 text-sm text-red-600">
                        {error}
                    </p>
                )}
            </div>
        </aside>
    )
}
