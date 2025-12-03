# 猫咪健康管理系统 API 接口文档

## 📋 目录

- [基本信息](#基本信息)
- [认证说明](#认证说明)
- [通用响应格式](#通用响应格式)
- [错误码说明](#错误码说明)
- [API 接口](#api-接口)
  - [系统接口](#系统接口)
  - [品种管理](#品种管理)
  - [疾病管理](#疾病管理)
  - [猫咪档案管理](#猫咪档案管理)

---

## 基本信息

- **基础URL**: `http://localhost:8080/api`
- **协议**: HTTP/HTTPS
- **数据格式**: JSON
- **字符编码**: UTF-8
- **时区**: GMT+8
- **日期格式**: `yyyy-MM-dd` (日期) / `yyyy-MM-dd'T'HH:mm:ss'Z'` (日期时间)

### Swagger UI

访问地址: `http://localhost:8080/swagger-ui.html`

---

## 认证说明

### Token 认证

部分接口需要认证，请在请求头中添加：

```
Authorization: Bearer {token}
```

Token 从 `localStorage.getItem('token')` 获取。

---

## 通用响应格式

### 成功响应

直接返回数据对象或数组，HTTP 状态码为 `200`、`201` 等。

### 错误响应

```json
{
  "message": "错误信息描述",
  "status": 400,
  "timestamp": "2025-01-20T10:30:00Z"
}
```

---

## 错误码说明

| HTTP状态码 | 说明 |
|-----------|------|
| 200 | 请求成功 |
| 201 | 创建成功 |
| 204 | 删除成功（无返回内容） |
| 400 | 请求参数错误 |
| 401 | 未授权 |
| 404 | 资源不存在 |
| 500 | 服务器内部错误 |

---

## API 接口

### 系统接口

#### 1. 欢迎页

**接口地址**: `GET /`

**接口描述**: 获取系统基本信息

**请求参数**: 无

**响应示例**:

```json
{
  "message": "🐱 猫咪健康管理系统 API 服务正在运行",
  "version": "1.0.0",
  "swagger": "http://localhost:8080/swagger-ui.html",
  "endpoints": {
    "品种列表": "GET /api/breeds",
    "疾病列表": "GET /api/diseases",
    "猫咪档案": "GET /api/profiles"
  },
  "frontend": "http://localhost:3000"
}
```

#### 2. 健康检查

**接口地址**: `GET /health`

**接口描述**: 检查服务运行状态

**请求参数**: 无

**响应示例**:

```json
{
  "status": "UP",
  "message": "服务运行正常"
}
```

---

### 品种管理

#### 1. 获取所有品种

**接口地址**: `GET /api/breeds`

**接口描述**: 获取品种列表，支持关键词搜索

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| keyword | String | 否 | 搜索关键词（名称、起源等） |

**请求示例**:

```http
GET /api/breeds?keyword=波斯 HTTP/1.1
Host: localhost:8080
```

**响应示例**:

```json
[
  {
    "id": 1,
    "nameZh": "波斯猫",
    "nameEn": "Persian",
    "origin": "伊朗",
    "appearance": "长毛、圆脸、短鼻",
    "personality": "温顺、安静、优雅",
    "difficulty": 3,
    "avgLifespan": "12-17年",
    "imageUrl": "/images/breeds/persian.jpg",
    "relatedDiseases": [1, 2],
    "createdAt": "2025-01-20T10:00:00Z",
    "updatedAt": "2025-01-20T10:00:00Z"
  }
]
```

#### 2. 获取品种详情

**接口地址**: `GET /api/breeds/{id}`

**接口描述**: 根据ID获取品种详细信息

**路径参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| id | Long | 是 | 品种ID |

**请求示例**:

```http
GET /api/breeds/1 HTTP/1.1
Host: localhost:8080
```

**响应示例**:

```json
{
  "id": 1,
  "nameZh": "波斯猫",
  "nameEn": "Persian",
  "origin": "伊朗",
  "appearance": "长毛、圆脸、短鼻",
  "personality": "温顺、安静、优雅",
  "difficulty": 3,
  "avgLifespan": "12-17年",
  "imageUrl": "/images/breeds/persian.jpg",
  "relatedDiseases": [1, 2],
  "createdAt": "2025-01-20T10:00:00Z",
  "updatedAt": "2025-01-20T10:00:00Z"
}
```

#### 3. 获取品种关联疾病

**接口地址**: `GET /api/breeds/{id}/diseases`

**接口描述**: 获取指定品种的先天性疾病列表

**路径参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| id | Long | 是 | 品种ID |

**请求示例**:

```http
GET /api/breeds/1/diseases HTTP/1.1
Host: localhost:8080
```

**响应示例**:

```json
[
  {
    "id": 1,
    "name": "多囊肾病",
    "type": "遗传性",
    "symptoms": "肾功能衰竭、多饮多尿",
    "causes": "遗传因素",
    "treatment": "支持性治疗、透析",
    "prevention": "定期体检、基因检测",
    "highRiskBreeds": [1],
    "severity": 4,
    "reference": "相关医学文献",
    "createdAt": "2025-01-20T10:00:00Z",
    "updatedAt": "2025-01-20T10:00:00Z"
  }
]
```

#### 4. 创建品种

**接口地址**: `POST /api/breeds`

**接口描述**: 创建新品种（管理员）

**请求头**:

```
Content-Type: application/json
Authorization: Bearer {token}
```

**请求体**:

```json
{
  "nameZh": "波斯猫",
  "nameEn": "Persian",
  "origin": "伊朗",
  "appearance": "长毛、圆脸、短鼻",
  "personality": "温顺、安静、优雅",
  "difficulty": 3,
  "avgLifespan": "12-17年",
  "imageUrl": "/images/breeds/persian.jpg",
  "relatedDiseases": [1, 2]
}
```

**响应示例** (HTTP 201):

```json
{
  "id": 1,
  "nameZh": "波斯猫",
  "nameEn": "Persian",
  "origin": "伊朗",
  "appearance": "长毛、圆脸、短鼻",
  "personality": "温顺、安静、优雅",
  "difficulty": 3,
  "avgLifespan": "12-17年",
  "imageUrl": "/images/breeds/persian.jpg",
  "relatedDiseases": [1, 2],
  "createdAt": "2025-01-20T10:00:00Z",
  "updatedAt": "2025-01-20T10:00:00Z"
}
```

#### 5. 更新品种

**接口地址**: `PUT /api/breeds/{id}`

**接口描述**: 更新品种信息（管理员）

**路径参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| id | Long | 是 | 品种ID |

**请求头**:

```
Content-Type: application/json
Authorization: Bearer {token}
```

**请求体**:

```json
{
  "nameZh": "波斯猫（更新）",
  "nameEn": "Persian",
  "origin": "伊朗",
  "appearance": "长毛、圆脸、短鼻",
  "personality": "温顺、安静、优雅",
  "difficulty": 3,
  "avgLifespan": "12-17年",
  "imageUrl": "/images/breeds/persian.jpg",
  "relatedDiseases": [1, 2]
}
```

**响应示例**:

```json
{
  "id": 1,
  "nameZh": "波斯猫（更新）",
  "nameEn": "Persian",
  "origin": "伊朗",
  "appearance": "长毛、圆脸、短鼻",
  "personality": "温顺、安静、优雅",
  "difficulty": 3,
  "avgLifespan": "12-17年",
  "imageUrl": "/images/breeds/persian.jpg",
  "relatedDiseases": [1, 2],
  "createdAt": "2025-01-20T10:00:00Z",
  "updatedAt": "2025-01-20T11:00:00Z"
}
```

#### 6. 删除品种

**接口地址**: `DELETE /api/breeds/{id}`

**接口描述**: 删除指定品种（管理员）

**路径参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| id | Long | 是 | 品种ID |

**请求头**:

```
Authorization: Bearer {token}
```

**响应**: HTTP 204 No Content（无响应体）

---

### 疾病管理

#### 1. 获取所有疾病

**接口地址**: `GET /api/diseases`

**接口描述**: 获取疾病列表，支持类型筛选和搜索

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| type | String | 否 | 疾病类型：先天性/遗传性/传染性/其他 |
| keyword | String | 否 | 搜索关键词（名称、症状等） |

**请求示例**:

```http
GET /api/diseases?type=遗传性&keyword=肾病 HTTP/1.1
Host: localhost:8080
```

**响应示例**:

```json
[
  {
    "id": 1,
    "name": "多囊肾病",
    "type": "遗传性",
    "symptoms": "肾功能衰竭、多饮多尿、食欲不振",
    "causes": "遗传因素导致肾脏出现多个囊肿",
    "treatment": "支持性治疗、透析、肾移植",
    "prevention": "定期体检、基因检测、避免近亲繁殖",
    "highRiskBreeds": [1, 5],
    "severity": 4,
    "reference": "相关医学文献",
    "createdAt": "2025-01-20T10:00:00Z",
    "updatedAt": "2025-01-20T10:00:00Z"
  }
]
```

#### 2. 获取疾病详情

**接口地址**: `GET /api/diseases/{id}`

**接口描述**: 根据ID获取疾病详细信息

**路径参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| id | Long | 是 | 疾病ID |

**请求示例**:

```http
GET /api/diseases/1 HTTP/1.1
Host: localhost:8080
```

**响应示例**:

```json
{
  "id": 1,
  "name": "多囊肾病",
  "type": "遗传性",
  "symptoms": "肾功能衰竭、多饮多尿、食欲不振",
  "causes": "遗传因素导致肾脏出现多个囊肿",
  "treatment": "支持性治疗、透析、肾移植",
  "prevention": "定期体检、基因检测、避免近亲繁殖",
  "highRiskBreeds": [1, 5],
  "severity": 4,
  "reference": "相关医学文献",
  "createdAt": "2025-01-20T10:00:00Z",
  "updatedAt": "2025-01-20T10:00:00Z"
}
```

#### 3. 按类型获取疾病

**接口地址**: `GET /api/diseases/type/{type}`

**接口描述**: 获取指定类型的所有疾病

**路径参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| type | String | 是 | 疾病类型：先天性/遗传性/传染性/其他 |

**请求示例**:

```http
GET /api/diseases/type/遗传性 HTTP/1.1
Host: localhost:8080
```

**响应示例**:

```json
[
  {
    "id": 1,
    "name": "多囊肾病",
    "type": "遗传性",
    "symptoms": "肾功能衰竭、多饮多尿",
    "causes": "遗传因素",
    "treatment": "支持性治疗、透析",
    "prevention": "定期体检、基因检测",
    "highRiskBreeds": [1, 5],
    "severity": 4,
    "reference": "相关医学文献",
    "createdAt": "2025-01-20T10:00:00Z",
    "updatedAt": "2025-01-20T10:00:00Z"
  }
]
```

#### 4. 创建疾病

**接口地址**: `POST /api/diseases`

**接口描述**: 创建新疾病（管理员）

**请求头**:

```
Content-Type: application/json
Authorization: Bearer {token}
```

**请求体**:

```json
{
  "name": "多囊肾病",
  "type": "遗传性",
  "symptoms": "肾功能衰竭、多饮多尿、食欲不振",
  "causes": "遗传因素导致肾脏出现多个囊肿",
  "treatment": "支持性治疗、透析、肾移植",
  "prevention": "定期体检、基因检测、避免近亲繁殖",
  "highRiskBreeds": [1, 5],
  "severity": 4,
  "reference": "相关医学文献"
}
```

**响应示例** (HTTP 201):

```json
{
  "id": 1,
  "name": "多囊肾病",
  "type": "遗传性",
  "symptoms": "肾功能衰竭、多饮多尿、食欲不振",
  "causes": "遗传因素导致肾脏出现多个囊肿",
  "treatment": "支持性治疗、透析、肾移植",
  "prevention": "定期体检、基因检测、避免近亲繁殖",
  "highRiskBreeds": [1, 5],
  "severity": 4,
  "reference": "相关医学文献",
  "createdAt": "2025-01-20T10:00:00Z",
  "updatedAt": "2025-01-20T10:00:00Z"
}
```

#### 5. 更新疾病

**接口地址**: `PUT /api/diseases/{id}`

**接口描述**: 更新疾病信息（管理员）

**路径参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| id | Long | 是 | 疾病ID |

**请求头**:

```
Content-Type: application/json
Authorization: Bearer {token}
```

**请求体**:

```json
{
  "name": "多囊肾病（更新）",
  "type": "遗传性",
  "symptoms": "肾功能衰竭、多饮多尿、食欲不振",
  "causes": "遗传因素导致肾脏出现多个囊肿",
  "treatment": "支持性治疗、透析、肾移植",
  "prevention": "定期体检、基因检测、避免近亲繁殖",
  "highRiskBreeds": [1, 5],
  "severity": 4,
  "reference": "相关医学文献"
}
```

**响应示例**:

```json
{
  "id": 1,
  "name": "多囊肾病（更新）",
  "type": "遗传性",
  "symptoms": "肾功能衰竭、多饮多尿、食欲不振",
  "causes": "遗传因素导致肾脏出现多个囊肿",
  "treatment": "支持性治疗、透析、肾移植",
  "prevention": "定期体检、基因检测、避免近亲繁殖",
  "highRiskBreeds": [1, 5],
  "severity": 4,
  "reference": "相关医学文献",
  "createdAt": "2025-01-20T10:00:00Z",
  "updatedAt": "2025-01-20T11:00:00Z"
}
```

#### 6. 删除疾病

**接口地址**: `DELETE /api/diseases/{id}`

**接口描述**: 删除指定疾病（管理员）

**路径参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| id | Long | 是 | 疾病ID |

**请求头**:

```
Authorization: Bearer {token}
```

**响应**: HTTP 204 No Content（无响应体）

---

### 猫咪档案管理

#### 1. 获取所有档案

**接口地址**: `GET /api/profiles`

**接口描述**: 获取档案列表，支持按用户ID和关键词搜索

**请求参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| userId | Long | 否 | 用户ID，筛选指定用户的档案 |
| keyword | String | 否 | 搜索关键词（猫咪姓名等） |

**请求示例**:

```http
GET /api/profiles?userId=1&keyword=小花 HTTP/1.1
Host: localhost:8080
```

**响应示例**:

```json
[
  {
    "id": 1,
    "userId": 1,
    "name": "小花",
    "breedId": 1,
    "birthDate": "2020-05-15",
    "gender": "母",
    "neutered": true,
    "weight": 3.5,
    "coatColor": "三花",
    "specialMarks": "左耳有缺口",
    "photos": [
      "/images/profiles/cat1_1.jpg",
      "/images/profiles/cat1_2.jpg"
    ],
    "model3dUrl": "/models/cat1.glb",
    "createdAt": "2025-01-20T10:00:00Z",
    "updatedAt": "2025-01-20T10:00:00Z"
  }
]
```

#### 2. 获取档案详情

**接口地址**: `GET /api/profiles/{id}`

**接口描述**: 根据ID获取猫咪档案详细信息

**路径参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| id | Long | 是 | 档案ID |

**请求示例**:

```http
GET /api/profiles/1 HTTP/1.1
Host: localhost:8080
```

**响应示例**:

```json
{
  "id": 1,
  "userId": 1,
  "name": "小花",
  "breedId": 1,
  "birthDate": "2020-05-15",
  "gender": "母",
  "neutered": true,
  "weight": 3.5,
  "coatColor": "三花",
  "specialMarks": "左耳有缺口",
  "photos": [
    "/images/profiles/cat1_1.jpg",
    "/images/profiles/cat1_2.jpg"
  ],
  "model3dUrl": "/models/cat1.glb",
  "createdAt": "2025-01-20T10:00:00Z",
  "updatedAt": "2025-01-20T10:00:00Z"
}
```

**错误响应** (404):

```json
{
  "message": "档案不存在",
  "status": 404,
  "timestamp": "2025-01-20T10:30:00Z"
}
```

#### 3. 创建档案

**接口地址**: `POST /api/profiles`

**接口描述**: 创建新的猫咪档案

**请求头**:

```
Content-Type: application/json
```

**请求体**:

```json
{
  "userId": 1,
  "name": "小花",
  "breedId": 1,
  "birthDate": "2020-05-15",
  "gender": "母",
  "neutered": true,
  "weight": 3.5,
  "coatColor": "三花",
  "specialMarks": "左耳有缺口",
  "photos": [
    "/images/profiles/cat1_1.jpg"
  ],
  "model3dUrl": "/models/cat1.glb"
}
```

**响应示例** (HTTP 201):

```json
{
  "id": 1,
  "userId": 1,
  "name": "小花",
  "breedId": 1,
  "birthDate": "2020-05-15",
  "gender": "母",
  "neutered": true,
  "weight": 3.5,
  "coatColor": "三花",
  "specialMarks": "左耳有缺口",
  "photos": [
    "/images/profiles/cat1_1.jpg"
  ],
  "model3dUrl": "/models/cat1.glb",
  "createdAt": "2025-01-20T10:00:00Z",
  "updatedAt": "2025-01-20T10:00:00Z"
}
```

#### 4. 更新档案

**接口地址**: `PUT /api/profiles/{id}`

**接口描述**: 更新猫咪档案信息

**路径参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| id | Long | 是 | 档案ID |

**请求头**:

```
Content-Type: application/json
```

**请求体**:

```json
{
  "userId": 1,
  "name": "小花（更新）",
  "breedId": 1,
  "birthDate": "2020-05-15",
  "gender": "母",
  "neutered": true,
  "weight": 4.0,
  "coatColor": "三花",
  "specialMarks": "左耳有缺口",
  "photos": [
    "/images/profiles/cat1_1.jpg",
    "/images/profiles/cat1_2.jpg"
  ],
  "model3dUrl": "/models/cat1.glb"
}
```

**响应示例**:

```json
{
  "id": 1,
  "userId": 1,
  "name": "小花（更新）",
  "breedId": 1,
  "birthDate": "2020-05-15",
  "gender": "母",
  "neutered": true,
  "weight": 4.0,
  "coatColor": "三花",
  "specialMarks": "左耳有缺口",
  "photos": [
    "/images/profiles/cat1_1.jpg",
    "/images/profiles/cat1_2.jpg"
  ],
  "model3dUrl": "/models/cat1.glb",
  "createdAt": "2025-01-20T10:00:00Z",
  "updatedAt": "2025-01-20T11:00:00Z"
}
```

**错误响应** (404):

```json
{
  "message": "档案不存在",
  "status": 404,
  "timestamp": "2025-01-20T10:30:00Z"
}
```

#### 5. 删除档案

**接口地址**: `DELETE /api/profiles/{id}`

**接口描述**: 删除指定的猫咪档案

**路径参数**:

| 参数名 | 类型 | 必填 | 说明 |
|--------|------|------|------|
| id | Long | 是 | 档案ID |

**请求示例**:

```http
DELETE /api/profiles/1 HTTP/1.1
Host: localhost:8080
```

**响应**: HTTP 204 No Content（无响应体）

**错误响应** (404):

```json
{
  "message": "档案不存在",
  "status": 404,
  "timestamp": "2025-01-20T10:30:00Z"
}
```

---

## 数据模型

### Breed (品种)

| 字段名 | 类型 | 说明 |
|--------|------|------|
| id | Long | 品种ID（自动生成） |
| nameZh | String | 中文名 |
| nameEn | String | 英文名 |
| origin | String | 起源 |
| appearance | String | 外貌特征 |
| personality | String | 性格特点 |
| difficulty | Integer | 饲养难度（1-5） |
| avgLifespan | String | 平均寿命 |
| imageUrl | String | 图片URL |
| relatedDiseases | List<Long> | 关联疾病ID列表 |
| createdAt | LocalDateTime | 创建时间 |
| updatedAt | LocalDateTime | 更新时间 |

### Disease (疾病)

| 字段名 | 类型 | 说明 |
|--------|------|------|
| id | Long | 疾病ID（自动生成） |
| name | String | 疾病名称 |
| type | String | 类型：先天性/遗传性/传染性/其他 |
| symptoms | String | 症状描述 |
| causes | String | 病因 |
| treatment | String | 治疗方法 |
| prevention | String | 预防措施 |
| highRiskBreeds | List<Long> | 高发品种ID列表 |
| severity | Integer | 严重程度（1-5） |
| reference | String | 参考资料（可选） |
| createdAt | LocalDateTime | 创建时间 |
| updatedAt | LocalDateTime | 更新时间 |

### CatProfile (猫咪档案)

| 字段名 | 类型 | 说明 |
|--------|------|------|
| id | Long | 档案ID（自动生成） |
| userId | Long | 用户ID |
| name | String | 猫咪姓名 |
| breedId | Long | 品种ID |
| birthDate | LocalDate | 出生日期（格式：yyyy-MM-dd） |
| gender | String | 性别：公/母 |
| neutered | Boolean | 是否绝育 |
| weight | Double | 体重（kg） |
| coatColor | String | 毛色 |
| specialMarks | String | 特殊标记 |
| photos | List<String> | 照片URL列表 |
| model3dUrl | String | 3D模型文件URL（可选） |
| createdAt | LocalDateTime | 创建时间 |
| updatedAt | LocalDateTime | 更新时间 |

---

## 前端 API 调用示例

### TypeScript/JavaScript

```typescript
import request from '@/api/request'
import { breedApi } from '@/api/breed'

// 获取品种列表
const breeds = await request.get('/breeds', {
  params: { keyword: '波斯' }
})

// 获取品种详情
const breed = await request.get(`/breeds/${id}`)

// 获取品种关联疾病
const diseases = await request.get(`/breeds/${id}/diseases`)

// 创建品种（需要认证）
const newBreed = await breedApi.createBreed({
  nameZh: '波斯猫',
  nameEn: 'Persian',
  origin: '伊朗',
  // ... 其他字段
})

// 获取疾病列表
const diseases = await request.get('/diseases', {
  params: { type: '遗传性', keyword: '肾病' }
})

// 获取档案列表
const profiles = await request.get('/profiles', {
  params: { userId: 1, keyword: '小花' }
})
```

### cURL 示例

```bash
# 获取所有品种
curl -X GET "http://localhost:8080/api/breeds"

# 搜索品种
curl -X GET "http://localhost:8080/api/breeds?keyword=波斯"

# 获取品种详情
curl -X GET "http://localhost:8080/api/breeds/1"

# 创建品种（需要认证）
curl -X POST "http://localhost:8080/api/breeds" \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer {token}" \
  -d '{
    "nameZh": "波斯猫",
    "nameEn": "Persian",
    "origin": "伊朗"
  }'

# 获取疾病列表
curl -X GET "http://localhost:8080/api/diseases?type=遗传性"

# 获取档案列表
curl -X GET "http://localhost:8080/api/profiles?userId=1"
```

---

## 注意事项

1. **跨域支持**: 所有接口已配置 CORS，支持跨域请求
2. **数据格式**: 所有日期时间字段使用 ISO 8601 格式，时区为 GMT+8
3. **空值处理**: 响应中不包含 `null` 值的字段（Jackson 配置）
4. **错误处理**: 建议前端统一处理错误响应，显示友好的错误提示
5. **认证**: 创建、更新、删除操作可能需要管理员权限（根据实际配置）
6. **分页**: 当前接口未实现分页，如需处理大量数据，建议在后端添加分页支持

---

## 更新日志

- **v1.0.0** (2025-01-20): 初始版本，包含品种、疾病、档案管理接口

---

## 联系方式

如有问题或建议，请联系开发团队。

