import { useEffect, useRef, useState } from "react"
import { isAxiosError } from "axios"

import {
    createNote,
    deleteNotes,
    getNotesForProject,
    publishNote,
} from "@/api/notes"
import { fetchProjectMarkers } from "@/api/project"
import ProjectComments from "@/components/ProjectComments"
import ProjectMembers from "@/components/ProjectMembers"
import VideoPlayer from "@/components/VideoPlayer"
import type { Note } from "@/types/note"
import type { ProjectMember } from "@/types/project"
import { getErrorMessage, showErrorToast } from "@/utils/toast"

function toDisplayNotes(notes: Note[]) {
    return notes
        .map((note) => ({
            ...note,
            timeStamp: note.timeStamp / 1000,
        }))
        .sort((a, b) => a.timeStamp - b.timeStamp)
}

type ProjectReviewProps = {
    projectId: string
    versionNo: number
    members: ProjectMember[]
    currentUserEmail: string
    canInvite?: boolean
    canDownloadMarkers?: boolean
    canUploadMarkers?: boolean
}

export default function ProjectReview({
    projectId,
    versionNo,
    members,
    currentUserEmail,
    canInvite = false,
    canDownloadMarkers = false,
    canUploadMarkers = false,
}: ProjectReviewProps) {
    const videoRef = useRef<HTMLVideoElement>(null)
    const [notes, setNotes] = useState<Note[]>([])
    const [currentTime, setCurrentTime] = useState(0)
    const [duration, setDuration] = useState(0)
    const [isPlaying, setIsPlaying] = useState(false)
    const [saving, setSaving] = useState(false)
    const [loading, setLoading] = useState(true)
    const [error, setError] = useState<string | null>(null)
    const [hoveredNote, setHoveredNote] = useState<Note | null>(null)
    const [publishingId, setPublishingId] = useState<string | null>(null)
    const [deletingId, setDeletingId] = useState<string | null>(null)
    const [downloadingMarkers, setDownloadingMarkers] = useState(false)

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
                if (!cancelled) setNotes(toDisplayNotes(data))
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

    async function saveNote(text: string, color: string, isDraft: boolean) {
        if (!videoRef.current || !text.trim() || saving) return false

        const newNote: Note = {
            id: null,
            comment: text.trim(),
            timeStamp: videoRef.current.currentTime,
            noteDuration: 0,
            color,
            published: !isDraft,
        }

        setSaving(true)
        setError(null)

        try {
            await createNote(projectId, versionNo, newNote)
            const savedNotes = await getNotesForProject(projectId, versionNo)
            setNotes(toDisplayNotes(savedNotes))
            return true
        } catch {
            setError("Could not save your note. Please try again.")
            return false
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
                    note.id === noteId ? { ...note, published: true } : note,
                ),
            )
        } catch {
            setError("Could not publish the note. Please try again.")
        } finally {
            setPublishingId(null)
        }
    }

    async function handleDelete(noteId: string) {
        if (deletingId) return

        setDeletingId(noteId)
        setError(null)

        try {
            await deleteNotes(projectId, versionNo, noteId)
            setNotes((previous) => previous.filter((note) => note.id !== noteId))
            setHoveredNote((previous) =>
                previous?.id === noteId ? null : previous,
            )
        } catch (requestError) {
            if (isAxiosError(requestError)) {
                if (requestError.response?.status === 403) {
                    setError("You can only delete your own notes.")
                } else if (requestError.response?.status === 404) {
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

    async function handleDownloadMarkers() {
        if (downloadingMarkers) return

        setDownloadingMarkers(true)

        try {
            const blob = await fetchProjectMarkers(projectId, versionNo)
            const url = window.URL.createObjectURL(blob)
            const link = document.createElement("a")
            link.href = url
            link.download = `markers-v${versionNo}.fcpxml`
            document.body.append(link)
            link.click()
            link.remove()
            window.setTimeout(() => window.URL.revokeObjectURL(url), 1000)
        } catch (requestError) {
            console.error("Failed to download markers:", requestError)
            showErrorToast(
                "Couldn't download markers",
                getErrorMessage(requestError, "Please try again."),
            )
        } finally {
            setDownloadingMarkers(false)
        }
    }

    return (
        <div className="grid min-w-0 grid-cols-1 items-start gap-5 xl:grid-cols-[minmax(0,1fr)_360px]">
            <div className="min-w-0 space-y-4">
                <VideoPlayer
                    projectId={projectId}
                    versionNo={versionNo}
                    videoRef={videoRef}
                    currentTime={currentTime}
                    duration={duration}
                    isPlaying={isPlaying}
                    notes={notes}
                    hoveredNote={hoveredNote}
                    onDurationChange={setDuration}
                    onTimeChange={setCurrentTime}
                    onPlaybackChange={setIsPlaying}
                    onJumpToNote={jumpToNote}
                    onHoverNote={setHoveredNote}
                />
                <ProjectMembers
                    members={members}
                    inviteProjectId={canInvite ? projectId : undefined}
                />
            </div>

            <ProjectComments
                projectId={projectId}
                versionNo={versionNo}
                currentUserEmail={currentUserEmail}
                notes={notes}
                currentTime={currentTime}
                isPlaying={isPlaying}
                saving={saving}
                loading={loading}
                error={error}
                publishingId={publishingId}
                deletingId={deletingId}
                canDownloadMarkers={canDownloadMarkers}
                canUploadMarkers={canUploadMarkers}
                downloadingMarkers={downloadingMarkers}
                onCreateNote={saveNote}
                onJumpToNote={jumpToNote}
                onHoverNote={setHoveredNote}
                onPublishNote={(noteId) => void handlePublish(noteId)}
                onDeleteNote={(noteId) => void handleDelete(noteId)}
                onDownloadMarkers={() => void handleDownloadMarkers()}
            />
        </div>
    )
}
