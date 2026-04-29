<script setup>
import { onMounted, reactive, ref } from "vue";

const apiBase = "http://localhost:8080/api/fruits";
const fruits = ref([]);
const loading = ref(false);
const editingId = ref(null);

const form = reactive({
  name: "",
  category: "",
  price: "",
  stock: ""
});

async function fetchFruits() {
  loading.value = true;
  try {
    const res = await fetch(apiBase);
    fruits.value = await res.json();
  } finally {
    loading.value = false;
  }
}

function resetForm() {
  form.name = "";
  form.category = "";
  form.price = "";
  form.stock = "";
  editingId.value = null;
}

async function submitForm() {
  const payload = {
    name: form.name.trim(),
    category: form.category.trim(),
    price: Number(form.price),
    stock: Number(form.stock)
  };

  if (!payload.name || !payload.category) {
    alert("名称和分类不能为空");
    return;
  }

  const isUpdate = editingId.value !== null;
  const url = isUpdate ? `${apiBase}/${editingId.value}` : apiBase;
  const method = isUpdate ? "PUT" : "POST";

  await fetch(url, {
    method,
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify(payload)
  });

  resetForm();
  await fetchFruits();
}

function startEdit(fruit) {
  editingId.value = fruit.id;
  form.name = fruit.name;
  form.category = fruit.category;
  form.price = fruit.price;
  form.stock = fruit.stock;
}

async function removeFruit(id) {
  await fetch(`${apiBase}/${id}`, { method: "DELETE" });
  await fetchFruits();
}

onMounted(fetchFruits);
</script>

<template>
  <div class="card">
    <h2 class="title">瓜果管理系统</h2>
    <div class="form-grid">
      <input v-model="form.name" placeholder="名称（如西瓜）" />
      <input v-model="form.category" placeholder="分类（如瓜类）" />
      <input v-model="form.price" type="number" step="0.1" placeholder="单价" />
      <input v-model="form.stock" type="number" placeholder="库存" />
      <button class="primary" @click="submitForm">
        {{ editingId !== null ? "保存修改" : "新增瓜果" }}
      </button>
    </div>
    <div v-if="editingId !== null" style="margin-top: 8px">
      <button class="warning" @click="resetForm">取消编辑</button>
    </div>
  </div>

  <div class="card">
    <h3 class="title">瓜果列表</h3>
    <div v-if="loading">加载中...</div>
    <table v-else>
      <thead>
        <tr>
          <th>ID</th>
          <th>名称</th>
          <th>分类</th>
          <th>单价</th>
          <th>库存</th>
          <th>操作</th>
        </tr>
      </thead>
      <tbody>
        <tr v-for="fruit in fruits" :key="fruit.id">
          <td>{{ fruit.id }}</td>
          <td>{{ fruit.name }}</td>
          <td>{{ fruit.category }}</td>
          <td>{{ fruit.price }}</td>
          <td>{{ fruit.stock }}</td>
          <td class="actions">
            <button class="warning" @click="startEdit(fruit)">编辑</button>
            <button class="danger" @click="removeFruit(fruit.id)">删除</button>
          </td>
        </tr>
      </tbody>
    </table>
  </div>
</template>
