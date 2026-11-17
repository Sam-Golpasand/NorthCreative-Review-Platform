import type { Project } from "@/types/project";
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