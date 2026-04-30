<script setup>
import { onMounted, reactive, ref, computed } from "vue";

const apiBase = "http://localhost:8080/api/fruits";
const loading = ref(false);
const editingId = ref(null);
const categories = ref([]);
const lowStockFruits = ref([]);
const stockRecords = ref([]);
const showRecordsModal = ref(false);
const selectedFruit = ref(null);
const showRestockModal = ref(false);
const restockQuantity = ref(10);
const showDeleteConfirm = ref(false);
const deleteTarget = ref(null);

const fruits = ref([]);
const pagination = ref({
  page: 0,
  size: 10,
  totalPages: 0,
  totalElements: 0
});

const filters = reactive({
  keyword: "",
  category: "",
  minPrice: "",
  maxPrice: "",
  sortBy: "id",
  sortOrder: "asc"
});

const form = reactive({
  name: "",
  category: "",
  price: "",
  stock: "",
  lowStockThreshold: "10"
});

const formErrors = reactive({
  name: "",
  category: "",
  price: "",
  stock: ""
});

const toast = reactive({
  show: false,
  message: "",
  type: "success"
});

let toastTimer = null;

function showToast(message, type = "success") {
  if (toastTimer) clearTimeout(toastTimer);
  toast.message = message;
  toast.type = type;
  toast.show = true;
  toastTimer = setTimeout(() => {
    toast.show = false;
  }, 3000);
}

async function parseResponse(res) {
  const text = await res.text();
  if (!text) {
    return { success: res.ok, data: null };
  }
  try {
    return JSON.parse(text);
  } catch (e) {
    return { success: res.ok, data: text };
  }
}

function getErrorMessage(status, data) {
  if (data && data.message) {
    return data.message;
  }
  switch (status) {
    case 404:
      return "未找到该数据";
    case 400:
      return "请求参数错误";
    case 500:
      return "服务器内部错误";
    default:
      return `操作失败 (${status})`;
  }
}

function buildQueryParams() {
  const params = new URLSearchParams();
  if (filters.keyword) params.append("keyword", filters.keyword);
  if (filters.category) params.append("category", filters.category);
  if (filters.minPrice) params.append("minPrice", filters.minPrice);
  if (filters.maxPrice) params.append("maxPrice", filters.maxPrice);
  if (filters.sortBy) params.append("sortBy", filters.sortBy);
  if (filters.sortOrder) params.append("sortOrder", filters.sortOrder);
  params.append("page", pagination.value.page);
  params.append("size", pagination.value.size);
  return params;
}

async function fetchFruits() {
  loading.value = true;
  try {
    const params = buildQueryParams();
    const res = await fetch(`${apiBase}?${params}`);
    const data = await res.json();
    fruits.value = data.content;
    pagination.value.page = data.page;
    pagination.value.size = data.size;
    pagination.value.totalPages = data.totalPages;
    pagination.value.totalElements = data.totalElements;
  } finally {
    loading.value = false;
  }
}

async function fetchCategories() {
  try {
    const res = await fetch(`${apiBase}/categories`);
    categories.value = await res.json();
  } catch (e) {
    console.error("获取分类失败", e);
  }
}

async function fetchLowStockFruits() {
  try {
    const res = await fetch(`${apiBase}/low-stock`);
    lowStockFruits.value = await res.json();
  } catch (e) {
    console.error("获取低库存失败", e);
  }
}

async function fetchStockRecords(fruitId = null) {
  try {
    const url = fruitId 
      ? `${apiBase}/stock-records?fruitId=${fruitId}`
      : `${apiBase}/stock-records`;
    const res = await fetch(url);
    stockRecords.value = await res.json();
  } catch (e) {
    console.error("获取库存记录失败", e);
  }
}

function resetForm() {
  form.name = "";
  form.category = "";
  form.price = "";
  form.stock = "";
  form.lowStockThreshold = "10";
  editingId.value = null;
  resetErrors();
}

function resetErrors() {
  formErrors.name = "";
  formErrors.category = "";
  formErrors.price = "";
  formErrors.stock = "";
}

