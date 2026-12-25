import { useCallback, useEffect, useState } from 'react'

// A custom hook for loading data: it tracks the three states every request has (loading, error, data).
// Pass a STABLE function (module level, or wrapped in useCallback): when it changes, the data is loaded again.
export function useFetch(fetcher) {
  const [state, setState] = useState({ data: null, loading: true, error: null })
  const [version, setVersion] = useState(0)

  useEffect(() => {
    let cancelled = false // ignore the answer of an old request after a new one was started

    fetcher()
      .then((data) => {
        if (!cancelled) setState({ data, loading: false, error: null })
      })
      .catch((error) => {
        if (!cancelled) setState({ data: null, loading: false, error })
      })

    return () => {
      cancelled = true
    }
  }, [fetcher, version])

  // reload(): show the loading state again, then fetch again
  const reload = useCallback(() => {
    setState((previous) => ({ ...previous, loading: true, error: null }))
    setVersion((v) => v + 1)
  }, [])

  return { ...state, reload }
}
