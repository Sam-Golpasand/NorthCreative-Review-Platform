import { useEffect, useRef, useState } from "react"
import {Clock3, MessageSquare, Plus, Trash2} from "lucide-react"

import {
    createNote,
    deleteNotes,
    getNotesForProject,
    publishNote,
} from "@/api/notes"
import { Button } from "@/components/ui/button"
import { type Note, NOTE_COLORS } from "@/types/note"
import {isAxiosError} from "axios";

function formatTime(seconds: number) {
  const value = Math.max(0, Math.floor(seconds))
  const minutes = Math.floor(value / 60)
  return `${minutes}:${String(value % 60).padStart(2, "0")}`
}


export default function VideoPlayer({projectId, versionNo, }: {projectId: string, versionNo: number}) {

    const videoRef = useRef<HTMLVideoElement>(null)

    const [note, setNote] = useState<{text: string, isDraft: boolean, color: string}>({
        text: "",
        isDraft: false,
        color: "#4f46e5",
    })

    const [notes, setNotes] = useState<Note[]>([])
    const [currentTime, setCurrentTime] = useState(0)
    const [duration, setDuration] = useState(0)
    const [isPlaying, setIsPlaying] = useState(false)
    const [saving, setSaving] = useState(false)
    const [loading, setLoading] = useState(true)
    const [error, setError] = useState<string | null>(null)
    const [hoveredNote, setHoveredNote] = useState<Note | null>(null)
    const [publishingId, setPublishingId] = useState<string | null>(null)

  useEffect(() => {
    let cancelled = false

    setLoading(true)
    setError(null)
    setNotes([])
    setCurrentTime(0)
    setDuration(0)
    setHoveredNote(null)

    getNotesForProject(projectId, versionNo)
        .then((data) => {
          if (cancelled) return

          setNotes(
              data
                  .map((note: Note) => ({
                    ...note,
                    timeStamp: note.timeStamp / 1000,
                  }))
                  .sort((a, b) => a.timeStamp - b.timeStamp),
          )
        })
        .catch(() => {
          if (!cancelled) setError("Could not load notes. Try refreshing.")
        })
        .finally(() => {
          if (!cancelled) setLoading(false)
        })

    return () => {
      cancelled = true
    }
  }, [projectId, versionNo])
    const [deletingId, setDeletingId] = useState<string | null>(null)

  async function saveNote() {
    if (!videoRef.current || !note.text.trim() || saving) return
      const newNote: Note = {
          id: null,
          comment: note.text.trim(),
          timeStamp: videoRef.current.currentTime,
          noteDuration: 0,
          color: note.color,
          published: !note.isDraft
      }

    setSaving(true)
    setError(null)

    try {
        await createNote(projectId, versionNo, newNote)
        setNote((previous) => ({ ...previous, text: "" }))

        const savedNotes = await getNotesForProject(projectId, versionNo)

        setNotes(
            savedNotes
                .map((note) => ({
                    ...note,
                    timeStamp: note.timeStamp / 1000,
                }))
                .sort((a, b) => a.timeStamp - b.timeStamp),
        )
    } catch {
      setError("Could not save your note. Please try again.")
    } finally {
      setSaving(false)
    }
  }

  function jumpToNote(note: Note) {
    if (!videoRef.current) return

    videoRef.current.currentTime = note.timeStamp
    setCurrentTime(note.timeStamp)
  }

    async function handlePublish(noteId: string) {
        if (publishingId) return

        setPublishingId(noteId)
        setError(null)

        try {
            await publishNote(projectId, versionNo, noteId)

            setNotes((previous) =>
                previous.map((note) =>
                    note.id === noteId
                        ? { ...note, published: true }
                        : note,
                ),
            )
        } catch {
            setError("Could not publish the note. Please try again.")
        } finally {
            setPublishingId(null)
        }
    }

    async function deleteNote(noteId: string) {
        if (deletingId) return

        setDeletingId(noteId)
        setError(null)

        try {
            await deleteNotes(projectId, versionNo, noteId)

            setNotes((previous) =>
                previous.filter((note) => note.id !== noteId),
            )

            setHoveredNote((previous) =>
                previous?.id === noteId ? null : previous,
            )
        } catch (error) {
            if (isAxiosError(error)) {
                if (error.response?.status === 403) {
                    setError("You can only delete your own notes.")
                } else if (error.response?.status === 404) {
                    setError("This note no longer exists.")
                } else {
                    setError("Could not delete the note. Please try again.")
                }
            } else {
                setError("An unexpected error occurred.")
            }
        } finally {
            setDeletingId(null)
        }
    }

    return (
        <div className="grid min-w-0 grid-cols-1 items-start gap-5 xl:grid-cols-[minmax(0,2fr)_minmax(320px,1fr)]">
            {/* Left: video and timeline */}
            <section className="min-w-0 overflow-hidden rounded-xl border border-brand-line bg-white shadow-sm">
                <div className="bg-black">
                    <video
                        key={`${projectId}-${versionNo}`}
                        ref={videoRef}
                        controls
                        playsInline
                        preload="metadata"
                        aria-label={`Project video, version ${versionNo}`}
                        className="aspect-video w-full"
                        src={`/api/projects/${projectId}/versions/${versionNo}/video`}
                        onLoadedMetadata={(event) => {
                            const value = event.currentTarget.duration
                            setDuration(Number.isFinite(value) ? value : 0)
                        }}
                        onTimeUpdate={(event) =>
                            setCurrentTime(event.currentTarget.currentTime)
                        }
                        onPlay={() => setIsPlaying(true)}
                        onPause={() => setIsPlaying(false)}
                        onEnded={() => setIsPlaying(false)}
                    />
                </div>

                <div className="bg-brand-canvas px-5 py-4">
                    <div className="mb-3 flex items-center justify-between text-xs text-brand-muted">
          <span className="flex items-center gap-1.5">
            <Clock3 className="size-3.5" />
              {formatTime(currentTime)}
              <span className="opacity-50">/</span>
              {formatTime(duration)}
          </span>

                        <span>Version {versionNo}</span>
                    </div>

                    <div className="relative mx-2 h-2 rounded-full bg-brand-line">
                        <div
                            className="h-full rounded-full bg-brand-link"
                            style={{
                                width: `${duration > 0 ? (currentTime / duration) * 100 : 0}%`,
                            }}
                        />

                        {duration > 0 &&
                            notes.map((note, index) => (
                                <button
                                    key={note.id ?? index}
                                    type="button"
                                    aria-label={`Jump to note at ${formatTime(note.timeStamp)}`}
                                    onClick={() => jumpToNote(note)}
                                    onPointerEnter={() => setHoveredNote(note)}
                                    onPointerLeave={() => setHoveredNote(null)}
                                    onFocus={() => setHoveredNote(note)}
                                    onBlur={() => setHoveredNote(null)}
                                    className="absolute top-1/2 size-3.5 -translate-x-1/2 -translate-y-1/2 rounded-full border-2 border-white shadow-sm transition-transform hover:scale-125 focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-brand-link"
                                    style={{
                                        left: `${Math.min(
                                            100,
                                            Math.max(0, (note.timeStamp / duration) * 100),
                                        )}%`,
                                        backgroundColor: note.color || "#4f46e5",
                                    }}
                                />
                            ))}
                    </div>

                    <p
                        className="mt-3 truncate text-xs text-brand-muted"
                        aria-live="polite"
                    >
                        {hoveredNote
                            ? `${formatTime(hoveredNote.timeStamp)} · ${hoveredNote.comment}`
                            : "Select a marker to jump to a note."}
                    </p>
                </div>
            </section>

            {/* Right: comments and composer */}
            <aside className="flex min-h-100 min-w-0 flex-col overflow-hidden rounded-xl border border-brand-line bg-white shadow-sm">
                {/* Header */}
                <div className="border-b border-brand-line p-5">
                    <div className="flex items-center gap-2">
                        <MessageSquare className="size-4 text-brand-link" />

                        <h2 className="text-sm font-semibold text-brand">
                            Review comments
                        </h2>

                        <span className="ml-auto rounded-full bg-brand-canvas px-2 py-0.5 text-xs text-brand-muted">
            {notes.length}
          </span>
                    </div>

                    <p className="mt-2 text-xs text-brand-muted">
                        Select a timestamp to jump to that moment.
                    </p>
                </div>

                {/* Scrollable comments */}
                <div className="max-h-120 flex-1 overflow-y-auto p-3">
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
                            {notes.map((note, index) => (
                                <article
                                    key={note.id ?? index}
                                    className="overflow-hidden rounded-lg border border-brand-line bg-white"
                                >
                                    <div
                                        className="h-1"
                                        style={{
                                            backgroundColor: note.color || "#4f46e5",
                                        }}
                                    />

                                    <div className="p-2">
                                        <div className="mb-1 flex items-center justify-between gap-2">
                                            <button
                                                type="button"
                                                onClick={() => jumpToNote(note)}
                                                onPointerEnter={() => setHoveredNote(note)}
                                                onPointerLeave={() => setHoveredNote(null)}
                                                onFocus={() => setHoveredNote(note)}
                                                onBlur={() => setHoveredNote(null)}
                                                className="inline-flex items-center gap-1.5 rounded-md bg-brand-canvas px-2 py-1 font-mono text-xs font-semibold text-brand-link hover:underline focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-brand-link"
                                            >
                                                <Clock3 className="size-3" />
                                                {formatTime(note.timeStamp)}
                                            </button>

                                            <span
                                                className={`rounded-full px-2 py-0.5 text-[11px] font-medium ${
                                                    note.published
                                                        ? "bg-green-50 text-green-700"
                                                        : "bg-amber-50 text-amber-700"
                                                }`}
                                            >
                      {note.published ? "Published" : "Draft"}
                    </span>
                                        </div>

                                        <p className="mb-0.5 text-xs font-semibold text-brand">
                                            {note.authorName || "Unknown user"}
                                        </p>
                                        
                                        <p className="whitespace-pre-wrap break-words text-xs leading-snug text-brand">
                                            {note.comment}
                                        </p>

                                        <div className="mt-2 flex items-center justify-end gap-2 border-t border-brand-line pt-1.5">
                                            {!note.published && note.id && (
                                                <Button
                                                    type="button"
                                                    variant="outline"
                                                    disabled={
                                                        publishingId !== null || deletingId !== null
                                                    }
                                                    onClick={() => {
                                                        if (note.id) void handlePublish(note.id)
                                                    }}
                                                    className="h-8 px-3 text-xs"
                                                >
                                                    {publishingId === note.id
                                                        ? "Publishing…"
                                                        : "Publish"}
                                                </Button>
                                            )}

                                            <button
                                                type="button"
                                                aria-label={`Delete note at ${formatTime(note.timeStamp)}`}
                                                title={
                                                    note.id
                                                        ? "Delete note"
                                                        : "Refresh to delete this note"
                                                }
                                                disabled={!note.id || deletingId !== null}
                                                onClick={() => {
                                                    if (note.id) void deleteNote(note.id)
                                                }}
                                                className="rounded-md p-2 text-brand-muted transition-colors hover:bg-red-50 hover:text-red-600 focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-red-600 disabled:cursor-not-allowed disabled:opacity-40"
                                            >
                                                <Trash2
                                                    className={`size-4 ${
                                                        deletingId === note.id ? "animate-pulse" : ""
                                                    }`}
                                                />
                                            </button>
                                        </div>
                                    </div>
                                </article>
                            ))}
                        </div>
                    )}
                </div>

                {/* Comment composer */}
                <div className="border-t border-brand-line bg-brand-canvas p-4">
                    <div className="mb-3 flex items-center justify-between gap-2">
                        <label
                            htmlFor="video-note"
                            className="text-xs font-semibold text-brand"
                        >
                            Add a timestamp comment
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
                  setNote((previous) => ({ ...previous, text: event.target.value }))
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
                                onClick={saveNote}
                                disabled={!note.text.trim() || saving || isPlaying || loading}
                                className="gap-2 bg-brand px-3 text-brand-accent hover:bg-brand-hover"
                            >
                                <Plus className="size-4" />
                                {saving ? "Saving…" : note.isDraft ? "Save draft" : "Publish"}
                            </Button>
                        </div>
                    </fieldset>

                    {isPlaying && (
                        <p className="mt-3 text-xs text-brand-muted">
                            Pause the video to add a comment.
                        </p>
                    )}

                    {error && (
                        <p role="alert" className="mt-3 text-sm text-red-600">
                            {error}
                        </p>
                    )}
                </div>
            </aside>
        </div>
    )
}