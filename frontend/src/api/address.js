const API_BASE_URL = (import.meta.env.VITE_API_BASE_URL || '').replace(/\/$/, '')

/**
 * 收货地址接口错误：保留 HTTP 状态码和服务端稳定错误码，供页面显示简短提示。
 */
export class AddressApiError extends Error {
  constructor(status, code, message) {
    super(message || `收货地址接口返回 HTTP ${status}`)
    this.name = 'AddressApiError'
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
    throw new AddressApiError(
      response.status,
      payload?.code,
      payload?.message || `收货地址接口返回 HTTP ${response.status}`,
    )
  }

  return payload
}

export function fetchAddresses(signal) {
  return requestJson('/api/addresses', { signal })
}

export function createAddress(payload, signal) {
  return requestJson('/api/addresses', {
    method: 'POST',
    body: payload,
    signal,
  })
}

export function updateAddress(addressId, payload, signal) {
  return requestJson(`/api/addresses/${encodeURIComponent(addressId)}`, {
    method: 'PUT',
    body: payload,
    signal,
  })
}

export function setDefaultAddress(addressId, signal) {
  return requestJson(`/api/addresses/${encodeURIComponent(addressId)}/default`, {
    method: 'PUT',
    signal,
  })
}

export function deleteAddress(addressId, signal) {
  return requestJson(`/api/addresses/${encodeURIComponent(addressId)}`, {
    method: 'DELETE',
    signal,
  })
}
