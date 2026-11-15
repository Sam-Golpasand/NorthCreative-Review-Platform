import ProjectsLayout from "./components/layout/ProjectsLayout"
import ProjectCustomer from "./pages/projects/ProjectCustomer"
import { BrowserRouter, Routes, Route, Navigate } from "react-router-dom"
import ProjectEditor from "./pages/projects/ProjectEditor"
import ForgotPassword from "./pages/auth/ForgotPassword"
import MainLayout from "./components/layout/MainLayout"
import AuthLayout from "./components/layout/AuthLayout"
import Projects from "./pages/projects/Projects"
import Signup from "./pages/auth/Signup"
import Export from "./pages/ExportTest"
import Login from "./pages/auth/Login"
import Home from "./pages/Home"
import { getCurrentUser } from "./api/client"
import { useEffect, useState, type ReactNode } from "react"
import type { Role, User } from "./types/auth"
import NotFound404 from "./pages/error/NotFound404"

  function RequireAuth({ children, requiredRoles }: {children: ReactNode, requiredRoles?: Role[] }) {
    const [user, setUser] = useState<User | null>();
    const [loading, setLoading] = useState<boolean>(true);

    useEffect(() => {
      getCurrentUser()
      .then(data => setUser(data))
      .catch(() => setUser(null))
      .finally(() => setLoading(false));
    }, [])

    if (loading) {
      return <h2>shit is currently loading</h2>
    }

    if (!user) {
      return <Navigate to="/auth/login" replace />
    }

    if (requiredRoles && !requiredRoles.includes(user.role)) {
      return <Navigate to="/auth/405" replace />
    }


    return <>{children}</>
  }

  function ProjectDetail() {
    const [user, setUser] = useState<User | null>(null)
    const [loading, setLoading] = useState(true)

    useEffect(() => {
      getCurrentUser()
        .then(data => setUser(data))
        .catch(() => setUser(null))
        .finally(() => setLoading(false))
    }, [])

    if (loading) return <h2>Loading…</h2>
    if (!user) return <Navigate to="/auth/login" replace />


    return user.role === "EDITOR" ? <ProjectEditor /> : <ProjectCustomer />
}
  
function App() {


  return (
    <BrowserRouter>
      <Routes>
        <Route path="/auth" element={<AuthLayout />}>
          <Route path="login" element={<Login />} />
          <Route path="signup" element={<Signup />} />
          <Route path="forgot-password" element={<ForgotPassword />} />
        </Route>

        <Route path="projects" element={
          <RequireAuth>
            <ProjectsLayout />
          </RequireAuth>
        }>
          <Route index element={<Projects />} />
          <Route path=":id" element={<ProjectDetail />} />
        </Route>

        <Route element={<MainLayout />}>
          <Route path="/" element={<Navigate to="/auth/login" />} />
          <Route path="/export-test" element={<Export />} />
        </Route>
      </Routes>
    </BrowserRouter>
  )
}

export default App
