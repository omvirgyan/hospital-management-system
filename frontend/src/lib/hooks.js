import { useCallback, useEffect, useState } from 'react';

export function useAsync(loader, dependencies = []) {
  const [data, setData] = useState(null);
  const [loading, setLoading] = useState(true);
  const [error, setError] = useState('');
  const reload = useCallback(async () => {
    setLoading(true);
    setError('');
    try { setData(await loader()); }
    catch (reason) { setError(reason?.message || 'Something went wrong. Please try again.'); }
    finally { setLoading(false); }
  // loader is expected to be stable or recreated when its dependencies change.
  // eslint-disable-next-line react-hooks/exhaustive-deps
  }, dependencies);
  useEffect(() => { reload(); }, [reload]);
  return { data, setData, loading, error, reload };
}

export function useMutation() {
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');
  const [success, setSuccess] = useState('');
  const run = useCallback(async (action, message = 'Changes saved.') => {
    setLoading(true);
    setError('');
    setSuccess('');
    try {
      const result = await action();
      setSuccess(message);
      return result;
    } catch (reason) {
      setError(reason?.message || 'Something went wrong. Please try again.');
      throw reason;
    } finally { setLoading(false); }
  }, []);
  return { run, loading, error, setError, success, setSuccess };
}
