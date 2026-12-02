import { getCurrentUser } from "@/api/client"
import type { User } from "@/types/auth"
import { useEffect, useState } from "react"
import { Navigate, useLocation } from "react-router-dom"

import ProjectEditor from "./ProjectEditor"
import ProjectCustomer from "./ProjectCustomer"

import {
  getProjectDetails,
  fetchProjectMembers,
} from "@/api/project"

import type {
  Project,
  ProjectMember,
} from "@/types/project"

import { getErrorMessage, showErrorToast } from "@/utils/toast"

export default function ProjectView() {

  const [user, setUser] = useState<User | null>(null)
  const [loading, setLoading] = useState(true)
  const [project, setProject] = useState<Project | null>(null)

  // State til projektets medlemmer
  const [members, setMembers] = useState<ProjectMember[]>([])
  const [projectLoading, setProjectLoading] = useState(true)
  const [projectError, setProjectError] = useState(false)

  const location = useLocation()

  const projectId = location.pathname
    .split("/")
    .filter(Boolean)
    .at(-1)

  useEffect(() => {
    getCurrentUser()
      .then((data) => setUser(data))
      .catch(() => setUser(null))
      .finally(() => setLoading(false))
      
  }, [])

  useEffect(() => {
    if (!user || !projectId) return

    let cancelled = false

    setProjectLoading(true)
    setProjectError(false)

    // Hent projektet og dets medlemmer
    Promise.all([
      getProjectDetails(projectId),
      fetchProjectMembers(projectId),
    ])
      .then(([projectData, membersData]) => {
        if (cancelled) return

        setProject(projectData)
        setMembers(membersData)
      })
      .catch((err: unknown) => {
        if (cancelled) return

        console.error("Failed to load project:", err)
        setProjectError(true)
        showErrorToast(
          "Couldn't load project",
          getErrorMessage(err, "Please try again.")
        )
      })
      .finally(() => {
        if (!cancelled) setProjectLoading(false)
      })

    return () => {
      cancelled = true
    }
  }, [user, projectId])

  if (loading) return <h2>Loading...</h2>

  if (!user) {
    return <Navigate to="/auth/login" replace />
  }

  if (projectError || !projectId) {
    return <h2>Failed to load project.</h2>
  }

  if (projectLoading || !project) {
    return <h2>Loading project...</h2>
  }

  return user.role === "CUSTOMER"
    ? <ProjectCustomer {...project} members={members} currentUserEmail={user.email} />
    : <ProjectEditor {...project} members={members} currentUserEmail={user.email} />
}