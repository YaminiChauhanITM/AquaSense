import { fireEvent, render, screen, waitFor, within } from '@testing-library/react';
import { api } from '../api';
import AdminDashboard from './AdminDashboard';

jest.mock('../api', () => ({
  api: {
    get: jest.fn(),
    put: jest.fn(),
    post: jest.fn(),
  },
}));

test('assigning an officer does not send a replacement priority', async () => {
  api.get.mockImplementation((path) => {
    if (path === '/complaints/getAll') {
      return Promise.resolve({ data: [{ id: 8, ticketId: 'AQ-8', name: 'Resident', status: 'SUBMITTED', priority: 'CRITICAL' }] });
    }
    if (path === '/users') {
      return Promise.resolve({ data: [{ id: 5, username: 'officer', role: 'WATER_OFFICER' }] });
    }
    if (path === '/admin/analytics') return Promise.resolve({ data: {} });
    if (path === '/notifications') return Promise.resolve({ data: [] });
    return Promise.resolve({ data: { content: [] } });
  });
  api.put.mockResolvedValue({});
  render(<AdminDashboard />);

  const management = screen.getByRole('region', { name: 'Complaint management' });
  const row = await within(management).findByRole('row', { name: /AQ-8/ });
  fireEvent.change(within(row).getByRole('combobox'), { target: { value: '5' } });

  await waitFor(() => expect(api.put).toHaveBeenCalledWith('/admin/complaints/8/assign', {
    officerId: 5,
    remarks: 'Assigned by administrator',
  }));
  await screen.findByText('Complaint assigned.');
  await waitFor(() => expect(api.get).toHaveBeenCalledTimes(8));
});

test('creates a Water Officer through the existing user API', async () => {
  api.get.mockImplementation((path) => {
    if (path === '/complaints/getAll') return Promise.resolve({ data: [] });
    if (path === '/users') return Promise.resolve({ data: [] });
    if (path === '/admin/analytics') return Promise.resolve({ data: {} });
    if (path === '/notifications') return Promise.resolve({ data: [] });
    return Promise.resolve({ data: [] });
  });
  api.post.mockResolvedValue({ data: { id: 5 } });
  render(<AdminDashboard />);

  fireEvent.change(await screen.findByLabelText('Username'), { target: { value: 'field-officer' } });
  fireEvent.change(screen.getByLabelText('Full name'), { target: { value: 'Field Officer' } });
  fireEvent.change(screen.getByLabelText('Temporary password'), { target: { value: 'password123' } });
  fireEvent.click(screen.getByRole('button', { name: 'Create Officer' }));

  await waitFor(() => expect(api.post).toHaveBeenCalledWith('/users', {
    username: 'field-officer',
    fullName: 'Field Officer',
    password: 'password123',
    role: 'WATER_OFFICER',
    enabled: true,
  }));
  expect(await screen.findByText('Water Officer account created.')).toBeInTheDocument();
});
