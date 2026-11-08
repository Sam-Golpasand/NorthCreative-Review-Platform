import { BrowserRouter, Routes, Route } from "react-router-dom";
import VideoNotes from "./Components/VideoNotes";
import MainLayout from "./layouts/MainLayout";
import Home from "./pages/Home";
import LoginPage from "./pages/LoginPage";
import ExportTest from "./pages/ExportTest";

export default function App() {
  return (
    <BrowserRouter>
      <Routes>
        <Route element={<MainLayout />}>
          <Route path="/" element={<Home />} />
          <Route path="/export-test" element={<ExportTest />} />
          <Route path="/editor" element={<VideoNotes />} />
        </Route>
        <Route path="/login" element={<LoginPage />} />
      </Routes>
    </BrowserRouter>
  );
}