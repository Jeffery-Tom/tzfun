import { defineStore } from 'pinia'

export const useUserStore = defineStore('user', {
  state: () => ({
    token: localStorage.getItem('tzfun_token') || '',
    role: localStorage.getItem('tzfun_role') || '',
    name: localStorage.getItem('tzfun_name') || '',
  }),
  getters: {
    isLogin: (state) => !!state.token,
    isAdmin: (state) => state.role === 'ADMIN',
  },
  actions: {
    setLogin({ token, role, name }) {
      this.token = token
      this.role = role
      this.name = name
      localStorage.setItem('tzfun_token', token)
      localStorage.setItem('tzfun_role', role)
      localStorage.setItem('tzfun_name', name)
    },
    setProfile({ name }) {
      this.name = name
      localStorage.setItem('tzfun_name', name)
    },
    logout() {
      this.token = ''
      this.role = ''
      this.name = ''
      localStorage.removeItem('tzfun_token')
      localStorage.removeItem('tzfun_role')
      localStorage.removeItem('tzfun_name')
    },
  },
})
