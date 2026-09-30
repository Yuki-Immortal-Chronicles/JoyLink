const API_BASE_URL = (import.meta.env.VITE_API_BASE_URL || '').replace(/\/$/, '')

/**
 * 认证接口失败时保留 HTTP 状态和服务端错误码，方便页面区分未登录与表单错误。
 *
 * AI 辅助：请求封装经 Codex 协助整理，字段和会话行为按项目认证接口约定复核。
 */
export class AuthApiError extends Error {
  constructor(status, code, message) {
    super(message || '认证请求暂时无法完成。')
    this.name = 'AuthApiError'
    this.status = status
    this.code = code
  }
}

async function requestJson(path, { method = 'GET', body, signal } = {}) {
  const headers = { Accept: 'application/json' }
  if (body !== undefined) {
    headers['Content-Type'] = 'application/json'
  }

  const response = await fetch(`${API_BASE_URL}${path}`, {
    method,
    headers,
    body: body === undefined ? undefined : JSON.stringify(body),
    credentials: 'include',
    signal,
  })

  if (response.status === 204) {
    return null
  }

  let payload = null
  const contentType = response.headers.get('content-type') || ''
  if (contentType.includes('application/json')) {
    try {
      payload = await response.json()
    } catch {
      payload = null
    }
  }

  if (!response.ok) {
    throw new AuthApiError(
      response.status,
      payload?.code,
      payload?.message || `认证接口返回 HTTP ${response.status}`,
    )
  }

  return payload
}

/**
 * 顾客认证接口适配层。
 * 浏览器通过 HttpOnly JSESSIONID 保存会话，因此所有请求都显式携带 Cookie，
 * 不把密码或登录态写入 localStorage。
 */
export function register(payload, signal) {
  return requestJson('/api/auth/register', { method: 'POST', body: payload, signal })
}

export function login(payload, signal) {
  return requestJson('/api/auth/login', { method: 'POST', body: payload, signal })
}

export function fetchCurrentUser(signal) {
  return requestJson('/api/auth/me', { signal })
}

export function logout(signal) {
  return requestJson('/api/auth/logout', { method: 'POST', signal })
}
