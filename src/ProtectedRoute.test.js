import { render, screen } from '@testing-library/react';
import { MemoryRouter, Routes, Route } from 'react-router-dom';
import ProtectedRoute from './components/ProtectedRoute';

jest.mock('./AuthContext', () => ({
  useAuth: () => ({ user: { role: 'CITIZEN' }, loading: false }),
}));

test('allows a matching citizen role', () => {
  render(
    <MemoryRouter initialEntries={['/citizen']}>
      <Routes>
        <Route path="/citizen" element={
          <ProtectedRoute roles={['CITIZEN']}><div>Citizen dashboard</div></ProtectedRoute>
        } />
      </Routes>
    </MemoryRouter>
  );
  expect(screen.getByText('Citizen dashboard')).toBeInTheDocument();
});