function validateForm() {
  resetErrors();
  let isValid = true;
  
  if (!form.name.trim()) {
    formErrors.name = "名称不能为空";
    isValid = false;
  }
  if (!form.category.trim()) {
    formErrors.category = "分类不能为空";
    isValid = false;
  }
  
  const price = Number(form.price);
  if (form.price === "" || isNaN(price)) {
    formErrors.price = "请输入有效的价格";
    isValid = false;
  } else if (price < 0) {
    formErrors.price = "价格不能为负数";
    isValid = false;
  }
  
  const stock = Number(form.stock);
  if (form.stock === "" || isNaN(stock)) {
    formErrors.stock = "请输入有效的库存";
    isValid = false;
  } else if (stock < 0) {
    formErrors.stock = "库存不能为负数";
    isValid = false;
  }
  
  return isValid;
}

async function submitForm() {
  if (!validateForm()) return;
  
  const payload = {
    name: form.name.trim(),
    category: form.category.trim(),
    price: Number(form.price),
    stock: Number(form.stock),
    lowStockThreshold: Number(form.lowStockThreshold) || 10
  };

  const isUpdate = editingId.value !== null;
  const url = isUpdate ? `${apiBase}/${editingId.value}` : apiBase;
  const method = isUpdate ? "PUT" : "POST";

  try {
    const res = await fetch(url, {
      method,
      headers: { "Content-Type": "application/json" },
      body: JSON.stringify(payload)
    });
    
    const data = await parseResponse(res);
    
    if (res.ok && data.success) {
      showToast(data.message, "success");
      resetForm();
      await fetchFruits();
      await fetchLowStockFruits();
    } else {
      showToast(getErrorMessage(res.status, data), "error");
    }
  } catch (e) {
    showToast("网络错误，请检查后端服务是否启动", "error");
  }
}

function startEdit(fruit) {
  editingId.value = fruit.id;
  form.name = fruit.name;
  form.category = fruit.category;
  form.price = fruit.price;
  form.stock = fruit.stock;
  form.lowStockThreshold = fruit.lowStockThreshold || 10;
}

function confirmDelete(fruit) {
  deleteTarget.value = fruit;
  showDeleteConfirm.value = true;
}

async function executeDelete() {
  if (!deleteTarget.value) return;
  
  try {
    const res = await fetch(`${apiBase}/${deleteTarget.value.id}`, { 
      method: "DELETE" 
    });
    const data = await parseResponse(res);
    
    if (res.ok && data.success) {
      showToast(data.message, "success");
      await fetchFruits();
      await fetchLowStockFruits();
    } else {
      showToast(getErrorMessage(res.status, data), "error");
    }
  } catch (e) {
    showToast("网络错误，请检查后端服务是否启动", "error");
  } finally {
    showDeleteConfirm.value = false;
    deleteTarget.value = null;
  }
}

function openRecordsModal(fruit) {
  selectedFruit.value = fruit;
  fetchStockRecords(fruit.id);
  showRecordsModal.value = true;
}

function openRestockModal(fruit) {
  selectedFruit.value = fruit;
  restockQuantity.value = 10;
  showRestockModal.value = true;
}

async function executeRestock() {
  if (restockQuantity.value <= 0) {
    showToast("补货数量必须大于0", "error");
    return;
  }
  
  try {
    const res = await fetch(
      `${apiBase}/${selectedFruit.value.id}/restock?quantity=${restockQuantity.value}`,
      { method: "POST" }
    );
    const data = await parseResponse(res);
    
    if (res.ok && data.success) {
      showToast(data.message, "success");
      showRestockModal.value = false;
      await fetchFruits();
      await fetchLowStockFruits();
    } else {
      showToast(getErrorMessage(res.status, data), "error");
    }
  } catch (e) {
    showToast("网络错误，请检查后端服务是否启动", "error");
  }
}

function applyFilters() {
  pagination.value.page = 0;
  fetchFruits();
}

function resetFilters() {
  filters.keyword = "";
  filters.category = "";
  filters.minPrice = "";
  filters.maxPrice = "";
  filters.sortBy = "id";
  filters.sortOrder = "asc";
  pagination.value.page = 0;
  fetchFruits();
}

