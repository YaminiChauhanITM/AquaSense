import { render, screen } from '@testing-library/react';
import { MemoryRouter } from 'react-router-dom';
import App from './App';

jest.mock('./pages/Admin', () => () => <div>Admin Dashboard</div>);
jest.mock('./pages/Home', () => () => <div>Home Page</div>);
jest.mock('./api', () => ({
  getAllUsers: jest.fn(),
  createUser: jest.fn(),
  getUserById: jest.fn(),
  updateUser: jest.fn(),
  deleteUser: jest.fn(),
  getAllComplaints: jest.fn(),
  createComplaint: jest.fn(),
  getComplaintById: jest.fn(),
  updateComplaint: jest.fn(),
  deleteComplaint: jest.fn(),
}));

test('renders the AquaSense navigation brand', () => {
  render(
    <MemoryRouter>
      <App />
    </MemoryRouter>
  );

  expect(screen.getByText(/AquaSense/i)).toBeInTheDocument();
});
