import { describe, it, expect, vi, beforeEach, afterEach } from 'vitest';
import { render, screen, fireEvent, waitFor } from '@testing-library/react';
import App from './App.jsx';

describe('catalog search UI', () => {
  beforeEach(() => { vi.useFakeTimers(); global.fetch = vi.fn().mockResolvedValue({ ok: true, json: async () => ({ items: [], page: 0, size: 20, total: 0, totalPages: 0 }) }); });
  afterEach(() => { vi.useRealTimers(); vi.restoreAllMocks(); });
  it('debounces name input before requesting results', async () => {
    render(<App />);
    const input = screen.getByLabelText(/product name prefix/i);
    fireEvent.change(input, { target: { value: 'alpha' } });
    expect(global.fetch).not.toHaveBeenCalled();
    vi.advanceTimersByTime(300);
    await waitFor(() => expect(global.fetch).toHaveBeenCalled());
    expect(global.fetch.mock.calls.at(-1)[0]).toContain('q=alpha');
  });
});
