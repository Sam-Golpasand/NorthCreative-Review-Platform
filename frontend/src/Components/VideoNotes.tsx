import { useState } from "react";
import { useRef } from 'react';

type Note = {
  note: string;
  timestamp: number;
};

function VideoNotes() {
  const [text, setText] = useState("");
  const [notes, setNotes] = useState<Note[]>([]);
  const ref = useRef<HTMLVideoElement>(null);
  
  function saveNote() {
    if (!ref.current) return;

    const newnote = {
        note: text,
        timestamp: ref.current.currentTime
      };

      setNotes([...notes, newnote]);
      setText("");
    }

  return (
  <>
    <video id="video"
      controls
      width={480}
      ref={ref}
      src="https://interactive-examples.mdn.mozilla.net/media/cc0-videos/flower.mp4"
    />
    
    <textarea
      placeholder="Write a note..."
      value={
        text
      }

      onChange={
        (event) => setText(event.target.value)
      }
    />

    <button onClick={saveNote}>Save Note</button>

    <div className="notes-list">
    {notes.map((savedNote, index) => (
        <button
          className="note-button"
          key={index}
          onClick={() => {
            if (ref.current) {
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