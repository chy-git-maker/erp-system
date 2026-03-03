import request from './request'

export const userApi = {
  page: (params) => request.get('/system/user/page', { params }),
  getById: (id) => request.get(`/system/user/${id}`),
  save: (data) => request.post('/system/user', data),
  update: (data) => request.put('/system/user', data),
  delete: (id) => request.delete(`/system/user/${id}`),
  roleIds: (id) => request.get(`/system/user/${id}/roleIds`),
  updateRoles: (id, roleIds) => request.put(`/system/user/${id}/roles`, roleIds)
}

export const roleApi = {
  page: (params) => request.get('/system/role/page', { params }),
  list: () => request.get('/system/role/list'),
  getById: (id) => request.get(`/system/role/${id}`),
  save: (data) => request.post('/system/role', data),
  update: (data) => request.put('/system/role', data),
  delete: (id) => request.delete(`/system/role/${id}`),
  menuIds: (id) => request.get(`/system/role/${id}/menuIds`),
  updateMenus: (id, menuIds) => request.put(`/system/role/${id}/menus`, menuIds)
}

export const deptApi = {
  tree: () => request.get('/system/dept/tree'),
  getById: (id) => request.get(`/system/dept/${id}`),
  save: (data) => request.post('/system/dept', data),
  update: (data) => request.put('/system/dept', data),
  delete: (id) => request.delete(`/system/dept/${id}`)
}

export const menuApi = {
  tree: () => request.get('/system/menu/tree'),
  getById: (id) => request.get(`/system/menu/${id}`),
  save: (data) => request.post('/system/menu', data),
  update: (data) => request.put('/system/menu', data),
  delete: (id) => request.delete(`/system/menu/${id}`)
}

export const dictApi = {
  typeList: (params) => request.get('/system/dict/type/list', { params }),
  dataByType: (dictType) => request.get(`/system/dict/data/type/${dictType}`),
  dataList: (params) => request.get('/system/dict/data/list', { params }),
  saveType: (data) => request.post('/system/dict/type', data),
  updateType: (data) => request.put('/system/dict/type', data),
  saveData: (data) => request.post('/system/dict/data', data),
  updateData: (data) => request.put('/system/dict/data', data),
  deleteType: (id) => request.delete(`/system/dict/type/${id}`),
  deleteData: (id) => request.delete(`/system/dict/data/${id}`)
}

export const configApi = {
  list: (params) => request.get('/system/config/list', { params }),
  getByKey: (key) => request.get(`/system/config/key/${key}`),
  save: (data) => request.post('/system/config', data),
  update: (data) => request.put('/system/config', data),
  delete: (id) => request.delete(`/system/config/${id}`)
}

export const logApi = {
  page: (params) => request.get('/system/log/page', { params })
}

export const notificationApi = {
  list: (params) => request.get('/system/notification/list', { params }),
  unreadCount: () => request.get('/system/notification/unreadCount'),
  read: (id) => request.put(`/system/notification/read/${id}`)
}
