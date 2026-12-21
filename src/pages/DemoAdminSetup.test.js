import { fireEvent, render, screen, waitFor } from '@testing-library/react';
import { MemoryRouter } from 'react-router-dom';
import DemoAdminSetup from './DemoAdminSetup';
import { createDemoAdmin, getDemoAdminSetupStatus } from '../api';

jest.mock('../api', () => ({
  createDemoAdmin: jest.fn(),
  getDemoAdminSetupStatus: jest.fn(),
}));

function renderSetup() {
  return render(
    <MemoryRouter>
      <DemoAdminSetup />
    </MemoryRouter>
  );
}

test('creates the required admin account with private user-provided credentials', async () => {
  getDemoAdminSetupStatus.mockResolvedValue({ data: { available: true } });
  createDemoAdmin.mockResolvedValue({ status: 201 });
  renderSetup();

  fireEvent.change(await screen.findByLabelText(/one-time setup token/i), { target: { value: 'private-token-that-is-at-least-32-chars' } });
  fireEvent.change(screen.getByLabelText('Email'), { target: { value: 'me@example.test' } });
  fireEvent.change(screen.getByLabelText(/password/i), { target: { value: 'a-strong-local-password' } });
  fireEvent.click(screen.getByRole('button', { name: /create admin account/i }));

  await waitFor(() => expect(createDemoAdmin).toHaveBeenCalledWith({
    setupToken: 'private-token-that-is-at-least-32-chars',
    username: 'admin',
    email: 'me@example.test',
    password: 'a-strong-local-password',
  }));
  expect(await screen.findByRole('status')).toHaveTextContent(/admin account was created/i);
});

test('does not show the form when setup has already been completed', async () => {
  getDemoAdminSetupStatus.mockResolvedValue({ data: { available: false } });
  renderSetup();

  expect(await screen.findByText(/admin setup is complete or unavailable/i)).toBeInTheDocument();
  expect(screen.queryByLabelText('Username')).not.toBeInTheDocument();
});
