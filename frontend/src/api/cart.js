const API_BASE_URL = (import.meta.env.VITE_API_BASE_URL || '').replace(/\/$/, '')

/**
 * 租赁车接口失败时保留状态码和服务端错误码，页面据此给出简短提示。
 */
export class CartApiError extends Error {
  constructor(status, code, message) {
    super(message || `租赁车接口返回 HTTP ${status}`)
    this.name = 'CartApiError'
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
    throw new CartApiError(
      response.status,
      payload?.code,
      payload?.message || `租赁车接口返回 HTTP ${response.status}`,
    )
  }

  return payload
}

export function fetchCart(signal) {
  return requestJson('/api/cart', { signal })
}

export function updateCart(rentalDays, signal) {
  return requestJson('/api/cart', {
    method: 'PUT',
    body: { rentalDays },
    signal,
  })
}

export function addCartItem(gameId, signal) {
  return requestJson('/api/cart/items', {
    method: 'POST',
    body: { gameId },
    signal,
  })
}

export function removeCartItem(gameId, signal) {
  return requestJson(`/api/cart/items/${encodeURIComponent(gameId)}`, {
    method: 'DELETE',
    signal,
  })
}
