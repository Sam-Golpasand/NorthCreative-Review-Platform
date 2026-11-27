import { useEffect, useState } from "react";
import { useRef } from 'react';
import type { Note } from "@/types/note";
import { createNote, getNotesForProject } from "@/api/notes";


export default function VideoNotes({ projectId, versionNo }: { projectId: string, versionNo: number }) {
  const [text, setText] = useState("");
  const [notes, setNotes] = useState<Note[]>([]);
  const ref = useRef<HTMLVideoElement>(null);
  const [isPlaying, setIsPlaying] = useState(false);
  const [hoveredNote, setHoveredNote] = useState<Note | null>(null); const duration = ref.current?.duration ?? 0;
  const [noteColor, setNoteColor] = useState("#4f46e5");

  useEffect(() => {
    async function loadNotes() {

      try {
        const data = await getNotesForProject(projectId, versionNo)
        setNotes(data.map((note: Note) => ({
          ...note,
          timeStamp: note.timeStamp / 1000,
        })));
      } catch (error) {
        console.error("Failed to getch notes: ", error)
      }
    }

    loadNotes();
  }, [projectId, versionNo]);

  async function saveNote() {
    if (!ref.current || !text.trim()) return;

    const newNote: Note = {
      comment: text,
      timeStamp: ref.current.currentTime,
      color: noteColor
    };

    try {
      await createNote(projectId, versionNo, newNote);

      setNotes([...notes, newNote]);
      setText("");
    } catch (error) {
      console.error(error);
    }

  }

  return (
    <>
      <div className="relative w-full max-w-120">
        <video id="video"
          controls
          width={480}
          ref={ref}
          src={`/api/projects/${projectId}/versions/${versionNo}/video`}

          onPlay={() => setIsPlaying(true)}
          onPause={() => setIsPlaying(false)}
          onEnded={() => setIsPlaying(false)}
        />

        <div className="pointer-events-none absolute inset-x-4 bottom-5.5 h-0">
          {hoveredNote !== null && Number.isFinite(duration) && duration > 0 && (
            <span
              aria-hidden="true"
              className="absolute top-0 h-3 w-3 -translate-x-1/2 -translate-y-1/2 rounded-full bg-indigo-600"
              style={{
                left: `${(hoveredNote.timeStamp / duration) * 100}%`,
                backgroundColor: hoveredNote.color,
              }}
            />
          )}
        </div>
      </div>

      <fieldset disabled={isPlaying}>
        <textarea
          placeholder="Write a note..."
          value={text}
          onChange={(event) => setText(event.target.value)}
        />

        {/* Color picker range is too wide. Maybe simplify it in future code to make it simpler and more direct */}
        <label>
          Marker Color:
          <input
            type="color"
            value={noteColor}
            onChange={(event) => setNoteColor(event.target.value)}
          />
        </label>

        <button onClick={saveNote}>Save Note</button>
      </fieldset>

      <div className="notes-list">
        {notes.map((savedNote, index) => (
          <button
            className="note-button"
            key={index}
            onPointerEnter={() => setHoveredNote(savedNote)}
            onPointerLeave={() => setHoveredNote(null)}
            onClick={() => {
              if (ref.current && savedNote != null) {
                ref.current.currentTime = savedNote.timeStamp;
              }
            }}
          >
            {savedNote.timeStamp.toFixed(2)}s — {savedNote.comment}
          </button>
        ))}
      </div>
    </>
  );
}
