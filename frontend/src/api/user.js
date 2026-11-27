import request from './request'

/**
 * 用户相关接口。
 *
 * 数据流中的位置：App.vue 调用这里的函数 → request.js 发出请求
 * → Vite 代理 → 后端 UserController 对应的方法。
 * 每个函数上方都标注了它对应的后端接口。
 */

/**
 * 分页查询用户列表
 * 对应后端：GET /api/users?page=1&size=10 → UserController.page → UserService.page
 *
 * @param {{ page: number, size: number }} params
 * @returns {Promise<{ list: Array, total: number, page: number, size: number }>}
 */
export function getUserList(params) {
  return request.get('/users', { params })
}

/**
 * 按 ID 查询单个用户
 * 对应后端：GET /api/users/{id} → UserController.getById → UserService.getById
 *
 * @param {number|string} id
 * @returns {Promise<object>} UserVO
 */
export function getUserById(id) {
  return request.get(`/users/${id}`)
}

/**
 * 新增用户
 * 对应后端：POST /api/users → UserController.create → UserService.create
 *
 * @param {{ username: string, email: string, age: number }} data
 * @returns {Promise<object>} 新增后的 UserVO（含 id 和创建时间）
 */
export function createUser(data) {
  return request.post('/users', data)
}

/**
 * 更新用户
 * 对应后端：PUT /api/users/{id} → UserController.update → UserService.update
 *
 * @param {number|string} id
 * @param {{ username: string, email: string, age: number }} data
 * @returns {Promise<null>} 成功时 data 为 null
 */
export function updateUser(id, data) {
  return request.put(`/users/${id}`, data)
}

/**
 * 删除用户
 * 对应后端：DELETE /api/users/{id} → UserController.delete → UserService.delete
 *
 * @param {number|string} id
 * @returns {Promise<null>} 成功时 data 为 null
 */
export function deleteUser(id) {
  return request.delete(`/users/${id}`)
}
