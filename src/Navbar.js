import { useState } from "react";
import { Link, NavLink, useNavigate } from "react-router-dom";
import { useAuth } from "./AuthContext";

export default function Navbar() {
  const auth = useAuth();
  const user = auth?.user;
  const loading = auth?.loading;
  const logout = auth?.logout;
  const navigate = useNavigate();
  const [logoutError, setLogoutError] = useState("");

  const handleLogout = async () => {
    setLogoutError("");
    try {
      await logout();
    } catch {
      setLogoutError("Your local session ended, but the server could not confirm sign out.");
    }
    navigate("/");
  };

  const dashboardPath = user?.role === "ADMIN"
    ? "/admin/dashboard"
    : user?.role === "WATER_OFFICER"
      ? "/officer"
      : "/citizen";

  return (
    <>
      <nav className="site-nav">
        <Link to="/" className="site-nav__brand">AquaSense</Link>
        <div className="site-nav__links">
          <NavLink to="/monitoring">Water quality</NavLink>
          <NavLink to="/StayAware">Stay aware</NavLink>
          <NavLink to="/About">About</NavLink>
          {loading ? (
            <span className="site-nav__session-status">Checking session...</span>
          ) : user ? (
            <>
              <NavLink to={dashboardPath}>Dashboard</NavLink>
              <button className="site-nav__button" onClick={handleLogout}>Sign out</button>
            </>
          ) : (
            <>
              <NavLink to="/Login">Sign in</NavLink>
              <NavLink to="/Register">Register</NavLink>
            </>
          )}
        </div>
      </nav>
      {logoutError && <p className="site-nav__notice" role="status">{logoutError}</p>}
    </>
  );
}
