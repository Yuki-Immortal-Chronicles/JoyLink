<!-- AI 辅助：本页交互骨架经 Codex 协助整理，目录与认证契约和业务范围由项目使用者确认。 -->
<script setup>
import { computed, onMounted, reactive, ref } from 'vue'

import { fetchGameById, fetchGames } from './api/catalog'
import { AuthApiError, fetchCurrentUser, login, logout, register } from './api/auth'

const DEFAULT_PAGE_SIZE = 12

const filters = reactive({
  keyword: '',
  categoryId: '',
  languageCode: '',
  players: '',
  availableOnly: false,
})

const items = ref([])
const total = ref(0)
const page = ref(1)
const pageSize = ref(DEFAULT_PAGE_SIZE)
const loading = ref(false)
const errorMessage = ref('')
const detailOpen = ref(false)
const detailLoading = ref(false)
const detailError = ref('')
const selectedGame = ref(null)

const authMode = ref('login')
const authForm = reactive({
  email: '',
  nickname: '',
  password: '',
  confirmPassword: '',
})
const currentUser = ref(null)
const authChecking = ref(true)
const authLoading = ref(false)
const authError = ref('')
const authSuccess = ref('')

let listController
let detailController
let authController
let latestListRequest = 0

const totalPages = computed(() => Math.max(1, Math.ceil(total.value / pageSize.value)))
const hasActiveFilters = computed(() =>
  Boolean(
    filters.keyword.trim() ||
      filters.categoryId ||
      filters.languageCode.trim() ||
      filters.players ||
      filters.availableOnly,
  ),
)

const emptyTitle = computed(() =>
  hasActiveFilters.value ? '没有匹配的卡带' : '目录暂时为空',
)

const emptyDescription = computed(() =>
  hasActiveFilters.value
    ? '可以调整筛选条件后重新查询。'
    : '接口当前返回空列表，页面不会自行填入演示数据。',
)

function currentParams() {
  return {
    page: page.value,
    size: pageSize.value,
    keyword: filters.keyword.trim(),
    categoryId: filters.categoryId,
    languageCode: filters.languageCode.trim(),
    players: filters.players,
    availableOnly: filters.availableOnly ? true : undefined,
  }
}

async function loadGames({ resetPage = false } = {}) {
  if (resetPage) {
    page.value = 1
  }

  listController?.abort()
  listController = new AbortController()
  const requestId = ++latestListRequest
  loading.value = true
  errorMessage.value = ''

  try {
    const result = await fetchGames(currentParams(), listController.signal)
    if (requestId !== latestListRequest) {
      return
    }

    items.value = Array.isArray(result.items) ? result.items : []
    total.value = Number.isFinite(Number(result.total)) ? Number(result.total) : 0
    page.value = Number(result.page) || page.value
    pageSize.value = Number(result.size) || pageSize.value
  } catch (error) {
    if (error.name !== 'AbortError' && requestId === latestListRequest) {
      items.value = []
      total.value = 0
      errorMessage.value = error.message || '暂时无法读取目录，请稍后重试。'
    }
  } finally {
    if (requestId === latestListRequest) {
      loading.value = false
    }
  }
}

function applyFilters() {
  loadGames({ resetPage: true })
}

function resetFilters() {
  Object.assign(filters, {
    keyword: '',
    categoryId: '',
    languageCode: '',
    players: '',
    availableOnly: false,
  })
  loadGames({ resetPage: true })
}

function changePage(nextPage) {
  const safePage = Math.min(Math.max(1, nextPage), totalPages.value)
  if (safePage !== page.value) {
    page.value = safePage
    loadGames()
  }
}

function formatMoney(value) {
  if (value === null || value === undefined || value === '') {
    return '—'
  }
  return `¥${Number(value).toFixed(2)}`
}

function formatPlayers(game) {
  if (!game.minPlayers && !game.maxPlayers) {
    return '人数信息待补充'
  }
  if (game.minPlayers === game.maxPlayers) {
    return `${game.minPlayers} 人`
  }
  return `${game.minPlayers}–${game.maxPlayers} 人`
}

function formatLanguages(languages) {
  return Array.isArray(languages) && languages.length ? languages.join(' / ') : '语言信息待补充'
}

async function openDetail(game) {
  detailController?.abort()
  detailController = new AbortController()
  detailOpen.value = true
  detailLoading.value = true
  detailError.value = ''
  selectedGame.value = game

  try {
    selectedGame.value = await fetchGameById(game.id, detailController.signal)
  } catch (error) {
    if (error.name !== 'AbortError') {
      detailError.value = error.message || '暂时无法读取卡带详情。'
    }
  } finally {
    if (detailOpen.value) {
      detailLoading.value = false
    }
  }
}

