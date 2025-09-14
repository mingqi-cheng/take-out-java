# 前端无感刷新Token方案

## 1. 方案概述

本方案实现前端无感刷新Token功能，确保用户在使用系统时不会因为Token过期而中断操作。通过后端拦截器和前端请求拦截器的配合，实现Token的自动刷新。

## 2. 双Token机制说明

系统现在采用双Token机制：
- **Access Token**：短期有效的Token（30分钟），用于日常请求验证
- **Refresh Token**：长期有效的Token（7天），用于刷新Access Token

## 3. 后端实现

### 3.1 Token管理控制器

新增Token管理控制器，提供以下接口：

- `POST /api/users/login` - 用户登录，返回Access Token和Refresh Token
- `POST /api/token/refresh` - 使用Refresh Token刷新Access Token
- `POST /api/token/validate-refresh` - 验证Refresh Token有效性
- `GET /api/token/status` - 检查Access Token状态

### 3.2 拦截器增强

在JWT拦截器中增加了Token刷新检查逻辑：
- 每次请求时检查Access Token剩余过期时间
- 当剩余时间小于15分钟时，在响应头中添加`X-Token-Need-Refresh: true`标识

## 4. 前端实现方案

### 4.1 登录流程

```javascript
// 用户登录
async function login(username, password) {
  try {
    const response = await axios.post('/api/users/login', { username, password });
    if (response.data.code === 200) {
      // 保存Access Token和Refresh Token
      localStorage.setItem('access_token', response.data.data.token);
      localStorage.setItem('refresh_token', response.data.data.refreshToken);
      return true;
    }
  } catch (error) {
    console.error('登录失败:', error);
  }
  return false;
}
```

### 4.2 请求拦截器

前端需要实现请求拦截器，在发送请求前检查Token状态：

```javascript
// 请求拦截器
axios.interceptors.request.use(config => {
  // 从localStorage获取Access Token
  const token = localStorage.getItem('access_token');
  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
});
```

### 4.3 响应拦截器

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
      // Access Token过期，尝试使用Refresh Token刷新
      const refreshed = await refreshAccessToken();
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

// 使用Refresh Token刷新Access Token
async function refreshAccessToken() {
  try {
    const refreshToken = localStorage.getItem('refresh_token');
    if (!refreshToken) {
      return false;
    }
    
    const response = await axios.post('/api/token/refresh', {}, {
      headers: {
        'Authorization': `Bearer ${refreshToken}`
      }
    });
    
    if (response.data.code === 200) {
      // 保存新的Access Token
      localStorage.setItem('access_token', response.data.data.token);
      return true;
    }
  } catch (error) {
    console.error('Access Token刷新失败:', error);
  }
  return false;
}

// 验证Refresh Token有效性
async function validateRefreshToken() {
  try {
    const refreshToken = localStorage.getItem('refresh_token');
    if (!refreshToken) {
      return false;
    }
    
    const response = await axios.post('/api/token/validate-refresh', {
      refreshToken: refreshToken
    });
    
    return response.data.data === true;
  } catch (error) {
    console.error('Refresh Token验证失败:', error);
    return false;
  }
}
```

## 5. 使用流程

1. 用户登录，后端返回Access Token和Refresh Token
2. 前端将两个Token分别存储在localStorage中
3. 发送请求时，请求拦截器自动添加Authorization头（使用Access Token）
4. 后端JWT拦截器验证Access Token并检查是否需要刷新
5. 如果Access Token需要刷新，后端在响应头中添加刷新标识
6. 前端响应拦截器检测到刷新标识，调用刷新接口获取新Access Token
7. 前端更新localStorage中的Access Token
8. 如果Access Token已过期，前端在401错误时使用Refresh Token获取新的Access Token并重发请求
9. 如果Refresh Token也过期或无效，则需要重新登录

## 6. 注意事项

1. Token刷新接口需要在白名单中，避免被JWT拦截器拦截
2. 前端需要妥善处理刷新失败的情况，如跳转到登录页
3. 避免多个请求同时触发Token刷新，建议使用队列或锁机制
4. Token存储建议使用HttpOnly Cookie以提高安全性
5. Refresh Token应该比Access Token有更长的有效期（如7天对比30分钟）
6. 当用户主动注销时，应该同时清除Access Token和Refresh Token