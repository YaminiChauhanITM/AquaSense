import { render, screen } from "@testing-library/react";
import About from "./About";

test("keeps the About content without displaying team profiles", () => {
  render(<About />);

  expect(screen.getByRole("heading", { name: "About Us" })).toBeInTheDocument();
  expect(screen.getByText(/importance of clean water/i)).toBeInTheDocument();
  expect(screen.queryByText(/Our Team/i)).not.toBeInTheDocument();
  expect(screen.queryByRole("link", { name: /linkedin|github/i })).not.toBeInTheDocument();
});
