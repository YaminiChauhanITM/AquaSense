import { fireEvent, render, screen } from "@testing-library/react";
import { MemoryRouter, Route, Routes } from "react-router-dom";
import { useAuth } from "../AuthContext";
import Login from "./Login";

jest.mock("../AuthContext", () => ({ useAuth: jest.fn() }));

test.each([
  ["ADMIN", "/admin/dashboard"],
  ["WATER_OFFICER", "/officer"],
  ["CITIZEN", "/citizen"],
])("redirects a %s to the correct dashboard", async (role, destination) => {
  useAuth.mockReturnValue({ login: jest.fn().mockResolvedValue({ role }) });
  render(
    <MemoryRouter initialEntries={["/Login"]}>
      <Routes>
        <Route path="/Login" element={<Login />} />
        <Route path={destination} element={<p>Dashboard destination</p>} />
      </Routes>
    </MemoryRouter>
  );

  fireEvent.change(screen.getByRole("textbox"), { target: { value: "demo-user" } });
  fireEvent.change(screen.getByLabelText("Password"), { target: { value: "password123" } });
  fireEvent.click(screen.getByRole("button", { name: "Sign in" }));

  expect(await screen.findByText("Dashboard destination")).toBeInTheDocument();
});
