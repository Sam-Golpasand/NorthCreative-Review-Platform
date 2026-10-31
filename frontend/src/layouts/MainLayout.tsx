import { Outlet } from "react-router-dom";
import Navbar from "../components/Navbar";
import Footer from "../components/Footer";

export default function MainLayout() {
  return (
    <div>
      <Navbar></Navbar>
      <main>
        <Outlet />
      </main>

      <Footer></Footer>
    </div>
  )
}