function closeDetail() {
  detailOpen.value = false
  detailController?.abort()
  detailController = undefined
}

function utf8ByteLength(value) {
  return new TextEncoder().encode(value).length
}

function validateAuthForm() {
  const email = authForm.email.trim()
  if (!email) {
    return '请输入邮箱。'
  }
  if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email)) {
    return '请输入有效的邮箱地址。'
  }

  if (authMode.value === 'register') {
    if (!authForm.nickname.trim()) {
      return '请输入昵称。'
    }
    if (authForm.nickname.trim().length > 50) {
      return '昵称不能超过 50 个字符。'
    }
  }

  if (!authForm.password) {
    return '请输入密码。'
  }
  const passwordBytes = utf8ByteLength(authForm.password)
  if (passwordBytes < 8 || passwordBytes > 72) {
    return '密码需要为 8–72 个 UTF-8 字节。'
  }
  if (authMode.value === 'register' && authForm.password !== authForm.confirmPassword) {
    return '两次输入的密码不一致。'
  }
  return ''
}

function switchAuthMode(mode) {
  authMode.value = mode
  authError.value = ''
  authSuccess.value = ''
  authForm.password = ''
  authForm.confirmPassword = ''
  if (mode === 'login') {
    authForm.nickname = ''
  }
}

function authErrorMessage(error) {
  if (error instanceof AuthApiError) {
    if (error.code === 'EMAIL_ALREADY_REGISTERED') {
      return '该邮箱已注册，可以直接登录。'
    }
    if (error.code === 'INVALID_CREDENTIALS' || error.status === 401) {
      return '邮箱或密码错误。'
    }
    if (error.code === 'INVALID_REQUEST' || error.status === 400) {
      return '提交的信息不符合要求，请检查后重试。'
    }
    return error.message
  }
  return error?.message || '认证请求暂时无法完成，请稍后重试。'
}

async function refreshCurrentUser() {
  authController?.abort()
  authController = new AbortController()
  authChecking.value = true
  try {
    currentUser.value = await fetchCurrentUser(authController.signal)
  } catch (error) {
    if (error.name !== 'AbortError' && error.status !== 401) {
      authError.value = '暂时无法确认登录状态，请稍后重试。'
    }
    currentUser.value = null
  } finally {
    authChecking.value = false
  }
}

async function submitAuth() {
  authError.value = ''
  authSuccess.value = ''
  const validationError = validateAuthForm()
  if (validationError) {
    authError.value = validationError
    return
  }

  authLoading.value = true
  try {
    if (authMode.value === 'register') {
      await register({
        email: authForm.email.trim(),
        nickname: authForm.nickname.trim(),
        password: authForm.password,
      })
      authMode.value = 'login'
      authForm.nickname = ''
      authForm.password = ''
      authForm.confirmPassword = ''
      authSuccess.value = '注册成功，请使用新账户登录。'
    } else {
      currentUser.value = await login({
        email: authForm.email.trim(),
        password: authForm.password,
      })
      authForm.password = ''
      authForm.confirmPassword = ''
      authSuccess.value = `登录成功，欢迎回来，${currentUser.value.nickname}。`
    }
  } catch (error) {
    if (error.name !== 'AbortError') {
      authError.value = authErrorMessage(error)
    }
  } finally {
    authLoading.value = false
  }
}

async function logoutCurrentUser() {
  authError.value = ''
  authSuccess.value = ''
  authLoading.value = true
  try {
    await logout()
    currentUser.value = null
    authMode.value = 'login'
    authForm.password = ''
    authForm.confirmPassword = ''
    authSuccess.value = '已退出登录。'
  } catch (error) {
    authError.value = authErrorMessage(error)
  } finally {
    authLoading.value = false
  }
}

onMounted(() => {
  loadGames()
  refreshCurrentUser()
})
</script>

