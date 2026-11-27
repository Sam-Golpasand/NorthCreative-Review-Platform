import {useEffect, useState} from "react";
import { useRef } from 'react';

type Note = {
  comment: string;
  timeStamp: number;
  color: string;
};

type VideoNotesProps = {
  projectId: string;
  versionNo: number;
};

function VideoNotes({ projectId, versionNo }: VideoNotesProps) {
  const [text, setText] = useState("");
  const [notes, setNotes] = useState<Note[]>([]);
  const ref = useRef<HTMLVideoElement>(null);
  const [isPlaying, setIsPlaying] = useState(false);
  const [hoveredNote, setHoveredNote] = useState<Note | null>(null);  const duration = ref.current?.duration ?? 0;
  const [noteColor, setNoteColor] = useState("#4f46e5");

  useEffect(() => {
    async function loadNotes() {
      const response = await fetch(
          `/api/projects/${projectId}/versions/${versionNo}/notes`
      );

      if (!response.ok) {
        console.error("Failed to load notes");
        return;
      }

      const data = await response.json();

      setNotes(data.map((note: Note) => ({
        ...note,
        timeStamp: note.timeStamp / 1000,
      })));
    }

    loadNotes().catch(console.error);
  }, [projectId, versionNo]);

  async function saveNote() {
    if (!ref.current || !text.trim()) return;

    const newNote = {
        comment: text,
        timeStamp: ref.current.currentTime,
        color: noteColor
      };

      const response = await fetch(`/api/projects/${projectId}/versions/${versionNo}/notes`, {
        method: "POST",
        headers: { "Content-Type": "application/json" },
        body: JSON.stringify(newNote)
      });

      if (!response.ok) {
        console.error("Failed to save note:", response.statusText);
      } else {
        setNotes([...notes, newNote]);
        setText("");
        console.log("Note saved successfully");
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

export default VideoNotes;