function changePage(newPage) {
  if (newPage >= 0 && newPage < pagination.value.totalPages) {
    pagination.value.page = newPage;
    fetchFruits();
  }
}

function formatTime(timeStr) {
  if (!timeStr) return "";
  const date = new Date(timeStr);
  return date.toLocaleString("zh-CN");
}

const pageNumbers = computed(() => {
  const pages = [];
  const total = pagination.value.totalPages;
  const current = pagination.value.page;
  
  for (let i = 0; i < total; i++) {
    if (
      i === 0 || 
      i === total - 1 || 
      (i >= current - 2 && i <= current + 2)
    ) {
      pages.push(i);
    } else if (pages[pages.length - 1] !== "...") {
      pages.push("...");
    }
  }
  return pages;
});

onMounted(() => {
  fetchFruits();
  fetchCategories();
  fetchLowStockFruits();
});
</script>

<template>
  <div class="app-container">
    <div v-if="toast.show" :class="['toast', toast.type]">
      {{ toast.message }}
    </div>

    <div v-if="lowStockFruits.length > 0" class="alert warning">
      <strong>⚠️ 低库存提醒：</strong>
      <span v-for="fruit in lowStockFruits" :key="fruit.id" class="low-stock-item">
        {{ fruit.name }} (库存: {{ fruit.stock }})
      </span>
    </div>

    <div class="card">
      <h2 class="title">瓜果管理系统</h2>
      <div class="form-grid">
        <div class="form-group">
          <input v-model="form.name" placeholder="名称（如西瓜）" />
          <span v-if="formErrors.name" class="error-text">{{ formErrors.name }}</span>
        </div>
        <div class="form-group">
          <input v-model="form.category" placeholder="分类（如瓜类）" />
          <span v-if="formErrors.category" class="error-text">{{ formErrors.category }}</span>
        </div>
        <div class="form-group">
          <input v-model="form.price" type="number" step="0.1" placeholder="单价" />
          <span v-if="formErrors.price" class="error-text">{{ formErrors.price }}</span>
        </div>
        <div class="form-group">
          <input v-model="form.stock" type="number" placeholder="库存" />
          <span v-if="formErrors.stock" class="error-text">{{ formErrors.stock }}</span>
        </div>
        <div class="form-group">
          <input v-model="form.lowStockThreshold" type="number" placeholder="低库存阈值" />
        </div>
        <button class="primary" @click="submitForm">
          {{ editingId !== null ? "保存修改" : "新增瓜果" }}
        </button>
      </div>
      <div v-if="editingId !== null" style="margin-top: 8px">
        <button class="warning" @click="resetForm">取消编辑</button>
      </div>
    </div>

    <div class="card">
      <h3 class="title">检索与筛选</h3>
      <div class="filter-grid">
        <input v-model="filters.keyword" placeholder="按名称搜索..." @keyup.enter="applyFilters" />
        <select v-model="filters.category">
          <option value="">全部分类</option>
          <option v-for="cat in categories" :key="cat" :value="cat">{{ cat }}</option>
        </select>
        <input v-model="filters.minPrice" type="number" step="0.1" placeholder="最低价" />
        <input v-model="filters.maxPrice" type="number" step="0.1" placeholder="最高价" />
        <select v-model="filters.sortBy">
          <option value="id">按ID排序</option>
          <option value="name">按名称排序</option>
          <option value="price">按价格排序</option>
          <option value="stock">按库存排序</option>
        </select>
        <select v-model="filters.sortOrder">
          <option value="asc">升序</option>
          <option value="desc">降序</option>
        </select>
        <button class="primary" @click="applyFilters">搜索</button>
        <button class="warning" @click="resetFilters">重置</button>
      </div>
    </div>

    <div class="card">
      <div class="card-header">
        <h3 class="title">瓜果列表</h3>
        <span class="total-count">共 {{ pagination.totalElements }} 条记录</span>
      </div>
      <div v-if="loading" class="loading">加载中...</div>
      <table v-else>
        <thead>
          <tr>
            <th>ID</th>
            <th>名称</th>
            <th>分类</th>
            <th>单价</th>
            <th>库存</th>
            <th>阈值</th>
            <th>状态</th>
            <th>操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="fruit in fruits" :key="fruit.id" :class="{ 'low-stock-row': fruit.isLowStock }">
            <td>{{ fruit.id }}</td>
            <td>{{ fruit.name }}</td>
            <td>{{ fruit.category }}</td>
            <td>¥{{ fruit.price.toFixed(2) }}</td>
            <td>{{ fruit.stock }}</td>
            <td>{{ fruit.lowStockThreshold }}</td>
            <td>
              <span :class="['status-badge', fruit.isLowStock ? 'danger' : 'success']">
                {{ fruit.isLowStock ? '低库存' : '正常' }}
              </span>
            </td>
            <td class="actions">
              <button class="primary small" @click="startEdit(fruit)">编辑</button>
              <button class="info small" @click="openRecordsModal(fruit)">记录</button>
              <button class="warning small" @click="openRestockModal(fruit)">补货</button>
              <button class="danger small" @click="confirmDelete(fruit)">删除</button>
            </td>
          </tr>
        </tbody>
      </table>
      
      <div v-if="!loading && pagination.totalPages > 1" class="pagination">
        <button 
          class="page-btn" 
          :disabled="pagination.page === 0"
          @click="changePage(pagination.page - 1)"
        >上一页</button>
        
        <template v-for="page in pageNumbers" :key="page">
          <button 
            v-if="page !== '...'"
            class="page-btn" 
            :class="{ active: page === pagination.page }"
            @click="changePage(page)"
          >{{ page + 1 }}</button>
          <span v-else class="page-ellipsis">...</span>
        </template>
        
        <button 
          class="page-btn" 
          :disabled="pagination.page >= pagination.totalPages - 1"
          @click="changePage(pagination.page + 1)"
        >下一页</button>
      </div>
    </div>

    <div v-if="showDeleteConfirm" class="modal-overlay" @click.self="showDeleteConfirm = false">
      <div class="modal">
        <h3 class="modal-title">确认删除</h3>
        <p>确定要删除「{{ deleteTarget?.name }}」吗？此操作不可恢复。</p>
        <div class="modal-actions">
          <button class="warning" @click="showDeleteConfirm = false">取消</button>
          <button class="danger" @click="executeDelete">确认删除</button>
        </div>
      </div>
    </div>

    <div v-if="showRecordsModal" class="modal-overlay" @click.self="showRecordsModal = false">
      <div class="modal large">
        <h3 class="modal-title">库存变更记录 - {{ selectedFruit?.name }}</h3>
        <div v-if="stockRecords.length === 0" class="empty-message">暂无记录</div>
        <table v-else class="records-table">
          <thead>
            <tr>
              <th>时间</th>
              <th>类型</th>
              <th>数量</th>
              <th>变更前</th>
              <th>变更后</th>
              <th>说明</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="record in stockRecords" :key="record.id">
              <td>{{ formatTime(record.changeTime) }}</td>
              <td>
                <span :class="['status-badge', record.changeType === '入库' ? 'success' : 'warning']">
                  {{ record.changeType }}
                </span>
              </td>
              <td>{{ record.quantity }}</td>
              <td>{{ record.previousStock }}</td>
              <td>{{ record.newStock }}</td>
              <td>{{ record.description }}</td>
            </tr>
          </tbody>
        </table>
        <div class="modal-actions">
          <button class="primary" @click="showRecordsModal = false">关闭</button>
        </div>
      </div>
    </div>

    <div v-if="showRestockModal" class="modal-overlay" @click.self="showRestockModal = false">
      <div class="modal">
        <h3 class="modal-title">一键补货 - {{ selectedFruit?.name }}</h3>
        <p>当前库存：{{ selectedFruit?.stock }}</p>
        <div class="form-group">
          <label>补货数量：</label>
          <input v-model.number="restockQuantity" type="number" min="1" />
        </div>
        <div class="modal-actions">
          <button class="warning" @click="showRestockModal = false">取消</button>
          <button class="primary" @click="executeRestock">确认补货</button>
        </div>
      </div>
    </div>
  </div>
</template>
