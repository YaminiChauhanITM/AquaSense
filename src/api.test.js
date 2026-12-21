import {
  api,
  createComplaint,
  getAllComplaints,
  refreshOnUnauthorized,
  setAccessToken,
} from './api';

const requestInterceptor = api.interceptors.request.use.mock.calls[0][0];

jest.mock('axios', () => {
  const client = jest.fn();
  client.get = jest.fn();
  client.post = jest.fn();
  client.put = jest.fn();
  client.delete = jest.fn();
  client.interceptors = {
    request: { use: jest.fn() },
    response: { use: jest.fn() },
  };
  client.defaults = {};
  return {
    __esModule: true,
    default: { create: jest.fn(() => client) },
  };
});

describe('authenticated API client', () => {
  beforeEach(() => {
    api.mockReset();
    api.post.mockReset();
    api.get.mockReset();
    api.post.mockResolvedValue({ data: { accessToken: 'fresh-token' } });
    api.mockResolvedValue({ data: { ticketId: 'AQ-00000001' } });
    setAccessToken('expired-token');
  });

  afterEach(() => {
    setAccessToken(null);
  });

  it('refreshes an expired access token and retries the original request', async () => {
    const request = {
      url: '/complaints/add',
      headers: { Authorization: 'Bearer expired-token' },
    };
    const unauthorized = { config: request, response: { status: 401 } };

    const response = await refreshOnUnauthorized(unauthorized);

    expect(api.post).toHaveBeenCalledTimes(1);
    expect(api.post).toHaveBeenCalledWith('/auth/refresh');
    expect(api).toHaveBeenCalledWith({
      ...request,
      _retry: true,
      headers: { Authorization: 'Bearer fresh-token' },
    });
    expect(response.data.ticketId).toBe('AQ-00000001');
    expect(api.post).toHaveBeenCalledTimes(1);
  });

  it('routes administrative reads through the authenticated client', async () => {
    await createComplaint({ name: 'Test citizen' });
    await getAllComplaints();

    expect(api.post).toHaveBeenCalledWith('/complaints/add', { name: 'Test citizen' });
    expect(api.get).toHaveBeenCalledWith('/complaints/getAll');
  });

  it('fetches a CSRF token from the API when the cookie is not visible to the frontend origin', async () => {
    api.get.mockResolvedValue({ data: { csrfToken: 'api-csrf-token' } });
    document.cookie = 'XSRF-TOKEN=; Max-Age=0; path=/';

    const config = await requestInterceptor({ url: '/auth/refresh', headers: {} });

    expect(api.get).toHaveBeenCalledWith('/auth/csrf');
    expect(config.headers['X-XSRF-TOKEN']).toBe('api-csrf-token');
  });
});
