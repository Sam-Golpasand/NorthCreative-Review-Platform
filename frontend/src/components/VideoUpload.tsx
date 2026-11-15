import { useRef, useState } from "react";
import { uploadVideo } from "../services/videoUpload";

type Props = {
  projectId: string;
  onSuccess?: () => void;
};

export default function VideoUpload({ projectId, onSuccess }: Props) {
  const [file, setFile] = useState<File | null>(null);
  const [progress, setProgress] = useState(0);
  const [status, setStatus] = useState<
    "idle" | "uploading" | "processing" | "success" | "error"
  >("idle");
  const [error, setError] = useState("");
  const controller = useRef<AbortController | null>(null);

  async function startUpload() {
    if (!file) return;

    const abortController = new AbortController();
    controller.current = abortController;

    setProgress(0);
    setError("");
    setStatus("uploading");

    try {
      await uploadVideo({
        projectId,
        file,
        signal: abortController.signal,
        onProgress: (percent) => {
          setProgress(percent);
          if (percent === 100) setStatus("processing");
        },
      });

      setStatus("success");
      onSuccess?.();
    } catch (err) {
      setError(
        err instanceof Error ? err.message : "Upload failed."
      );
      setStatus("error");
    } finally {
      controller.current = null;
    }
  }

  function cancelUpload() {
    controller.current?.abort();
  }

  const busy = status === "uploading" || status === "processing";

  return (
    <div>
      <h3>Upload video</h3>

      <input
        type="file"
        accept=".mp4,video/mp4"
        disabled={busy}
        onChange={(event) => {
          setFile(event.target.files?.[0] ?? null);
          setStatus("idle");
          setError("");
          setProgress(0);
        }}
      />

      <button
        type="button"
        disabled={!file || busy}
        onClick={startUpload}
      >
        {status === "error" ? "Retry upload" : "Upload"}
      </button>

      {busy && (
        <div>
          <progress value={progress} max={100} />
          <p>
            {status === "processing"
              ? "Upload sent. Waiting for server..."
              : `Uploading: ${progress}%`}
          </p>
          <button type="button" onClick={cancelUpload}>
            Cancel
          </button>
        </div>
      )}

      {status === "error" && (
        <p role="alert">{error}</p>
      )}

      {status === "success" && (
        <p role="status">Video uploaded successfully!</p>
      )}
    </div>
  );
}
