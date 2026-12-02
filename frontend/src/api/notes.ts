import type { Note } from "@/types/note";
import axios from "axios";

export const api = axios.create({
  baseURL: "/api",
  withCredentials: true,
});


export async function getNotesForProject(projectId: string, versionNo: number) {
    const base = `/projects/${projectId}/versions/${versionNo}/notes`
    const [published, drafts] = await Promise.all([
        api.get<Note[]>(`${base}/published`),
        api.get<Note[]>(`${base}/unpublished`),
    ])

    return [...published.data, ...drafts.data]
}

export async function publishNote(
    projectId: string,
    versionNo: number,
    noteId: string,
) {
    await api.post(
        `/projects/${projectId}/versions/${versionNo}/notes/${noteId}/publish`,
    )
}

export async function createNote(projectId: string, versionNo: number, newNote: Note) {
    await api.post(`/projects/${projectId}/versions/${versionNo}/notes`, newNote)
        .then(() => {console.log('Note Created!')})
}

export async function deleteNotes(projectId: string, versionNo: number, noteId: string) {
    await api.delete(`/projects/${projectId}/versions/${versionNo}/notes/${noteId}`)
        .then(() => {console.log('Note Deleted!')})
}