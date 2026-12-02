import type { RefObject } from "react"
import { Clock3 } from "lucide-react"

import type { Note } from "@/types/note"

function formatTime(seconds: number) {
  const value = Math.max(0, Math.floor(seconds))
  const minutes = Math.floor(value / 60)
  return `${minutes}:${String(value % 60).padStart(2, "0")}`
}

type VideoPlayerProps = {
    projectId: string
    versionNo: number
    videoRef: RefObject<HTMLVideoElement | null>
    currentTime: number
    duration: number
    notes: Note[]
    hoveredNote: Note | null
    onDurationChange: (duration: number) => void
    onTimeChange: (time: number) => void
    onPlaybackChange: (isPlaying: boolean) => void
    onJumpToNote: (note: Note) => void
    onHoverNote: (note: Note | null) => void
}

export default function VideoPlayer({
    projectId,
    versionNo,
    videoRef,
    currentTime,
    duration,
    notes,
    hoveredNote,
    onDurationChange,
    onTimeChange,
    onPlaybackChange,
    onJumpToNote,
    onHoverNote,
}: VideoPlayerProps) {
    return (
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
                        onDurationChange(Number.isFinite(value) ? value : 0)
                    }}
                    onTimeUpdate={(event) =>
                        onTimeChange(event.currentTarget.currentTime)
                    }
                    onPlay={() => onPlaybackChange(true)}
                    onPause={() => onPlaybackChange(false)}
                    onEnded={() => onPlaybackChange(false)}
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
                                onClick={() => onJumpToNote(note)}
                                onPointerEnter={() => onHoverNote(note)}
                                onPointerLeave={() => onHoverNote(null)}
                                onFocus={() => onHoverNote(note)}
                                onBlur={() => onHoverNote(null)}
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

                <p className="mt-3 truncate text-xs text-brand-muted" aria-live="polite">
                    {hoveredNote
                        ? `${formatTime(hoveredNote.timeStamp)} · ${hoveredNote.comment}`
                        : "Select a marker to jump to a note."}
                </p>
            </div>
        </section>
    )
}
