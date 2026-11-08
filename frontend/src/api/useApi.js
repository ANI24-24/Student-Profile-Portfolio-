import { useCallback, useEffect, useRef, useState } from "react";
import { api } from "./client";

/**
 * Loads data from one microservice and keeps loading / error state.
 *   const { data, error, loading, reload } = useApi("project", `/api/projects?studentId=${id}`);
 * Pass a null path to skip loading.
 */
export function useApi(serviceId, path) {
  const [state, setState] = useState({ data: null, error: null, loading: Boolean(path) });
  const latest = useRef(0);

  const load = useCallback(async () => {
    if (!path) {
      setState({ data: null, error: null, loading: false });
      return;
    }
    const ticket = ++latest.current;
    setState((s) => ({ ...s, loading: true, error: null }));
    try {
      const data = await api(serviceId, path);
      if (ticket === latest.current) setState({ data, error: null, loading: false });
    } catch (error) {
      if (ticket === latest.current) setState({ data: null, error, loading: false });
    }
  }, [serviceId, path]);

  useEffect(() => {
    load();
  }, [load]);

  return { ...state, reload: load, setData: (data) => setState((s) => ({ ...s, data })) };
}
