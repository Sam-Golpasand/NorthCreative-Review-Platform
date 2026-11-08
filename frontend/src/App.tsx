<<<<<<< HEAD
import VideoNotes from './Components/VideoNotes';

function App() {
return (
  <VideoNotes />
)
}

export default App;

/**
import axios from 'axios'
import { useEffect, useState } from 'react';

=======
import { BrowserRouter, Routes, Route} from "react-router-dom";
import LoginPage from "./pages/LoginPage";
import Home from "./pages/Home";
import MainLayout from "./layouts/MainLayout";
import Export from "./pages/ExportTest";
>>>>>>> 654f582cf3cb69d65373ea3b7ffaf82ee09f9dc7

function App() {
  return (
    <BrowserRouter>
      <Routes>
        <Route element={<MainLayout />}>
          
          <Route path="/" element={<Home />} />
          <Route path="/export-test" element={<Export />} />
        </Route>
        
        <Route path="/login" element={<LoginPage />} />
      </Routes>
    </BrowserRouter>
  )
}

export default App
**/