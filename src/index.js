import React from "react"
import ReactDOM from "react-dom/client"
import App from "./App"
import "./styles.css"
import { HashRouter } from "react-router-dom"
import { AuthProvider } from "./AuthContext"

const root = ReactDOM.createRoot(document.getElementById("root"))
root.render(
  <React.StrictMode>
    <HashRouter>
      <AuthProvider>
        <App />
      </AuthProvider>
    </HashRouter>
  </React.StrictMode>
)
