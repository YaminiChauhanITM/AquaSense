import { Link } from "react-router-dom";

export default function NotFound() {
  return (
    <main className="not-found">
      <span className="eyebrow">404</span>
      <h1>Page not found</h1>
      <p>The page may have moved, or the address may be incorrect.</p>
      <Link className="primary-button" to="/">Return to AquaSense</Link>
    </main>
  );
}
