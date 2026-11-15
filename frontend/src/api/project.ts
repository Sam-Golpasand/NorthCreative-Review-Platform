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

export async function createProject() {
    // not merged yet
}