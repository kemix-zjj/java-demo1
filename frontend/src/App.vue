<script setup>
/**
 * 用户管理单页面。
 *
 * 数据流总览（以新增为例）：
 * submitForm → api/user.js createUser → api/request.js axios
 * → POST /api/users → 后端 Controller/Service/Mapper/MySQL
 * → Result JSON → request.js 响应拦截器拆包 → submitForm 继续执行
 * → loadList 重新拉取列表 → list 变化 → Vue 自动重新渲染 table。
 */
import { computed, onMounted, reactive, ref } from 'vue'
import {
  createUser,
  deleteUser,
  getUserById,
  getUserList,
  updateUser
} from './api/user'

// ---------------- 列表状态 ----------------
const list = ref([])          // 当前页数据（后端返回的 UserVO 数组）
const total = ref(0)          // 总条数（后端 count 查询结果）
const page = ref(1)           // 当前页码，从 1 开始
const size = ref(10)          // 每页条数，本页面固定 10 条
const loading = ref(false)    // 控制「加载中」和按钮禁用
const keyword = ref('')       // 输入框里的用户名关键字（未提交的编辑态）

// ---------------- 弹窗 / 表单状态 ----------------
const dialogVisible = ref(false)
const submitting = ref(false)
const formError = ref('')
// id 为 null 表示新增，有值表示编辑；其余字段和输入框双向绑定
const form = reactive({
  id: null,
  username: '',
  email: '',
  age: ''
})

// 总页数至少为 1，避免空列表时显示「第 1 / 0 页」
const totalPages = computed(() => Math.max(1, Math.ceil(total.value / size.value)))

/**
 * 页面挂载后触发第一次查询：
 * GET /api/users?page=1&size=10 → UserController.page → UserService.page → UserMapper.selectPage
 */
onMounted(() => {
  loadList()
})

/**
 * 加载当前页列表。
 * 触发请求：GET /api/users?page={page}&size={size}&username={keyword}
 * 对应后端：UserController.page → UserService.page → UserMapper.selectPage
 *
 * username 为空时不带这个参数，后端按「无该条件」处理，效果等于查全部。
 */
async function loadList() {
  loading.value = true
  try {
    const params = { page: page.value, size: size.value }
    const name = keyword.value.trim()
    if (name) {
      params.username = name
    }

    // request.js 已经拆过包，这里拿到的直接是 { list, total, page, size }
    const data = await getUserList(params)
    list.value = data.list
    total.value = data.total
  } catch (error) {
    // 错误提示已由 request.js 统一弹出，这里只需要保证 loading 能复位
    console.warn('加载用户列表失败', error)
  } finally {
    loading.value = false
  }
}

/**
 * 点击「新增用户」：只重置表单并打开弹窗，不发请求。
 * 真正的 POST 请求在 submitForm 里发出。
 */
function openCreate() {
  form.id = null
  form.username = ''
  form.email = ''
  form.age = ''
  formError.value = ''
  dialogVisible.value = true
}

/**
 * 点击「编辑」：先按 id 查详情，再把数据填进表单。
 * 触发请求：GET /api/users/{id} → UserController.getById → UserService.getById
 *
 * 说明：列表里其实已经有这条数据，这里特意再查一次，
 * 是为了让你看到「详情查询」的完整链路；也可以直接用 row 填充表单。
 */
async function openEdit(row) {
  try {
    const user = await getUserById(row.id)
    form.id = user.id
    form.username = user.username
    form.email = user.email
    form.age = user.age
    formError.value = ''
    dialogVisible.value = true
  } catch (error) {
    console.warn('查询用户详情失败', error)
  }
}

/**
 * 关闭弹窗（取消按钮 / 点击遮罩）。
 */
function closeDialog() {
  if (submitting.value) return
  dialogVisible.value = false
  formError.value = ''
}

/**
 * 提交表单：根据 form.id 判断新增还是编辑。
 *
 * 新增触发：POST /api/users → UserController.create → UserService.create
 * 编辑触发：PUT  /api/users/{id} → UserController.update → UserService.update
 *
 * 成功后关闭弹窗并重新 loadList()，让表格显示数据库里的最新数据。
 */
async function submitForm() {
  const username = form.username.trim()
  const email = form.email.trim()
  const age = Number(form.age)

  // 前端先做一遍简单校验，减少无意义的请求；后端 @Valid 才是最终防线
  if (!username) {
    formError.value = '请输入用户名'
    return
  }
  if (!email) {
    formError.value = '请输入邮箱'
    return
  }
  if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email)) {
    formError.value = '邮箱格式不正确'
    return
  }
  if (!Number.isInteger(age) || age < 0 || age > 150) {
    formError.value = '年龄必须是 0 ~ 150 之间的整数'
    return
  }

  const isEdit = Boolean(form.id)
  const payload = { username, email, age }

  submitting.value = true
  formError.value = ''
  try {
    if (isEdit) {
      await updateUser(form.id, payload)
    } else {
      await createUser(payload)
    }

    dialogVisible.value = false
    // 列表按 id 倒序，新增后回到第一页才能看到刚插入的数据
    if (!isEdit) {
      page.value = 1
    }
    await loadList()
  } catch (error) {
    // 后端校验失败（如用户名重复）的 message 已由 request.js 弹出
    console.warn(isEdit ? '更新用户失败' : '新增用户失败', error)
  } finally {
    submitting.value = false
  }
}

