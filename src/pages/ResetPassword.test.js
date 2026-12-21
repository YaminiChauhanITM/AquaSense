import { fireEvent, render, screen, waitFor } from '@testing-library/react';
import { MemoryRouter } from 'react-router-dom';
import { resetPassword } from '../api';
import ResetPassword from './ResetPassword';

jest.mock('../api', () => ({
  resetPassword: jest.fn(),
}));

test('submits the token from the reset link with the new password', async () => {
  resetPassword.mockResolvedValue({});
  render(
    <MemoryRouter initialEntries={['/reset-password?token=secure-link-token']}>
      <ResetPassword />
    </MemoryRouter>
  );

  fireEvent.change(screen.getByLabelText(/new password/i), { target: { value: 'new-password' } });
  fireEvent.click(screen.getByRole('button', { name: /reset password/i }));

  await waitFor(() => expect(resetPassword).toHaveBeenCalledWith('secure-link-token', 'new-password'));
  expect(await screen.findByText(/your password has been reset/i)).toBeInTheDocument();
});
