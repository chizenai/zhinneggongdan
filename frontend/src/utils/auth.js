const TokenKey = 'ticket_token'
const UserKey = 'ticket_user'
const PermissionsKey = 'ticket_permissions'
const RolesKey = 'ticket_roles'

export function getToken() {
  return localStorage.getItem(TokenKey)
}

export function setToken(token) {
  return localStorage.setItem(TokenKey, token)
}

export function removeToken() {
  return localStorage.removeItem(TokenKey)
}

export function getUser() {
  const user = localStorage.getItem(UserKey)
  return user ? JSON.parse(user) : null
}

export function setUser(user) {
  return localStorage.setItem(UserKey, JSON.stringify(user))
}

export function removeUser() {
  return localStorage.removeItem(UserKey)
}

export function getPermissions() {
  const permissions = localStorage.getItem(PermissionsKey)
  return permissions ? JSON.parse(permissions) : []
}

export function setPermissions(permissions) {
  return localStorage.setItem(PermissionsKey, JSON.stringify(permissions))
}

export function removePermissions() {
  return localStorage.removeItem(PermissionsKey)
}

export function getRoles() {
  const roles = localStorage.getItem(RolesKey)
  return roles ? JSON.parse(roles) : []
}

export function setRoles(roles) {
  return localStorage.setItem(RolesKey, JSON.stringify(roles))
}

export function removeRoles() {
  return localStorage.removeItem(RolesKey)
}

export function hasRole(roleKey) {
  const roles = getRoles()
  return roles.some(role => role.roleKey === roleKey)
}

export function isAdmin() {
  return hasRole('admin')
}

export function isOperator() {
  return hasRole('operator') || hasRole('admin')
}

export function clearAuth() {
  removeToken()
  removeUser()
  removePermissions()
  removeRoles()
}