/**
 * 删除用户：confirm 确认后发请求，成功后刷新列表。
 * 触发请求：DELETE /api/users/{id} → UserController.delete → UserService.delete
 */
async function handleDelete(row) {
  const confirmed = window.confirm(`确定删除用户「${row.username}」吗？该操作不可恢复。`)
  if (!confirmed) return

  try {
    await deleteUser(row.id)
    // 如果删的是当前页最后一条，且不是第一页，就退回上一页，避免停在空页
    if (list.value.length === 1 && page.value > 1) {
      page.value -= 1
    }
    await loadList()
  } catch (error) {
    console.warn('删除用户失败', error)
  }
}

/** 上一页：页码减 1 后重新查询 */
function prevPage() {
  if (page.value <= 1) return
  page.value -= 1
  loadList()
}

/** 下一页：页码加 1 后重新查询 */
function nextPage() {
  if (page.value >= totalPages.value) return
  page.value += 1
  loadList()
}

/**
 * 搜索：把输入框内容作为 username 参数重新查询，并回到第一页。
 * 后端需要支持 page 接口的 username 模糊查询参数。
 */
function handleSearch() {
  page.value = 1
  loadList()
}

/** 清空搜索条件，回到全部数据的第一页 */
function resetSearch() {
  if (!keyword.value) return
  keyword.value = ''
  page.value = 1
  loadList()
}
</script>

<template>
  <div class="page">
    <header class="page-header">
      <div>
        <h1>用户管理</h1>
        <p class="subtitle">Vue3 + Spring Boot + MyBatis + MySQL 单页 CRUD 示例</p>
      </div>
      <button class="btn btn-primary" type="button" @click="openCreate">新增用户</button>
    </header>

    <section class="card">
      <div class="toolbar">
        <input
          v-model="keyword"
          class="search-input"
          type="text"
          maxlength="50"
          placeholder="按用户名搜索"
          @keyup.enter="handleSearch"
        />
        <button class="btn btn-primary" type="button" :disabled="loading" @click="handleSearch">
          搜索
        </button>
        <button class="btn" type="button" :disabled="loading || !keyword" @click="resetSearch">
          重置
        </button>
      </div>

      <table class="user-table">
        <thead>
          <tr>
            <th class="col-id">ID</th>
            <th>用户名</th>
            <th>邮箱</th>
            <th class="col-age">年龄</th>
            <th class="col-time">创建时间</th>
            <th class="col-actions">操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-if="loading">
            <td colspan="6" class="empty">加载中...</td>
          </tr>
          <tr v-else-if="list.length === 0">
            <td colspan="6" class="empty">暂无数据，点击右上角「新增用户」添加一条</td>
          </tr>
          <template v-else>
            <tr v-for="user in list" :key="user.id">
              <td class="col-id">{{ user.id }}</td>
              <td>{{ user.username }}</td>
              <td>{{ user.email }}</td>
              <td class="col-age">{{ user.age ?? '-' }}</td>
              <td class="col-time">{{ user.createdAt }}</td>
              <td class="col-actions">
                <button class="btn btn-link" type="button" @click="openEdit(user)">编辑</button>
                <button class="btn btn-link btn-danger" type="button" @click="handleDelete(user)">
                  删除
                </button>
              </td>
            </tr>
          </template>
        </tbody>
      </table>

      <footer class="pagination">
        <span class="total">共 {{ total }} 条</span>
        <button class="btn" type="button" :disabled="page <= 1 || loading" @click="prevPage">
          上一页
        </button>
        <span class="page-info">第 {{ page }} / {{ totalPages }} 页</span>
        <button
          class="btn"
          type="button"
          :disabled="page >= totalPages || loading"
          @click="nextPage"
        >
          下一页
        </button>
      </footer>
    </section>

    <!-- 新增 / 编辑共用弹窗：form.id 有值就是编辑 -->
    <div v-if="dialogVisible" class="modal-mask" @click.self="closeDialog">
      <div class="modal">
        <h2>{{ form.id ? '编辑用户' : '新增用户' }}</h2>

        <form @submit.prevent="submitForm">
          <label class="form-item">
            <span>用户名</span>
            <input
              v-model="form.username"
              type="text"
              maxlength="50"
              placeholder="请输入用户名"
            />
          </label>

          <label class="form-item">
            <span>邮箱</span>
            <input
              v-model="form.email"
              type="text"
              maxlength="100"
              placeholder="请输入邮箱"
            />
          </label>

          <label class="form-item">
            <span>年龄</span>
            <input
              v-model.number="form.age"
              type="number"
              min="0"
              max="150"
              placeholder="请输入年龄"
            />
          </label>

          <p v-if="formError" class="form-error">{{ formError }}</p>

          <div class="modal-actions">
            <button class="btn" type="button" :disabled="submitting" @click="closeDialog">
              取消
            </button>
            <button class="btn btn-primary" type="submit" :disabled="submitting">
              {{ submitting ? '提交中...' : '保存' }}
            </button>
          </div>
        </form>
      </div>
    </div>
  </div>
</template>
