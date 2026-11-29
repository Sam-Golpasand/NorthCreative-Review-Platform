import axios from "axios"
import { toast } from "@/components/ui/toast"

export function showErrorToast(title: string, description: string) {
  toast.add({ title, description, type: "error" })
}

export function getErrorMessage(error: unknown, fallback: string): string {
  if (!axios.isAxiosError(error) || !error.response || error.response.status >= 500) {
    return fallback
  }

  const { data } = error.response
  if (typeof data === "string" && data.trim()) {
    return data
  }

  if (data && typeof data === "object") {
    const body = data as Record<string, unknown>
    for (const key of ["detail", "message"]) {
      const message = body[key]
      if (typeof message === "string" && message.trim()) {
        return message
      }
    }
  }

  return fallback
}
