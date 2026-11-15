
export type UploadResult = {
  id: string;
  versionNo: number;
  uploaderId: string;
  createdAt: string;
};

export type UploadOptions = {
  projectId: string;
  file: File;
  onProgress: (percent: number) => void;
  signal?: AbortSignal;
};

export function uploadVideo({
  projectId,
  file,
  onProgress,
  signal,
}: UploadOptions): Promise<UploadResult> {
  return new Promise((resolve, reject) => {
    const xhr = new XMLHttpRequest();
    const formData = new FormData();

    formData.append("file", file);

    xhr.open(
      "POST",
      `/api/projects/${encodeURIComponent(projectId)}/videos`
    );

    xhr.responseType = "json";

    xhr.upload.onprogress = (event) => {
      if (event.lengthComputable && event.total > 0) {
        const percent = Math.round(
          (event.loaded / event.total) * 100
        );
        onProgress(percent);
      }
    };

    xhr.onload = () => {
      if (xhr.status >= 200 && xhr.status < 300) {
        resolve(xhr.response as UploadResult);
        return;
      }

      reject(
        new Error(
          xhr.response?.message ??
          "Upload failed. Please try again."
        )
      );
    };

    xhr.onerror = () => {
      reject(
        new Error(
          "Connection lost. Check your internet and try again."
        )
      );
    };

    xhr.onabort = () => {
      reject(new Error("Upload cancelled."));
    };

    if (signal) {
      if (signal.aborted) {
        reject(new Error("Upload cancelled."));
        return;
      }

      signal.addEventListener("abort", () => xhr.abort(), {
        once: true,
      });
    }

    xhr.send(formData);
  });
}
