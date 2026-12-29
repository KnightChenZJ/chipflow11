
<template>
  <div class="page-container">
    <!-- 页面标题 -->
    <div class="page-header">
      <div>
        <h2>用户管理</h2>
        <p>管理系统用户信息、账号状态及角色权限</p>
      </div>

      <div class="header-actions">
        <el-button type="primary" @click="openCreateDialog">
          <el-icon><Plus /></el-icon>
          新增用户
        </el-button>

        <el-button @click="loadUsers">
          <el-icon><Refresh /></el-icon>
          刷新
        </el-button>
      </div>
    </div>

    <!-- 用户统计 -->
    <div class="stats-row">
      <el-card shadow="never" class="stat-card">
        <div class="stat-label">用户总数</div>
        <div class="stat-value">{{ total }}</div>
        <div class="stat-description">系统注册用户</div>
      </el-card>

      <el-card shadow="never" class="stat-card">
        <div class="stat-label">当前页启用用户</div>
        <div class="stat-value active-value">{{ activeCount }}</div>
        <div class="stat-description">当前页统计</div>
      </el-card>

      <el-card shadow="never" class="stat-card">
        <div class="stat-label">当前页禁用用户</div>
        <div class="stat-value inactive-value">{{ inactiveCount }}</div>
        <div class="stat-description">当前页统计</div>
      </el-card>
    </div>

    <!-- 用户列表 -->
    <el-card shadow="never" class="table-card">
      <!-- 搜索工具栏 -->
      <div class="toolbar">
        <div class="search-group">
          <el-input
              v-model="keyword"
              placeholder="搜索账号、姓名或手机号"
              clearable
              style="width: 280px"
              @keyup.enter="handleSearch"
          >
            <template #prefix>
              <el-icon><Search /></el-icon>
            </template>
          </el-input>

          <el-select
              v-model="status"
              placeholder="账号状态"
              clearable
              style="width: 140px"
          >
            <el-option label="启用" :value="1" />
            <el-option label="禁用" :value="0" />
          </el-select>

          <el-button type="primary" @click="handleSearch">
            <el-icon><Search /></el-icon>
            查询
          </el-button>

          <el-button @click="handleReset">
            重置
          </el-button>
        </div>
      </div>

      <!-- 用户表格 -->
      <el-table
          :data="users"
          v-loading="loading"
          stripe
          style="width: 100%"
          empty-text="暂无用户数据"
      >
        <el-table-column prop="id" label="用户ID" width="85" />

        <el-table-column
            prop="username"
            label="登录账号"
            min-width="140"
        />

        <el-table-column
            prop="realName"
            label="真实姓名"
            min-width="130"
        />

        <el-table-column
            prop="phone"
            label="手机号"
            min-width="140"
        >
          <template #default="{ row }">
            {{ row.phone || '-' }}
          </template>
        </el-table-column>

        <el-table-column
            prop="email"
            label="邮箱"
            min-width="180"
        >
          <template #default="{ row }">
            {{ row.email || '-' }}
          </template>
        </el-table-column>

        <el-table-column label="角色" min-width="150">
          <template #default="{ row }">
            <div class="role-list">
              <el-tag
                  v-for="role in row.roles || []"
                  :key="role"
                  size="small"
                  effect="plain"
              >
                {{ role }}
              </el-tag>

              <span
                  v-if="!row.roles || row.roles.length === 0"
                  class="empty-role"
              >
                暂无角色
              </span>
            </div>
          </template>
        </el-table-column>

        <el-table-column label="账号状态" width="110">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'info'">
              {{ row.status === 1 ? '启用' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>

        <el-table-column
            prop="createdAt"
            label="创建时间"
            min-width="175"
        >
          <template #default="{ row }">
            {{ formatDate(row.createdAt) }}
          </template>
        </el-table-column>

        <!-- 操作列 -->
        <el-table-column
            label="操作"
            width="120"
            fixed="right"
            align="center"
        >
          <template #default="{ row }">
            <el-button
                v-if="row.status === 1"
                type="danger"
                link
                @click="handleStatusChange(row)"
            >
              禁用
            </el-button>

            <el-button
                v-else
                type="success"
                link
                @click="handleStatusChange(row)"
            >
              启用
            </el-button>
          </template>
        </el-table-column>

      </el-table>

      <!-- 分页 -->
      <div class="table-footer">
        <div class="total-text">
          共 {{ total }} 条用户记录
        </div>

        <el-pagination
            v-model:current-page="pageNum"
            v-model:page-size="pageSize"
            :total="total"
            :page-sizes="[10, 20, 50, 100]"
            layout="total, sizes, prev, pager, next, jumper"
            @size-change="handleSizeChange"
            @current-change="handleCurrentChange"
        />
      </div>
    </el-card>

    <!-- 新增用户弹窗 -->
    <el-dialog
        v-model="dialogVisible"
        title="新增用户"
        width="560px"
        destroy-on-close
        @closed="resetCreateForm"
    >
      <el-form
          ref="createFormRef"
          :model="createForm"
          :rules="createRules"
          label-width="100px"
          label-position="right"
      >
        <el-form-item label="登录账号" prop="username">
          <el-input
              v-model="createForm.username"
              placeholder="请输入登录账号"
              maxlength="50"
              clearable
          />
        </el-form-item>

        <el-form-item label="初始密码" prop="password">
          <el-input
              v-model="createForm.password"
              type="password"
              placeholder="请输入初始密码（至少8位）"
              maxlength="64"
              show-password
          />
        </el-form-item>

        <el-form-item label="真实姓名" prop="realName">
          <el-input
              v-model="createForm.realName"
              placeholder="请输入真实姓名"
              maxlength="50"
              clearable
          />
        </el-form-item>

        <el-form-item label="手机号" prop="phone">
          <el-input
              v-model="createForm.phone"
              placeholder="请输入手机号（选填）"
              maxlength="20"
              clearable
          />
        </el-form-item>

        <el-form-item label="邮箱" prop="email">
          <el-input
              v-model="createForm.email"
              placeholder="请输入邮箱（选填）"
              maxlength="100"
              clearable
          />
        </el-form-item>

        <el-form-item label="用户角色" prop="roleCodes">
          <el-checkbox-group v-model="createForm.roleCodes">
            <el-checkbox value="ADMIN">
              系统管理员
            </el-checkbox>

            <el-checkbox value="ENGINEER">
              工程师
            </el-checkbox>

            <el-checkbox value="PRODUCTION">
              生产人员
            </el-checkbox>

            <el-checkbox value="QUALITY">
              质量人员
            </el-checkbox>

            <el-checkbox value="EQUIPMENT">
              设备人员
            </el-checkbox>
          </el-checkbox-group>
        </el-form-item>
      </el-form>

      <template #footer>
        <div class="dialog-footer">
          <el-button @click="dialogVisible = false">
            取消
          </el-button>

          <el-button
              type="primary"
              :loading="submitLoading"
              @click="handleCreateUser"
          >
            确认新增
          </el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'

import {
  Search,
  Refresh,
  Plus
} from '@element-plus/icons-vue'

import {
  getUserPageApi,
  createUserApi,
  updateUserStatusApi
} from '../../api/users'

// 用户数据
const users = ref([])

// 加载状态
const loading = ref(false)

// 搜索条件
const keyword = ref('')
const status = ref(null)

// 分页参数
const pageNum = ref(1)
const pageSize = ref(10)
const total = ref(0)

// 新增用户弹窗
const dialogVisible = ref(false)
const submitLoading = ref(false)
const createFormRef = ref(null)

// 新增用户表单
const createForm = ref({
  username: '',
  password: '',
  realName: '',
  phone: '',
  email: '',
  roleCodes: []
})

// 表单校验规则
const createRules = {
  username: [
    { required: true, message: '请输入登录账号', trigger: 'blur' },
    { max: 50, message: '账号不能超过50个字符', trigger: 'blur' }
  ],

  password: [
    { required: true, message: '请输入初始密码', trigger: 'blur' },
    { min: 8, max: 64, message: '密码长度必须在8到64个字符之间', trigger: 'blur' }
  ],

  realName: [
    { required: true, message: '请输入真实姓名', trigger: 'blur' },
    { max: 50, message: '姓名不能超过50个字符', trigger: 'blur' }
  ],

  phone: [
    { max: 20, message: '手机号不能超过20个字符', trigger: 'blur' }
  ],

  email: [
    {
      validator: (rule, value, callback) => {
        if (!value) {
          callback()
          return
        }

        const emailPattern = /^[^\s@]+@[^\s@]+\.[^\s@]+$/

        if (!emailPattern.test(value)) {
          callback(new Error('邮箱格式不正确'))
        } else {
          callback()
        }
      },
      trigger: 'blur'
    }
  ],

  roleCodes: [
    {
      type: 'array',
      required: true,
      min: 1,
      message: '请至少选择一个用户角色',
      trigger: 'change'
    }
  ]
}

// 当前页启用用户数量
const activeCount = computed(() =>
    users.value.filter(user => user.status === 1).length
)

// 当前页禁用用户数量
const inactiveCount = computed(() =>
    users.value.filter(user => user.status === 0).length
)

// 格式化时间
function formatDate(value) {
  if (!value) return '-'
  return String(value).replace('T', ' ')
}

// 加载用户数据
async function loadUsers() {
  loading.value = true

  try {
    const response = await getUserPageApi({
      keyword: keyword.value.trim(),
      status: status.value,
      pageNum: pageNum.value,
      pageSize: pageSize.value
    })

    if (response?.code !== 200) {
      throw new Error(response?.message || '用户数据加载失败')
    }

    const data = response.data

    users.value = data?.records || []
    total.value = data?.total || 0

  } catch (error) {
    ElMessage.error(error.message || '用户数据加载失败')
  } finally {
    loading.value = false
  }
}

// 查询
function handleSearch() {
  pageNum.value = 1
  loadUsers()
}

// 重置
function handleReset() {
  keyword.value = ''
  status.value = null
  pageNum.value = 1
  loadUsers()
}

// 切换每页数量
function handleSizeChange(size) {
  pageSize.value = size
  pageNum.value = 1
  loadUsers()
}

// 切换页码
function handleCurrentChange(page) {
  pageNum.value = page
  loadUsers()
}

// 打开新增用户弹窗
function openCreateDialog() {
  dialogVisible.value = true
}

// 重置新增用户表单
function resetCreateForm() {
  createForm.value = {
    username: '',
    password: '',
    realName: '',
    phone: '',
    email: '',
    roleCodes: []
  }

  createFormRef.value?.clearValidate()
}

// 提交新增用户
async function handleCreateUser() {
  if (!createFormRef.value || submitLoading.value) {
    return
  }

  try {
    await createFormRef.value.validate()

    submitLoading.value = true

    const requestData = {
      username: createForm.value.username.trim(),
      password: createForm.value.password,
      realName: createForm.value.realName.trim(),
      phone: createForm.value.phone.trim() || null,
      email: createForm.value.email.trim() || null,
      roleCodes: [...createForm.value.roleCodes]
    }

    const response = await createUserApi(requestData)

    if (response?.code !== 200) {
      throw new Error(response?.message || '用户创建失败')
    }

    ElMessage.success('用户创建成功')

    dialogVisible.value = false

    // 返回第一页，刷新用户列表
    pageNum.value = 1
    await loadUsers()

  } catch (error) {
    if (error === false) {
      return
    }

    ElMessage.error(
        error.message || '用户创建失败，请检查输入信息'
    )
  } finally {
    submitLoading.value = false
  }
}



// 修改用户账号状态
async function handleStatusChange(row) {
  const newStatus = row.status === 1 ? 0 : 1
  const actionText = newStatus === 1 ? '启用' : '禁用'

  try {
    await ElMessageBox.confirm(
        `确定要${actionText}用户「${row.username}」吗？`,
        '操作确认',
        {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        }
    )

    await updateUserStatusApi(row.id, newStatus)

    ElMessage.success(`用户${actionText}成功`)

    // 重新加载用户列表
    await loadUsers()
  } catch (error) {
    // 用户取消操作时不提示错误
    if (error !== 'cancel' && error !== 'close') {
      console.error('修改用户状态失败：', error)
    }
  }
}


// 页面初始化
onMounted(() => {
  loadUsers()
})
</script>

<style scoped>
.page-container {
  width: 100%;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 22px;
}

.page-header h2 {
  margin: 0 0 8px;
  font-size: 22px;
  color: #17243b;
}

.page-header p {
  margin: 0;
  color: #8792a5;
  font-size: 13px;
}

.header-actions {
  display: flex;
  align-items: center;
  gap: 10px;
}

.stats-row {
  display: grid;
  grid-template-columns: repeat(3, minmax(0, 1fr));
  gap: 18px;
  margin-bottom: 20px;
}

.stat-card {
  border-radius: 10px;
}

.stat-label {
  color: #8792a5;
  font-size: 13px;
}

.stat-value {
  margin-top: 12px;
  color: #17243b;
  font-size: 28px;
  font-weight: 600;
}

.active-value {
  color: #16a36a;
}

.inactive-value {
  color: #909399;
}

.stat-description {
  margin-top: 6px;
  color: #a0a8b6;
  font-size: 12px;
}

.table-card {
  border-radius: 10px;
}

.toolbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.search-group {
  display: flex;
  align-items: center;
  flex-wrap: wrap;
  gap: 10px;
}

.role-list {
  display: flex;
  flex-wrap: wrap;
  gap: 5px;
}

.empty-role {
  color: #a0a8b6;
  font-size: 13px;
}

.table-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 16px;
  padding-top: 20px;
}

.total-text {
  color: #8792a5;
  font-size: 13px;
  white-space: nowrap;
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
}

@media (max-width: 900px) {
  .table-footer {
    align-items: flex-start;
    flex-direction: column;
  }
}

@media (max-width: 760px) {
  .stats-row {
    grid-template-columns: 1fr;
  }

  .page-header {
    align-items: flex-start;
    gap: 12px;
  }

  .header-actions {
    flex-shrink: 0;
  }

  .search-group {
    width: 100%;
  }

  .search-group .el-input,
  .search-group .el-select {
    width: 100% !important;
  }
}
</style>
