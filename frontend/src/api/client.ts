// this is a kind of facade file that is the link between springboot and frontend. So we shouldnt see any axios requests in the tsx files.

import axios from "axios";
import type { Role, User, UserCreation } from "@/types/auth";

export const api = axios.create({
  baseURL: "/api",
  withCredentials: true,
});


export async function login(email: string, password: string): Promise<void> {
  const body = new URLSearchParams({ username: email, password });
  await api.post("/auth/login", body);
}

export async function signup(email: string, password: string, role: Role): Promise<void> {
  const user: UserCreation = {
    email: email,
    password: password,
    role: role,
    
  }
  await api.post("/user/create", user);
}

export async function logout(): Promise<void> {
  await api.post("/auth/logout");
}

export async function getCurrentUser(): Promise<User> {
  const { data } = await api.get<User>("/user/get-current");
  return data;
}

export async function fetchProjects(): Promise<unknown> {
  const { data } = await api.get("/projects");
  return data;
}
