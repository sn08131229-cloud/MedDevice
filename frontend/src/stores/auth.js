import { computed, ref } from 'vue'
import { defineStore } from 'pinia'
import { authApi } from '@/api/auth'

export const useAuthStore = defineStore('auth', () => {
  const token = ref(localStorage.getItem('token') || '')
  const userId = ref(Number(localStorage.getItem('userId')) || 0)
  const username = ref(localStorage.getItem('username') || '')
  const realName = ref(localStorage.getItem('realName') || '')
  const role = ref(localStorage.getItem('role') || '')
  const orgId = ref(Number(localStorage.getItem('orgId')) || 0)
  const orgName = ref(localStorage.getItem('orgName') || '')

  const isLoggedIn = computed(() => !!token.value)

  async function login(usernameValue, password) {
    const data = await authApi.login({ username: usernameValue, password })
    token.value = data.token
    userId.value = data.userId
    username.value = data.username
    realName.value = data.realName
    role.value = data.role
    orgId.value = data.orgId
    orgName.value = data.orgName
    localStorage.setItem('token', data.token)
    localStorage.setItem('userId', String(data.userId))
    localStorage.setItem('username', data.username)
    localStorage.setItem('realName', data.realName)
    localStorage.setItem('role', data.role)
    localStorage.setItem('orgId', String(data.orgId))
    localStorage.setItem('orgName', data.orgName)
  }

  function logout() {
    token.value = ''
    userId.value = 0
    username.value = ''
    realName.value = ''
    role.value = ''
    orgId.value = 0
    orgName.value = ''
    localStorage.clear()
  }

  function hasRole(...roles) {
    return roles.includes(role.value)
  }

  return { token, userId, username, realName, role, orgId, orgName, isLoggedIn, login, logout, hasRole }
})
