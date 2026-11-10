import ProjectsLayout from "./components/layout/ProjectsLayout"
import ProjectCustomer from "./pages/projects/ProjectCustomer"
import { BrowserRouter, Routes, Route} from "react-router-dom"
import ProjectEditor from "./pages/projects/ProjectEditor"
import ForgotPassword from "./pages/auth/ForgotPassword"
import MainLayout from "./components/layout/MainLayout"
import AuthLayout from "./components/layout/AuthLayout"
import Projects from "./pages/projects/Projects"
import Signup from "./pages/auth/Signup"
import Export from "./pages/ExportTest"
import Login from "./pages/auth/Login"
import Home from "./pages/Home"

function App() {
  return (
    <BrowserRouter>
      <Routes>
        <Route path="/auth" element={<AuthLayout />}>
          <Route path="login" element={<Login />} />
          <Route path="signup" element={<Signup />} />
          <Route path="forgot-password" element={<ForgotPassword />} />
        </Route>

          <Route path="projects" element={<ProjectsLayout />}>
            <Route index element={<Projects />} />
            <Route path="editor/:id" element={<ProjectEditor />} />
            <Route path="customer/:id" element={<ProjectCustomer />} />
          </Route>

        <Route element={<MainLayout />}>  
          <Route path="/" element={<Home />} />
          <Route path="/export-test" element={<Export />} />
        </Route>
      </Routes>
    </BrowserRouter>
  )
}

export default App
