# 快递物流管理系统 - Web版本

基于 FastAPI 的现代化快递物流管理系统，提供完整的 RESTful API 和 Web 界面。

## 🌟 新特性

- ✅ **FastAPI Web应用** - 现代化的RESTful API
- ✅ **交互式Web界面** - 美观的前端页面
- ✅ **API文档** - 自动生成的Swagger文档
- ✅ **实时追踪** - 包裹状态实时查询
- ✅ **任务管理** - 运输和派送任务的完整管理
- ✅ **数据统计** - 系统运营数据可视化

## 📦 项目结构

```
lab3/
├── domain_model.py      # 领域模型实现
├── main.py              # FastAPI应用主文件
├── demo.py              # 命令行演示程序
├── static/
│   └── index.html       # Web前端页面
├── requirements.txt     # Python依赖
├── README.md            # 本文档
├── 领域模型文档.md      # 详细设计文档
└── 项目总结.md          # 项目总结
```

## 🚀 快速开始

### 1. 安装依赖

```bash
pip install -r requirements.txt
```

依赖包：
- `fastapi` - Web框架
- `uvicorn` - ASGI服务器
- `pydantic` - 数据验证

### 2. 启动Web应用

```bash
python main.py
```

或使用 uvicorn 启动：（Windows下）

```bash
uvicorn main:app --reload --host 0.0.0.0 --port 8000
```

### 3. 访问应用

启动后，访问以下地址：

- **Web界面**: http://localhost:8000
- **API文档**: http://localhost:8000/docs
- **ReDoc文档**: http://localhost:8000/redoc

## 🎨 Web界面功能

### 📊 控制台
- 系统概览统计
- 包裹数量、站点数量、任务数量等
- 快速操作入口

### 📦 包裹管理
- 创建新包裹（寄件）
- 查看包裹列表
- 按状态筛选
- 包裹分拣操作

### 🚛 运输任务
- 创建运输任务
- 查看任务列表
- 启动/完成任务
- 路线变更

### 🏃 派送任务
- 创建派送任务
- 查看派送员任务
- 执行派送
- 记录派送结果

### 🏢 站点管理
- 查看所有站点
- 站点详情
- 分拣规则管理

### 🔍 包裹追踪
- 实时查询包裹状态
- 完整历史轨迹
- 异常信息显示

## 📡 API接口文档

### 包裹管理

#### 创建包裹
```http
POST /api/packages
Content-Type: application/json

{
  "sender": {
    "name": "张三",
    "phone": "13800138000",
    "address": {
      "province": "上海市",
      "city": "上海",
      "district": "徐汇区",
      "detail": "漕河泾开发区"
    }
  },
  "receiver": {
    "name": "李四",
    "phone": "13900139000",
    "address": {
      "province": "北京市",
      "city": "北京",
      "district": "朝阳区",
      "detail": "望京SOHO"
    }
  },
  "weight": 2.5,
  "length": 30,
  "width": 20,
  "height": 15,
  "origin_station_id": "SH001",
  "destination_station_id": "BJ001"
}
```

#### 查询包裹
```http
GET /api/packages/{tracking_number}
```

#### 获取包裹列表
```http
GET /api/packages?status=运输中&limit=50
```

#### 分拣包裹
```http
POST /api/packages/{tracking_number}/sort?station_id=SH-CENTER
```

### 运输任务管理

#### 创建运输任务
```http
POST /api/transport-tasks
Content-Type: application/json

{
  "route_id": "R001",
  "vehicle_id": "沪A12345",
  "driver_name": "王师傅",
  "package_tracking_numbers": ["SF0000001000", "SF0000001001"]
}
```

#### 启动运输任务
```http
POST /api/transport-tasks/{task_id}/start
```

#### 完成运输任务
```http
POST /api/transport-tasks/{task_id}/complete
```

#### 更新运输路线
```http
POST /api/transport-tasks/{task_id}/update-route
Content-Type: application/json

{
  "new_route_id": "R002",
  "reason": "高速封闭，改道"
}
```

### 派送任务管理

#### 创建派送任务
```http
POST /api/delivery-tasks
Content-Type: application/json

{
  "courier_name": "孙快递",
  "delivery_area": "朝阳区望京片区",
  "package_tracking_numbers": ["SF0000001000"]
}
```

