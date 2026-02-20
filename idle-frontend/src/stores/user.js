import { defineStore } from 'pinia'
import { ref } from 'vue'

export const useUserStore = defineStore('user', () => {
  // [cite: 27] Token 需存入 localStorage，利用插件自动持久化
  const token = ref('')
  const userInfo = ref({})

  function setToken(t) {
    token.value = t
  }

  function setUser(u) {
    userInfo.value = u
  }

  function logout() {
    token.value = ''
    userInfo.value = {}
  }

  return { token, userInfo, setToken, setUser, logout }
}, {
  persist: true // 开启持久化
})