import { useEffect, useRef, useState } from "react"
import {Clock3, MessageSquare, Plus, Trash2} from "lucide-react"

import { createNote, getNotesForProject } from "@/api/notes"
import { Button } from "@/components/ui/button"
import type { Note } from "@/types/note"

type VideoNotesProps = {
  projectId: string
  versionNo: number
}

const NOTE_COLORS = [
    { name: "Purple", value: "#4f46e5" },
    { name: "Blue", value: "#2563eb" },
    { name: "Green", value: "#16a34a" },
    { name: "Orange", value: "#ea580c" },
    { name: "Red", value: "#dc2626" },
]

function formatTime(seconds: number) {
  const value = Math.max(0, Math.floor(seconds))
  const minutes = Math.floor(value / 60)
  return `${minutes}:${String(value % 60).padStart(2, "0")}`
}

export default function VideoNotes({
                                     projectId,
                                     versionNo,
                                   }: VideoNotesProps) {
  const videoRef = useRef<HTMLVideoElement>(null)

  const [text, setText] = useState("")
  const [notes, setNotes] = useState<Note[]>([])
  const [noteColor, setNoteColor] = useState("#4f46e5")
  const [currentTime, setCurrentTime] = useState(0)
  const [duration, setDuration] = useState(0)
  const [isPlaying, setIsPlaying] = useState(false)
  const [saving, setSaving] = useState(false)
  const [loading, setLoading] = useState(true)
  const [error, setError] = useState<string | null>(null)
  const [hoveredNote, setHoveredNote] = useState<Note | null>(null)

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

    async function deleteNote(noteId: string) {
        if (deletingId) return

        setDeletingId(noteId)
        setError(null)

        try {
            const response = await fetch(
                `/api/projects/${projectId}/versions/${versionNo}/notes/${noteId}`,
                {
                    method: "DELETE",
                    credentials: "include",
                },
            )

            if (!response.ok) {
                throw new Error(
                    response.status === 403
                        ? "You can only delete your own notes."
                        : "Could not delete the note. Please try again.",
                )
            }

            setNotes((previous) => previous.filter((note) => note.id !== noteId))
            setHoveredNote((previous) =>
                previous?.id === noteId ? null : previous,
            )
        } catch (error) {
            setError(
                error instanceof Error ? error.message : "Could not delete the note.",
            )
        } finally {
            setDeletingId(null)
        }
    }

  async function saveNote() {
    if (!videoRef.current || !text.trim() || saving) return

    const newNote: Note = {
      id: "",
      comment: text.trim(),
      timeStamp: videoRef.current.currentTime,
      color: noteColor,
    }

    setSaving(true)
    setError(null)

    try {
        await createNote(projectId, versionNo, newNote)
        setText("")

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

  return (
      <section className="overflow-hidden rounded-xl border border-brand-line bg-white shadow-sm">
        {/* Video */}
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

        {/* Note timeline */}
        <div className="border-b border-brand-line bg-brand-canvas px-5 py-4">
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
                        key={index}
                        type="button"
                        aria-label={`Jump to note at ${formatTime(note.timeStamp)}`}
                        onClick={() => jumpToNote(note)}
                        onPointerEnter={() => setHoveredNote(note)}
                        onPointerLeave={() => setHoveredNote(null)}
                        onFocus={() => setHoveredNote(note)}
                        onBlur={() => setHoveredNote(null)}
                        className="absolute top-1/2 size-3.5 -translate-x-1/2 -translate-y-1/2 rounded-full border-2 border-white shadow-sm transition-transform hover:scale-125 focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-brand-link"
                        style={{
                          left: `${Math.min(100, Math.max(0, (note.timeStamp / duration) * 100))}%`,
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

        {/* Write a note */}
        <div className="border-b border-brand-line p-5">
          <div className="mb-3 flex flex-wrap items-center justify-between gap-2">
            <label
                htmlFor="video-note"
                className="text-sm font-semibold text-brand"
            >
              Add a timestamp note
            </label>

            <span className="rounded-md bg-brand-canvas px-2 py-1 font-mono text-xs text-brand-link">
            {formatTime(currentTime)}
          </span>
          </div>

          <fieldset disabled={isPlaying || saving || loading}>
          <textarea
              id="video-note"
              rows={3}
              placeholder="What should change at this moment?"
              value={text}
              onChange={(event) => setText(event.target.value)}
              className="w-full resize-y rounded-lg border border-brand-line bg-white px-3 py-3 text-sm text-brand outline-none transition-colors placeholder:text-brand-muted focus:border-brand-link focus:ring-2 focus:ring-brand-link/15 disabled:cursor-not-allowed disabled:bg-brand-canvas"
          />

            <div className="mt-3 flex flex-wrap items-center justify-between gap-3">
                <div
                    role="group"
                    aria-label="Note marker color"
                    className="flex items-center gap-2"
                >
                    {NOTE_COLORS.map((color) => (
                        <button
                            key={color.value}
                            type="button"
                            aria-label={color.name}
                            aria-pressed={noteColor === color.value}
                            onClick={() => setNoteColor(color.value)}
                            className={`size-7 rounded-full border-2 transition-transform hover:scale-110 focus-visible:outline-2 focus-visible:outline-offset-4 focus-visible:outline-brand-link disabled:cursor-not-allowed disabled:opacity-50 ${
                                noteColor === color.value
                                    ? "scale-110 border-white ring-2 ring-brand"
                                    : "border-transparent"
                            }`}
                            style={{ backgroundColor: color.value }}
                        />
                    ))}
                </div>

              <Button
                  type="button"
                  onClick={saveNote}
                  disabled={!text.trim() || saving || isPlaying || loading}
                  className="gap-2 bg-brand text-brand-accent hover:bg-brand-hover"
              >
                <Plus className="size-4" />
                {saving ? "Saving…" : "Save note"}
              </Button>
            </div>
          </fieldset>

          {isPlaying && (
              <p className="mt-3 text-xs text-brand-muted">
                Pause the video to add a note at the current timestamp.
              </p>
          )}

          {error && (
              <p role="alert" className="mt-3 text-sm text-red-600">
                {error}
              </p>
          )}
        </div>

        {/* Saved notes */}
        <div className="p-5">
          <div className="mb-4 flex items-center gap-2">
            <MessageSquare className="size-4 text-brand-link" />

            <h2 className="text-sm font-semibold text-brand">
              Timestamp notes
            </h2>

            <span className="rounded-full bg-brand-canvas px-2 py-0.5 text-xs text-brand-muted">
            {notes.length}
          </span>
          </div>

          {loading ? (
              <p role="status" className="py-6 text-center text-sm text-brand-muted">
                Loading notes…
              </p>
          ) : notes.length === 0 ? (
              <div className="rounded-lg border border-dashed border-brand-line bg-brand-canvas px-5 py-8 text-center">
                <MessageSquare className="mx-auto mb-3 size-6 text-brand-muted" />
                <p className="text-sm font-medium text-brand">No notes yet</p>
                <p className="mt-1 text-xs text-brand-muted">
                  Pause the video and add your first timestamp note.
                </p>
              </div>
          ) : (
              <div className="space-y-2">
                  {notes.map((note, index) => (
                      <div
                          key={note.id ?? index}
                          className="flex items-start gap-2 rounded-lg border border-brand-line p-3 transition-colors hover:bg-brand-canvas"
                      >
                          <button
                              type="button"
                              onClick={() => jumpToNote(note)}
                              onPointerEnter={() => setHoveredNote(note)}
                              onPointerLeave={() => setHoveredNote(null)}
                              onFocus={() => setHoveredNote(note)}
                              onBlur={() => setHoveredNote(null)}
                              className="group flex min-w-0 flex-1 items-start gap-3 rounded text-left focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-brand-link"
                          >
      <span
          className="mt-1.5 size-2.5 shrink-0 rounded-full"
          style={{ backgroundColor: note.color || "#4f46e5" }}
      />

                              <span className="min-w-0 flex-1">
        <span className="font-mono text-xs font-semibold text-brand-link group-hover:underline">
          {formatTime(note.timeStamp)}
        </span>

        <span className="mt-1 block whitespace-pre-wrap break-words text-sm leading-relaxed text-brand">
          {note.comment}
        </span>
      </span>
                          </button>

                          <button
                              type="button"
                              aria-label={`Delete note at ${formatTime(note.timeStamp)}`}
                              title={note.id ? "Delete note" : "Refresh to delete this note"}
                              disabled={!note.id || deletingId !== null}
                              onClick={() => {
                                  if (note.id) void deleteNote(note.id)
                              }}
                              className="shrink-0 rounded-md p-2 text-brand-muted transition-colors hover:bg-red-50 hover:text-red-600 focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-red-600 disabled:cursor-not-allowed disabled:opacity-40"
                          >
                              <Trash2
                                  className={`size-4 ${
                                      deletingId === note.id ? "animate-pulse" : ""
                                  }`}
                              />
                          </button>
                      </div>
                  ))}
              </div>
          )}
        </div>
      </section>
  )
}