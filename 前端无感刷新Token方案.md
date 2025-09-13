# 前端无感刷新Token方案

## 1. 方案概述

本方案实现前端无感刷新Token功能，确保用户在使用系统时不会因为Token过期而中断操作。通过后端拦截器和前端请求拦截器的配合，实现Token的自动刷新。

## 2. 后端实现

### 2.1 Token状态检查接口

新增Token管理控制器，提供Token状态检查和刷新接口：

- `GET /api/token/status` - 检查Token状态
- `POST /api/token/refresh` - 刷新Token

### 2.2 拦截器增强

在JWT拦截器中增加了Token刷新检查逻辑：
- 每次请求时检查Token剩余过期时间
- 当剩余时间小于15分钟时，在响应头中添加`X-Token-Need-Refresh: true`标识

## 3. 前端实现方案

### 3.1 请求拦截器

前端需要实现请求拦截器，在发送请求前检查Token状态：

```javascript
// 请求拦截器
axios.interceptors.request.use(config => {
  // 从localStorage获取Token
  const token = localStorage.getItem('token');
  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
});
```

### 3.2 响应拦截器

实现响应拦截器，处理Token刷新：

```javascript
// 响应拦截器
axios.interceptors.response.use(
  response => {
    // 检查响应头中是否有Token刷新标识
    if (response.headers['x-token-need-refresh'] === 'true') {
      // 触发Token刷新
      refreshToken();
    }
    return response;
  },
  async error => {
    if (error.response && error.response.status === 401) {
      // Token过期，尝试刷新
      const refreshed = await refreshToken();
      if (refreshed) {
        // 刷新成功，重新发送原请求
        return axios.request(error.config);
      } else {
        // 刷新失败，跳转到登录页
        redirectToLogin();
      }
    }
    return Promise.reject(error);
  }
);

// 刷新Token函数
async function refreshToken() {
  try {
    const response = await axios.post('/api/token/refresh');
    if (response.data.code === 200) {
      // 保存新Token
      localStorage.setItem('token', response.data.data.token);
      return true;
    }
  } catch (error) {
    console.error('Token刷新失败:', error);
  }
  return false;
}
```

## 4. 使用流程

1. 用户正常登录，获取Token并存储在localStorage中
2. 发送请求时，请求拦截器自动添加Authorization头
3. 后端JWT拦截器验证Token并检查是否需要刷新
4. 如果Token需要刷新，后端在响应头中添加刷新标识
5. 前端响应拦截器检测到刷新标识，调用刷新接口获取新Token
6. 前端更新localStorage中的Token
7. 如果Token已过期，前端在401错误时自动刷新Token并重发请求

## 5. 注意事项

1. Token刷新接口需要在白名单中，避免被JWT拦截器拦截
2. 前端需要妥善处理刷新失败的情况，如跳转到登录页
3. 避免多个请求同时触发Token刷新，建议使用队列或锁机制
4. Token存储建议使用HttpOnly Cookie以提高安全性