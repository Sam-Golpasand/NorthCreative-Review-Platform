import { useEffect, useState, type RefObject } from "react"
import {
    Clock3,
    Maximize,
    Pause,
    Play,
    Volume2,
    VolumeX,
} from "lucide-react"

import { Button } from "@/components/ui/button"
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
    isPlaying: boolean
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
    isPlaying,
    notes,
    hoveredNote,
    onDurationChange,
    onTimeChange,
    onPlaybackChange,
    onJumpToNote,
    onHoverNote,
}: VideoPlayerProps) {
    const [isFullscreen, setIsFullscreen] = useState(false)
    const [volume, setVolume] = useState(1)
    const [isMuted, setIsMuted] = useState(false)
    const [controlError, setControlError] = useState<string | null>(null)

    useEffect(() => {
        function handleFullscreenChange() {
            setIsFullscreen(document.fullscreenElement === videoRef.current)
        }

        document.addEventListener("fullscreenchange", handleFullscreenChange)
        return () =>
            document.removeEventListener("fullscreenchange", handleFullscreenChange)
    }, [videoRef])

    useEffect(() => {
        if (!videoRef.current) return

        videoRef.current.volume = volume
        videoRef.current.muted = isMuted
    }, [isMuted, videoRef, volume])

    async function toggleFullscreen() {
        const video = videoRef.current
        if (!video) return

        setControlError(null)

        try {
            if (document.fullscreenElement) {
                await document.exitFullscreen()
                return
            }

            video.controls = true
            await video.requestFullscreen()
        } catch {
            video.controls = false
            setControlError("Could not change fullscreen mode.")
        }
    }

    function togglePlayback() {
        const video = videoRef.current
        if (!video) return

        if (video.paused) {
            void video.play().catch(() => {
                setControlError("Could not start video playback.")
            })
        } else {
            video.pause()
        }
    }

    function seekTo(time: number) {
        const nextTime = Math.min(Math.max(0, time), duration)
        if (videoRef.current) videoRef.current.currentTime = nextTime
        onTimeChange(nextTime)
    }

    function changeVolume(value: number) {
        setVolume(value)
        setIsMuted(value === 0)
    }

    function toggleMute() {
        if (isMuted || volume === 0) {
            if (volume === 0) setVolume(1)
            setIsMuted(false)
        } else {
            setIsMuted(true)
        }
    }

    const isVolumeMuted = isMuted || volume === 0

    return (
        <section className="min-w-0 overflow-hidden rounded-xl border border-brand-line bg-white shadow-sm">
            <div className="bg-black">
                <video
                    key={`${projectId}-${versionNo}`}
                    ref={videoRef}
                    controls={isFullscreen}
                    playsInline
                    preload="metadata"
                    aria-label={`Project video, version ${versionNo}`}
                    className="aspect-video w-full cursor-pointer"
                    src={`/api/projects/${projectId}/versions/${versionNo}/video`}
                    onClick={() => {
                        if (!isFullscreen) togglePlayback()
                    }}
                    onLoadedMetadata={(event) => {
                        const value = event.currentTarget.duration
                        onDurationChange(Number.isFinite(value) ? value : 0)
                    }}
                    onTimeUpdate={(event) =>
                        onTimeChange(event.currentTarget.currentTime)
                    }
                    onVolumeChange={(event) => {
                        setVolume(event.currentTarget.volume)
                        setIsMuted(event.currentTarget.muted)
                    }}
                    onPlay={() => {
                        setControlError(null)
                        onPlaybackChange(true)
                    }}
                    onPause={() => onPlaybackChange(false)}
                    onEnded={() => onPlaybackChange(false)}
                />
            </div>

            {!isFullscreen && (
                <div className="bg-brand-canvas px-4 py-3">
                    <div className="flex items-center gap-3">
                        <span className="flex shrink-0 items-center gap-1.5 text-xs text-brand-muted">
                            <Clock3 className="size-3.5" />
                            {formatTime(currentTime)}
                            <span className="opacity-50">/</span>
                            {formatTime(duration)}
                        </span>

                        <div className="relative h-6 min-w-0 flex-1">
                            <div className="absolute inset-x-0 top-1/2 h-2 -translate-y-1/2 rounded-full bg-brand-line">
                                <div
                                    className="h-full rounded-full bg-brand-link"
                                    style={{
                                        width: `${duration > 0 ? (currentTime / duration) * 100 : 0}%`,
                                    }}
                                />
                            </div>

                            {duration > 0 && (
                                <div
                                    className="pointer-events-none absolute top-1/2 z-[1] size-3 -translate-x-1/2 -translate-y-1/2 rounded-full border-2 border-white bg-brand-link shadow"
                                    style={{
                                        left: `${Math.min(100, Math.max(0, (currentTime / duration) * 100))}%`,
                                    }}
                                />
                            )}

                            <input
                                type="range"
                                min={0}
                                max={Math.max(1, Math.ceil(duration))}
                                step={1}
                                value={Math.min(currentTime, Math.ceil(duration))}
                                aria-label="Seek video"
                                aria-valuetext={`${formatTime(currentTime)} of ${formatTime(duration)}`}
                                disabled={duration <= 0}
                                onChange={(event) => seekTo(Number(event.currentTarget.value))}
                                className="absolute inset-0 z-10 h-full w-full cursor-pointer opacity-0 disabled:cursor-not-allowed"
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
                                        className="absolute top-1/2 z-20 size-3.5 -translate-x-1/2 -translate-y-1/2 rounded-full border-2 border-white shadow-sm transition-transform hover:scale-125 focus-visible:outline-2 focus-visible:outline-offset-2 focus-visible:outline-brand-link"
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
                    </div>

                    <div className="mt-1.5 flex items-center gap-2">
                        <Button
                            type="button"
                            variant="ghost"
                            size="icon-sm"
                            aria-label={isPlaying ? "Pause video" : "Play video"}
                            title={isPlaying ? "Pause video" : "Play video"}
                            onClick={togglePlayback}
                            className="text-brand-muted"
                        >
                            {isPlaying ? <Pause /> : <Play />}
                        </Button>

                        <div className="relative z-10 flex h-8 items-center gap-1">
                            <Button
                                type="button"
                                variant="ghost"
                                size="icon-sm"
                                aria-label={isVolumeMuted ? "Unmute video" : "Mute video"}
                                title={isVolumeMuted ? "Unmute video" : "Mute video"}
                                onClick={toggleMute}
                                className="text-brand-muted"
                            >
                                {isVolumeMuted ? <VolumeX /> : <Volume2 />}
                            </Button>

                            <input
                                type="range"
                                min={0}
                                max={1}
                                step={0.05}
                                value={isVolumeMuted ? 0 : volume}
                                aria-label="Volume"
                                onChange={(event) =>
                                    changeVolume(Number(event.currentTarget.value))
                                }
                                className="relative z-10 h-6 w-20 cursor-pointer accent-brand-link"
                            />
                        </div>

                        <Button
                            type="button"
                            variant="ghost"
                            size="icon-sm"
                            aria-label="Enter fullscreen"
                            title="Enter fullscreen"
                            onClick={() => void toggleFullscreen()}
                            className="ml-auto text-brand-muted"
                        >
                            <Maximize />
                        </Button>
                    </div>

                    <p className="mt-1.5 truncate text-xs text-brand-muted" aria-live="polite">
                        {hoveredNote
                            ? `${formatTime(hoveredNote.timeStamp)} · ${hoveredNote.comment}`
                            : "Select a marker to jump to a note."}
                    </p>

                    {controlError && (
                        <p role="alert" className="mt-1.5 text-xs text-red-600">
                            {controlError}
                        </p>
                    )}
                </div>
            )}
        </section>
    )
}
