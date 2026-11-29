import type { Note } from "@/types/note";
import axios from "axios";

export const api = axios.create({
  baseURL: "/api",
  withCredentials: true,
});


export async function getNotesForProject(projectId: string, versionNo: number) {
      const { data } = await api.get<Note[]>(
          `/projects/${projectId}/versions/${versionNo}/notes`
      );

      return data
}

export async function createNote(projectId: string, versionNo: number, newNote: Note) {
    await api.post(`/projects/${projectId}/versions/${versionNo}/notes`, newNote)
        .then(() => {console.log('Note Created!')})
}

export async function deleteNotes(projectId: string, versionNo: number, noteId: string) {
    await api.delete(`/projects/${projectId}/versions/${versionNo}/notes/${noteId}`)
        .then(() => {console.log('Note Deleted!')})
}