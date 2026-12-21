import { Route, Routes } from "react-router-dom"
import Navbar from "./Navbar"
import About from "./pages/About"
import Complaint from "./pages/Complaint"
import Home from "./pages/Home"
import Login from "./pages/Login"
import Register from "./pages/Register"
import StayAware from "./pages/StayAware"
import ProtectedRoute from "./components/ProtectedRoute"
import CitizenDashboard from "./pages/CitizenDashboard"
import AdminDashboard from "./pages/AdminDashboard"
import OfficerDashboard from "./pages/OfficerDashboard"
import ForgotPassword from "./pages/ForgotPassword"
import ResetPassword from "./pages/ResetPassword"
import WaterQualityDashboard from "./pages/WaterQualityDashboard"
import NotFound from "./pages/NotFound"
import DemoAdminSetup from "./pages/DemoAdminSetup"

function App() {
  return (
    <>
      <Navbar />
      <div className="container">
        <Routes>
          <Route path="/" element={<Home />} />
          <Route path="/complaint" element={<ProtectedRoute roles={["CITIZEN"]}><Complaint /></ProtectedRoute>} />
          <Route path="/StayAware" element={<StayAware />} />
          <Route path="/Login" element={<Login />} />
          <Route path="/setup-admin" element={<DemoAdminSetup />} />
          <Route path="/forgot-password" element={<ForgotPassword />} />
          <Route path="/reset-password" element={<ResetPassword />} />
          <Route path="/monitoring" element={<WaterQualityDashboard />} />
          <Route path="/Admin" element={<ProtectedRoute roles={["ADMIN"]}><AdminDashboard /></ProtectedRoute>} />
          <Route path="/citizen" element={<ProtectedRoute roles={["CITIZEN"]}><CitizenDashboard /></ProtectedRoute>} />
          <Route path="/admin/dashboard" element={<ProtectedRoute roles={["ADMIN"]}><AdminDashboard /></ProtectedRoute>} />
          <Route path="/officer" element={<ProtectedRoute roles={["WATER_OFFICER","ADMIN"]}><OfficerDashboard /></ProtectedRoute>} />
          <Route path="/about" element={<About />} />
          <Route path="/Register" element={<Register/>}/>
          <Route path="*" element={<NotFound />} />
        </Routes>
      </div>
    </>
  )
}

export default App