#### 执行派送
```http
POST /api/delivery-tasks/{task_id}/deliver/{tracking_number}
Content-Type: application/json

{
  "success": true,
  "note": "本人签收"
}
```

### 站点管理

#### 获取所有站点
```http
GET /api/stations
```

#### 获取站点详情
```http
GET /api/stations/{station_id}
```

#### 创建站点
```http
POST /api/stations
Content-Type: application/json

{
  "station_id": "SZ002",
  "name": "深圳福田网点",
  "address": {
    "province": "广东省",
    "city": "深圳",
    "district": "福田区",
    "detail": "中心区"
  },
  "station_type": "outlet"
}
```

#### 添加分拣规则
```http
POST /api/stations/{station_id}/sorting-rules
Content-Type: application/json

{
  "destination_city": "北京",
  "next_station_id": "BJ001"
}
```

### 路线管理

#### 获取所有路线
```http
GET /api/routes
```

#### 创建路线
```http
POST /api/routes
Content-Type: application/json

{
  "route_id": "R005",
  "start_station_id": "SH001",
  "end_station_id": "GZ001",
  "waypoint_station_ids": [],
  "estimated_hours": 8
}
```

### 统计信息

#### 获取系统统计
```http
GET /api/statistics
```

返回示例：
```json
{
  "总包裹数": 10,
  "包裹状态分布": {
    "已登记": 2,
    "运输中": 5,
    "已签收": 3
  },
  "站点数": 5,
  "路线数": 4,
  "运输任务数": 3,
  "派送任务数": 2,
  "异常包裹数": 0
}
```

### 健康检查

```http
GET /api/health
```

## 💡 使用示例

### 1. 完整寄件流程（使用curl）

```bash
# 1. 创建包裹
curl -X POST http://localhost:8000/api/packages \
  -H "Content-Type: application/json" \
  -d '{
    "sender": {"name": "张三", "phone": "13800138000", "address": {...}},
    "receiver": {"name": "李四", "phone": "13900139000", "address": {...}},
    "weight": 2.5,
    "length": 30, "width": 20, "height": 15,
    "origin_station_id": "SH001",
    "destination_station_id": "BJ001"
  }'

# 2. 分拣包裹
curl -X POST "http://localhost:8000/api/packages/SF0000001000/sort?station_id=SH001"

# 3. 创建运输任务
curl -X POST http://localhost:8000/api/transport-tasks \
  -H "Content-Type: application/json" \
  -d '{
    "route_id": "R001",
    "vehicle_id": "沪A12345",
    "driver_name": "王师傅",
    "package_tracking_numbers": ["SF0000001000"]
  }'

# 4. 启动运输
curl -X POST http://localhost:8000/api/transport-tasks/TRANS000001/start

# 5. 完成运输
curl -X POST http://localhost:8000/api/transport-tasks/TRANS000001/complete

# 6. 创建派送任务
curl -X POST http://localhost:8000/api/delivery-tasks \
  -H "Content-Type: application/json" \
  -d '{
    "courier_name": "孙快递",
    "delivery_area": "朝阳区",
    "package_tracking_numbers": ["SF0000001000"]
  }'

# 7. 执行派送
curl -X POST http://localhost:8000/api/delivery-tasks/DELIV000001/deliver/SF0000001000 \
  -H "Content-Type: application/json" \
  -d '{"success": true, "note": "本人签收"}'

# 8. 查询包裹
curl http://localhost:8000/api/packages/SF0000001000
```

### 2. Python代码示例

```python
import requests

BASE_URL = "http://localhost:8000"

# 创建包裹
response = requests.post(f"{BASE_URL}/api/packages", json={
    "sender": {
        "name": "张三",
        "phone": "13800138000",
        "address": {
            "province": "上海市",
            "city": "上海",
            "district": "徐汇区",
            "detail": "漕河泾开发区"
        }
    },
    "receiver": {
        "name": "李四",
        "phone": "13900139000",
        "address": {
            "province": "北京市",
            "city": "北京",
            "district": "朝阳区",
            "detail": "望京SOHO"
        }
    },
    "weight": 2.5,
    "length": 30,
    "width": 20,
    "height": 15,
    "origin_station_id": "SH001",
    "destination_station_id": "BJ001"
})

result = response.json()
tracking_number = result["tracking_number"]
print(f"包裹创建成功，运单号: {tracking_number}")

# 查询包裹
response = requests.get(f"{BASE_URL}/api/packages/{tracking_number}")
package_info = response.json()
print(f"当前状态: {package_info['current_status']}")
print(f"当前位置: {package_info['current_location']}")
```