<template>
  <main class="catalog-shell">
    <header class="catalog-header">
      <div>
        <p class="brand">JoyLink</p>
        <h1 id="page-title">Switch 卡带目录</h1>
        <p class="subtitle">先找到想玩的，再决定是否租回家。</p>
      </div>
      <span class="readonly-badge">只读浏览</span>
    </header>

    <section class="auth-panel" aria-labelledby="auth-title">
      <div class="section-heading auth-heading">
        <div>
          <p class="eyebrow">ACCOUNT</p>
          <h2 id="auth-title">{{ currentUser ? '当前账户' : authMode === 'login' ? '登录 JoyLink' : '创建顾客账户' }}</h2>
        </div>
        <p class="section-hint">登录后可继续使用需要身份的功能</p>
      </div>

      <div v-if="authChecking" class="auth-status" role="status">正在确认登录状态…</div>

      <div v-else-if="currentUser" class="auth-session">
        <div>
          <p class="auth-user-name">{{ currentUser.nickname }}</p>
          <p class="auth-user-meta">{{ currentUser.email }} · {{ currentUser.role }}</p>
        </div>
        <button class="secondary-button auth-action" type="button" :disabled="authLoading" @click="logoutCurrentUser">
          {{ authLoading ? '处理中…' : '退出登录' }}
        </button>
      </div>

      <template v-else>
        <div class="auth-tabs" role="tablist" aria-label="认证方式">
          <button
            type="button"
            :class="['auth-tab', { active: authMode === 'login' }]"
            :aria-selected="authMode === 'login'"
            role="tab"
            @click="switchAuthMode('login')"
          >
            登录
          </button>
          <button
            type="button"
            :class="['auth-tab', { active: authMode === 'register' }]"
            :aria-selected="authMode === 'register'"
            role="tab"
            @click="switchAuthMode('register')"
          >
            注册
          </button>
        </div>

        <form class="auth-form" novalidate @submit.prevent="submitAuth">
          <label>
            <span>邮箱</span>
            <input
              v-model="authForm.email"
              type="email"
              name="email"
              autocomplete="email"
              placeholder="you@example.com"
              required
            />
          </label>

          <label v-if="authMode === 'register'">
            <span>昵称</span>
            <input
              v-model="authForm.nickname"
              type="text"
              name="nickname"
              autocomplete="nickname"
              maxlength="50"
              placeholder="用于展示的昵称"
              required
            />
          </label>

          <label>
            <span>密码</span>
            <input
              v-model="authForm.password"
              type="password"
              name="password"
              :autocomplete="authMode === 'login' ? 'current-password' : 'new-password'"
              minlength="8"
              maxlength="72"
              placeholder="8–72 个 UTF-8 字节"
              required
            />
          </label>

          <label v-if="authMode === 'register'">
            <span>确认密码</span>
            <input
              v-model="authForm.confirmPassword"
              type="password"
              name="confirmPassword"
              autocomplete="new-password"
              minlength="8"
              maxlength="72"
              placeholder="再次输入密码"
              required
            />
          </label>

          <button class="primary-button auth-submit" type="submit" :disabled="authLoading">
            {{ authLoading ? '提交中…' : authMode === 'login' ? '登录' : '注册' }}
          </button>
        </form>
      </template>

      <p v-if="authError" class="auth-message auth-error" role="alert">{{ authError }}</p>
      <p v-if="authSuccess" class="auth-message auth-success" role="status">{{ authSuccess }}</p>
    </section>

    <section class="filter-panel" aria-labelledby="filter-title">
      <div class="section-heading">
        <div>
          <p class="eyebrow">CATALOG</p>
          <h2 id="filter-title">查找卡带</h2>
        </div>
        <p class="section-hint">当前只读取公开、在架的游戏目录</p>
      </div>

      <form class="filter-form" @submit.prevent="applyFilters">
        <label class="search-field">
          <span>关键词</span>
          <input
            v-model="filters.keyword"
            type="search"
            placeholder="按游戏名称搜索"
            autocomplete="off"
          />
        </label>

        <label>
          <span>分类 ID</span>
          <input v-model="filters.categoryId" type="number" min="1" inputmode="numeric" placeholder="可选" />
        </label>

        <label>
          <span>语言代码</span>
          <input v-model="filters.languageCode" type="text" placeholder="如 zh-CN" />
        </label>

        <label>
          <span>支持人数</span>
          <input v-model="filters.players" type="number" min="1" inputmode="numeric" placeholder="可选" />
        </label>

        <label class="checkbox-field">
          <input v-model="filters.availableOnly" type="checkbox" />
          <span>只看有库存</span>
        </label>

        <div class="form-actions">
          <button class="primary-button" type="submit" :disabled="loading">
            {{ loading ? '查询中…' : '查询目录' }}
          </button>
          <button class="text-button" type="button" :disabled="loading" @click="resetFilters">
            重置
          </button>
        </div>
      </form>
    </section>

    <section class="results-section" aria-live="polite" aria-labelledby="results-title">
      <div class="results-heading">
        <div>
          <p class="eyebrow">RESULTS</p>
          <h2 id="results-title">可浏览卡带</h2>
        </div>
        <p v-if="!loading && !errorMessage" class="result-count">共 {{ total }} 条</p>
      </div>

      <div v-if="loading" class="state-card" role="status">
        <span class="loading-dot" aria-hidden="true"></span>
        <p>正在读取目录…</p>
      </div>

      <div v-else-if="errorMessage" class="state-card error-state" role="alert">
        <p class="state-title">目录暂时不可用</p>
        <p>{{ errorMessage }}</p>
        <button class="secondary-button" type="button" @click="loadGames()">再试一次</button>
      </div>

      <div v-else-if="items.length" class="game-grid">
        <article v-for="game in items" :key="game.id" class="game-card">
          <div class="cover-frame">
            <img v-if="game.coverUrl" :src="game.coverUrl" :alt="`${game.name} 封面`" />
            <span v-else class="cover-placeholder">暂未上传封面</span>
          </div>
          <div class="game-content">
            <div class="game-title-row">
              <div>
                <p class="category-label">{{ game.categoryName || '未分类' }}</p>
                <h3>{{ game.name }}</h3>
              </div>
              <span :class="['stock-badge', { available: game.availableQuantity > 0 }]">
                {{ game.availableQuantity > 0 ? '可租' : '无库存' }}
              </span>
            </div>
            <p class="game-description">{{ game.description || '暂无简介' }}</p>
            <dl class="game-meta">
              <div>
                <dt>人数</dt>
                <dd>{{ formatPlayers(game) }}</dd>
              </div>
              <div>
                <dt>日租</dt>
                <dd>{{ formatMoney(game.dailyRent) }}</dd>
              </div>
              <div>
                <dt>库存</dt>
                <dd>{{ game.availableQuantity ?? 0 }} / {{ game.totalQuantity ?? 0 }}</dd>
              </div>
            </dl>
            <p class="language-line">语言：{{ formatLanguages(game.languages) }}</p>
            <button class="detail-button" type="button" @click="openDetail(game)">查看详情</button>
          </div>
        </article>
      </div>

      <div v-else class="state-card empty-state">
        <div class="empty-mark" aria-hidden="true">◌</div>
        <p class="state-title">{{ emptyTitle }}</p>
        <p>{{ emptyDescription }}</p>
      </div>

      <nav v-if="!loading && !errorMessage && total > 0" class="pagination" aria-label="目录分页">
        <button type="button" :disabled="page <= 1" @click="changePage(page - 1)">上一页</button>
        <span>第 {{ page }} / {{ totalPages }} 页</span>
        <button type="button" :disabled="page >= totalPages" @click="changePage(page + 1)">下一页</button>
      </nav>
    </section>

    <div v-if="detailOpen" class="dialog-backdrop" @click.self="closeDetail">
      <section class="detail-dialog" role="dialog" aria-modal="true" aria-labelledby="detail-title">
        <button class="dialog-close" type="button" aria-label="关闭详情" @click="closeDetail">×</button>
        <div v-if="selectedGame" class="detail-body">
          <div class="detail-cover cover-frame">
            <img v-if="selectedGame.coverUrl" :src="selectedGame.coverUrl" :alt="`${selectedGame.name} 封面`" />
            <span v-else class="cover-placeholder">暂未上传封面</span>
          </div>
          <div>
            <p class="category-label">{{ selectedGame.categoryName || '未分类' }}</p>
            <h2 id="detail-title">{{ selectedGame.name }}</h2>
            <p class="detail-description">{{ selectedGame.description || '暂无简介' }}</p>
            <p v-if="detailLoading" class="detail-status">正在读取最新详情…</p>
            <p v-if="detailError" class="detail-status detail-error">{{ detailError }}</p>
            <dl class="detail-list">
              <div><dt>支持人数</dt><dd>{{ formatPlayers(selectedGame) }}</dd></div>
              <div><dt>语言</dt><dd>{{ formatLanguages(selectedGame.languages) }}</dd></div>
              <div><dt>日租金</dt><dd>{{ formatMoney(selectedGame.dailyRent) }}</dd></div>
              <div><dt>押金</dt><dd>{{ formatMoney(selectedGame.deposit) }}</dd></div>
              <div><dt>可租库存</dt><dd>{{ selectedGame.availableQuantity ?? 0 }}</dd></div>
            </dl>
          </div>
        </div>
      </section>
    </div>
  </main>
</template>
