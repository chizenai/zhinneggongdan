import { createStore } from 'vuex'
import { getToken, setToken, removeToken, getUser, setUser, removeUser, getPermissions, setPermissions, removePermissions, getRoles, setRoles, removeRoles, clearAuth } from '../utils/auth'
import { login, logout, getInfo } from '../api/auth'

export default createStore({
  state: {
    token: getToken(),
    user: getUser(),
    permissions: getPermissions(),
    roles: getRoles(),
    sidebarCollapsed: false
  },
  getters: {
    isLoggedIn: state => !!state.token,
    isAdmin: state => state.roles && state.roles.some(r => r.roleKey === 'admin'),
    isOperator: state => state.roles && state.roles.some(r => r.roleKey === 'operator' || r.roleKey === 'admin'),
    userName: state => state.user ? state.user.nickName : '',
    userAvatar: state => state.user ? state.user.avatar : '',
    menuList: state => state.permissions || []
  },
  mutations: {
    SET_TOKEN(state, token) {
      state.token = token
      if (token) {
        setToken(token)
      } else {
        removeToken()
      }
    },
    SET_USER(state, user) {
      state.user = user
      if (user) {
        setUser(user)
      } else {
        removeUser()
      }
    },
    SET_PERMISSIONS(state, permissions) {
      state.permissions = permissions
      if (permissions) {
        setPermissions(permissions)
      } else {
        removePermissions()
      }
    },
    SET_ROLES(state, roles) {
      state.roles = roles
      if (roles) {
        setRoles(roles)
      } else {
        removeRoles()
      }
    },
    TOGGLE_SIDEBAR(state) {
      state.sidebarCollapsed = !state.sidebarCollapsed
    },
    CLEAR_STATE(state) {
      state.token = null
      state.user = null
      state.permissions = []
      state.roles = []
      clearAuth()
    }
  },
  actions: {
    async login({ commit }, loginForm) {
      try {
        const res = await login(loginForm)
        const { token, user, permissions, roles } = res.data
        commit('SET_TOKEN', token)
        commit('SET_USER', user)
        commit('SET_PERMISSIONS', permissions)
        commit('SET_ROLES', roles)
        return res
      } catch (error) {
        throw error
      }
    },
    
    async logout({ commit }) {
      try {
        await logout()
      } catch (error) {
        console.error('Logout error:', error)
      } finally {
        commit('CLEAR_STATE')
      }
    },
    
    async getInfo({ commit, state }) {
      if (!state.token) {
        throw new Error('No token')
      }
      try {
        const res = await getInfo()
        const { user, permissions, roles } = res.data
        commit('SET_USER', user)
        commit('SET_PERMISSIONS', permissions)
        commit('SET_ROLES', roles)
        return res
      } catch (error) {
        throw error
      }
    },
    
    toggleSidebar({ commit }) {
      commit('TOGGLE_SIDEBAR')
    }
  }
})
