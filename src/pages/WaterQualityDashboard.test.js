import { fireEvent, render, screen, waitFor } from "@testing-library/react";
import { api } from "../api";
import { useAuth } from "../AuthContext";
import WaterQualityDashboard from "./WaterQualityDashboard";

jest.mock("../api", () => ({
  api: { get: jest.fn(), post: jest.fn() },
}));
jest.mock("../AuthContext", () => ({ useAuth: jest.fn() }));
jest.mock("react-chartjs-2", () => ({
  Line: ({ "aria-label": label }) => <div role="img" aria-label={label} />,
}));

test("loads recorded readings from the API instead of displaying simulated samples", async () => {
  useAuth.mockReturnValue({ user: null });
  api.get.mockResolvedValue({ data: [{
    id: 1,
    location: "North station",
    ph: 7.4,
    totalDissolvedSolids: 420,
    turbidity: 1.1,
    temperature: 22.5,
    measuredAt: "2026-12-21T12:00:00",
  }] });
  render(<WaterQualityDashboard />);

  expect(await screen.findByText("MANUAL READINGS")).toBeInTheDocument();
  expect(await screen.findByText("North station")).toBeInTheDocument();
  expect(screen.getByRole("heading", { name: "pH" })).toBeInTheDocument();
  expect(screen.getByText("Total dissolved solids")).toBeInTheDocument();
  expect(screen.getByText("Turbidity")).toBeInTheDocument();
  expect(screen.getByText("Temperature")).toBeInTheDocument();
  expect(screen.getAllByText("Safe")).toHaveLength(4);
  expect(screen.queryByText("620")).not.toBeInTheDocument();
  expect(api.get).toHaveBeenCalledWith("/water-quality/readings");
});

test("allows an Admin or Water Officer to submit manual readings", async () => {
  useAuth.mockReturnValue({ user: { role: "WATER_OFFICER" } });
  api.get.mockResolvedValue({ data: [] });
  api.post.mockResolvedValue({ data: { id: 2 } });
  render(<WaterQualityDashboard />);

  fireEvent.change(await screen.findByLabelText("Sampling location"), { target: { value: "North station" } });
  fireEvent.change(screen.getByLabelText("pH"), { target: { value: "7.2" } });
  fireEvent.change(screen.getByLabelText("Total dissolved solids (mg/L)"), { target: { value: "450" } });
  fireEvent.change(screen.getByLabelText("Turbidity (NTU)"), { target: { value: "2.1" } });
  fireEvent.change(screen.getByLabelText("Temperature (°C)"), { target: { value: "23" } });
  fireEvent.click(screen.getByRole("button", { name: "Save reading" }));

  await waitFor(() => expect(api.post).toHaveBeenCalledWith("/water-quality/readings", {
    location: "North station",
    ph: 7.2,
    totalDissolvedSolids: 450,
    turbidity: 2.1,
    temperature: 23,
  }));
  expect(await screen.findByRole("status")).toHaveTextContent("Reading saved.");
});

test("hides manual entry from citizens", async () => {
  useAuth.mockReturnValue({ user: { role: "CITIZEN" } });
  api.get.mockResolvedValue({ data: [] });
  render(<WaterQualityDashboard />);

  await screen.findByText("No readings have been recorded yet.");
  expect(screen.queryByRole("heading", { name: "Record a manual reading" })).not.toBeInTheDocument();
});
