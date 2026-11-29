export type Note = {
  id: string;
  comment: string;
  timeStamp: number;
  color: string;
};

export type VideoPlayerProps = {
  projectId: string
  versionNo: number
}

export const NOTE_COLORS = [
  { name: "Purple", value: "#4f46e5" },
  { name: "Blue", value: "#2563eb" },
  { name: "Green", value: "#16a34a" },
  { name: "Orange", value: "#ea580c" },
  { name: "Red", value: "#dc2626" },
]