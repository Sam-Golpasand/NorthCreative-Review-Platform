import type { Project, VersionSummary, ProjectMember} from "@/types/project";
import axios from "axios";

export const api = axios.create({
  baseURL: "/api",
  withCredentials: true,
});

export async function fetchProjects() {
    const { data } = await api.get<Project[]>("/projects")
    return data;
}

export async function createProject(projectTitle: string): Promise<Project> {

    const project = {
        title: projectTitle
    }

  const { data } = await api.post<Project>("/projects", project)

    return data;
}


export async function getProjectDetails(projectId: string) {
    
    const { data } = await api.get<Project>(`/projects/${projectId}`)
    return data;
}

export async function uploadVideo(
  projectId: string,
  file: File,
  onProgress?: (progress: number | null) => void,
): Promise<VersionSummary> {

    const formData = new FormData()
    formData.append("file", file)

    const { data } = await api.post<VersionSummary>(
      `/projects/${projectId}/versions`,
      formData,
      {
        onUploadProgress: (event) => {
          onProgress?.(
            event.total ? Math.min(1, event.loaded / event.total) : null,
          )
        },
      },
    )

    return data;
}

export async function fetchProjectMarkers(projectId: string, versionNumber: number) {

    const { data } = await api.get<Blob>(`/projects/${projectId}/versions/${versionNumber}/markers/download`,
        { responseType: "blob" })

    return data;
}

export async function importProjectMarkers(
  projectId: string,
  versionNumber: number,
  file: File,
): Promise<{ imported: number }> {
  const formData = new FormData()
  formData.append("file", file)

  const { data } = await api.post<{ imported: number }>(
    `/projects/${projectId}/versions/${versionNumber}/markers/import`,
    formData,
  )

  return data
}

export async function fetchProjectMembers(projectId: string): Promise<ProjectMember[]> {

  const { data } = await api.get<ProjectMember[]>(
    `/projects/${projectId}/members`
  )

  return data
}