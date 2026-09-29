const API_BASE_URL = (import.meta.env.VITE_API_BASE_URL || '').replace(/\/$/, '')

function buildUrl(path, params = {}) {
  const query = new URLSearchParams()

  Object.entries(params).forEach(([key, value]) => {
    if (value === undefined || value === null || value === '') {
      return
    }
    query.set(key, String(value))
  })

  const suffix = query.toString() ? `?${query.toString()}` : ''
  return `${API_BASE_URL}${path}${suffix}`
}

async function requestJson(url, signal) {
  const response = await fetch(url, {
    headers: { Accept: 'application/json' },
    signal,
  })

  if (!response.ok) {
    throw new Error(`目录接口返回 HTTP ${response.status}`)
  }

  return response.json()
}

/**
 * 目录接口的前端适配层。
 *
 * AI 辅助：请求封装经 Codex 协助整理，参数名与后端约定由项目使用者复核；
 * 页面只消费接口返回的数据，不在前端写入演示卡带。
 */
export function fetchGames(params, signal) {
  return requestJson(buildUrl('/api/catalog/games', params), signal)
}

export function fetchGameById(id, signal) {
  return requestJson(buildUrl(`/api/catalog/games/${encodeURIComponent(id)}`), signal)
}