## 🔧 配置说明

### 修改端口

在 `main.py` 文件末尾修改：

```python
uvicorn.run(app, host="0.0.0.0", port=8000, reload=True)
```

### 启用CORS

已默认启用，允许所有来源访问。如需限制，修改 `main.py` 中的CORS配置：

```python
app.add_middleware(
    CORSMiddleware,
    allow_origins=["http://localhost:3000"],  # 指定允许的来源
    allow_credentials=True,
    allow_methods=["*"],
    allow_headers=["*"],
)
```

## 📊 系统架构

```
┌─────────────┐
│   Web UI    │ (HTML/CSS/JavaScript)
└──────┬──────┘
       │
       │ HTTP/REST
       │
┌──────▼──────┐
│  FastAPI    │ (main.py)
│  RESTful    │
│   API       │
└──────┬──────┘
       │
       │ Python
       │
┌──────▼──────┐
│   Domain    │ (domain_model.py)
│   Model     │
└─────────────┘
```

## 🎯 技术栈

- **后端框架**: FastAPI 0.104+
- **ASGI服务器**: Uvicorn
- **数据验证**: Pydantic
- **前端**: 原生 HTML/CSS/JavaScript
- **API文档**: Swagger UI / ReDoc

## 📝 开发说明

### 添加新的API接口

1. 在 `main.py` 中定义路由函数
2. 使用 `@app.get/post/put/delete` 装饰器
3. 使用 Pydantic 模型进行请求验证
4. 调用 `domain_model.py` 中的领域逻辑

示例：

```python
@app.post("/api/custom-endpoint", tags=["自定义"])
async def custom_endpoint(request: CustomRequest):
    """自定义端点"""
    # 业务逻辑
    return {"message": "success"}
```

### 修改领域模型

领域模型在 `domain_model.py` 中定义，可以：
- 添加新的实体类
- 扩展现有类的方法
- 修改业务规则

修改后，FastAPI会自动重新加载（开发模式）。

## 🐛 调试

### 查看日志

Uvicorn会在控制台输出详细日志：

```
INFO:     Uvicorn running on http://0.0.0.0:8000
INFO:     Application startup complete.
INFO:     127.0.0.1:52000 - "GET /api/packages HTTP/1.1" 200 OK
```

### 使用FastAPI调试工具

访问 `/docs` 可以直接在浏览器中测试API。

## 🚀 部署

### 生产环境部署

```bash
# 使用 gunicorn + uvicorn
pip install gunicorn
gunicorn main:app -w 4 -k uvicorn.workers.UvicornWorker --bind 0.0.0.0:8000
```

### Docker部署

创建 `Dockerfile`:

```dockerfile
FROM python:3.9-slim

WORKDIR /app

COPY requirements.txt .
RUN pip install --no-cache-dir -r requirements.txt

COPY . .

CMD ["uvicorn", "main:app", "--host", "0.0.0.0", "--port", "8000"]
```

构建和运行：

```bash
docker build -t logistics-system .
docker run -p 8000:8000 logistics-system
```

## ⚠️ 注意事项

1. **数据持久化**: 当前版本数据存储在内存中，重启后数据会丢失。生产环境建议接入数据库。
2. **并发处理**: 当前为单进程运行，生产环境建议使用多进程部署。
3. **安全性**: 未实现身份验证，生产环境需要添加认证和授权机制。

## 📚 相关文档

- [领域模型文档](./领域模型文档.md) - 详细的设计文档
- [项目总结](./项目总结.md) - 项目总结报告
- [FastAPI文档](https://fastapi.tiangolo.com/) - FastAPI官方文档

## 🎉 总结

本项目成功将命令行版本的快递物流管理系统改造为现代化的Web应用，具有：

- ✅ 完整的RESTful API
- ✅ 美观的Web界面
- ✅ 自动生成的API文档
- ✅ 良好的代码组织结构
- ✅ 易于扩展和维护

适合用于学习FastAPI、Web开发和物流系统设计。

---

**开发日期**: 2025年12月7日  
**技术栈**: FastAPI + Uvicorn + Pydantic  
**代码行数**: 约 1500+ 行
