import { fireEvent, render, screen } from "@testing-library/react";
import { MemoryRouter, Route, Routes } from "react-router-dom";
import { useAuth } from "../AuthContext";
import Register from "./Register";

jest.mock("../AuthContext", () => ({ useAuth: jest.fn() }));

test("registers a citizen and redirects to the citizen dashboard", async () => {
  const register = jest.fn().mockResolvedValue({ role: "CITIZEN" });
  useAuth.mockReturnValue({ register });
  render(
    <MemoryRouter initialEntries={["/Register"]}>
      <Routes>
        <Route path="/Register" element={<Register />} />
        <Route path="/citizen" element={<p>Citizen dashboard</p>} />
      </Routes>
    </MemoryRouter>
  );

  fireEvent.change(screen.getByLabelText("Username"), { target: { value: "resident" } });
  fireEvent.change(screen.getByLabelText("Full name"), { target: { value: "Resident User" } });
  fireEvent.change(screen.getByLabelText("Email"), { target: { value: "resident@example.test" } });
  fireEvent.change(screen.getByLabelText("Password"), { target: { value: "password123" } });
  fireEvent.click(screen.getByRole("button", { name: "Register" }));

  expect(await screen.findByText("Citizen dashboard")).toBeInTheDocument();
  expect(register).toHaveBeenCalledWith({
    username: "resident",
    fullName: "Resident User",
    email: "resident@example.test",
    password: "password123",
  });
});
