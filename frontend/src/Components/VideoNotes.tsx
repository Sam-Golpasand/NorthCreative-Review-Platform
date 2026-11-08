import { useState } from "react";
import { useRef } from 'react';

type Note = {
  note: string;
  timestamp: number;
  color: string;
};

function VideoNotes() {
  const [text, setText] = useState("");
  const [notes, setNotes] = useState<Note[]>([]);
  const ref = useRef<HTMLVideoElement>(null);
  const [isPlaying, setIsPlaying] = useState(false);
  const [hoveredNote, setHoveredNote] = useState<Note | null>(null);  const duration = ref.current?.duration ?? 0;
  const [noteColor, setNoteColor] = useState("#4f46e5");
  
  function saveNote() {
    if (!ref.current || !text.trim()) return;

    const newnote = {
        note: text,
        timestamp: ref.current.currentTime,
        color: noteColor
      };

      setNotes([...notes, newnote]);
      setText("");
    }

  return (
  <>
  <div className="relative w-full max-w-[480px]">
    <video id="video"
      controls
      width={480}
      ref={ref}
      src="https://interactive-examples.mdn.mozilla.net/media/cc0-videos/flower.mp4"
      
      onPlay={() => setIsPlaying(true)}
      onPause={() => setIsPlaying(false)}
      onEnded={() => setIsPlaying(false)}
    />
    
    <div className="pointer-events-none absolute inset-x-[16px] bottom-[22px] h-0">
  {hoveredNote !== null && Number.isFinite(duration) && duration > 0 && (
    <span
      aria-hidden="true"
      className="absolute top-0 h-3 w-3 -translate-x-1/2 -translate-y-1/2 rounded-full bg-indigo-600"
      style={{
        left: `${(hoveredNote.timestamp / duration) * 100}%`,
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
              ref.current.currentTime = savedNote.timestamp;
            }
          }}
          >
            {savedNote.timestamp.toFixed(2)}s — {savedNote.note}
        </button>
    ))}
</div>
    </>
);
}

export default VideoNotes;