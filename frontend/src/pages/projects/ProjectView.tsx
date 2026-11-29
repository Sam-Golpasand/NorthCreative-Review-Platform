import { getCurrentUser } from '@/api/client'
import type { User } from '@/types/auth'
import React, { useEffect, useState } from 'react'
import { Navigate, useLocation } from 'react-router-dom'
import ProjectEditor from './ProjectEditor'
import ProjectCustomer from './ProjectCustomer'
import { getProjectDetails } from '@/api/project'
import type { Project } from '@/types/project'
import { getErrorMessage, showErrorToast } from "@/utils/toast"

export default function ProjectView() {
  const [user, setUser] = useState<User | null>(null)
  const [loading, setLoading] = useState(true)
  const [project, setProject] = useState<Project | null>(null)
  const location = useLocation()

  const projectId = location.pathname.split('/').filter(Boolean).at(-1)

  useEffect(() => {
    getCurrentUser()
      .then((data) => setUser(data))
      .catch(() => setUser(null))
      .finally(() => setLoading(false))
      
  }, [])

  useEffect(() => {
    if (!user || !projectId) return

    getProjectDetails(projectId)
      .then((data) => setProject(data))
      .catch((err: unknown) => {
        console.error('Failed to load project:', err)
        showErrorToast(
          "Couldn't load project",
          getErrorMessage(err, "Please try again.")
        )
      })
  }, [user, projectId])

  if (loading) return <h2>Loading…</h2>
  if (!user) return <Navigate to="/auth/login" replace />
  if (!project) return <h2>Loading project…</h2>

  return user.role === 'CUSTOMER' 
    ? <ProjectCustomer {...project} /> 
    : <ProjectEditor {...project} />
}