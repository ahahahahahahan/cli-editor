# UML图使用说明

## 一、环境准备

### VS Code插件安装

1. **安装 PlantUML 插件**
   - 打开VS Code扩展市场
   - 搜索 "PlantUML"
   - 安装 `jebbs.plantuml`

2. **安装 Graphviz** (必需)
   ```powershell
   # Windows (使用 chocolatey)
   choco install graphviz
   
   # 或下载安装包
   # https://graphviz.org/download/
   ```

3. **安装 Java** (必需)
   - 下载安装 JRE 或 JDK
   - https://www.java.com/

## 二、查看UML图

### 方法1: 在VS Code中预览

1. 打开 `.puml` 文件
2. 按 `Alt + D` 或 右键选择 "Preview Current Diagram"
3. 实时预览图形

### 方法2: 导出为图片

1. 打开 `.puml` 文件
2. 按 `Ctrl + Shift + P`
3. 输入 "PlantUML: Export Current Diagram"
4. 选择格式：
   - PNG (推荐，用于文档)
   - SVG (矢量图，可缩放)
   - PDF (打印)

## 三、UML图说明

### 1. class_diagram.puml - 类图
**用途**: 展示系统的静态结构
- 所有实体、值对象、枚举
- 类之间的关系
- 属性和方法

**关键概念**:
- `<<Entity>>`: 实体
- `<<Value Object>>`: 值对象
- `<<Aggregate Root>>`: 聚合根
- `*--`: 组合关系
- `o--`: 聚合关系
- `-->`: 依赖关系

### 2. package_state_diagram.puml - 状态图
**用途**: 展示包裹的状态转换
- 8种包裹状态
- 状态转换条件
- 异常处理流程

**阅读方式**:
- 圆角矩形: 状态
- 箭头: 转换
- 文字: 转换条件

### 3. main_flow_sequence.puml - 主流程时序图
**用途**: 展示正常业务流程
- 从寄件到签收的完整过程
- 对象间的交互顺序
- 方法调用关系

**阅读方式**:
- 从上到下按时间顺序
- 箭头表示方法调用
- 数字表示步骤顺序

### 4. exception_flow_sequence.puml - 异常流程时序图
**用途**: 展示异常处理机制
- 3种典型异常场景
- 异常恢复流程
- 重试机制

### 5. system_architecture.puml - 架构图
**用途**: 展示系统分层结构
- 领域层
- 应用层
- 接口层
- 基础设施层

## 四、在文档中使用

### Markdown中嵌入

```markdown
![类图](uml/class_diagram.png)
```

### LaTeX中嵌入

```latex
\includegraphics[width=\textwidth]{uml/class_diagram.png}
```

### Word中使用

1. 导出为PNG
2. 插入 -> 图片
3. 选择导出的PNG文件

## 五、在线编辑

如果无法安装本地环境，可使用在线工具：

- **PlantUML Online Server**: http://www.plantuml.com/plantuml/
- **PlantText**: https://www.planttext.com/

复制 `.puml` 文件内容，粘贴到在线编辑器即可查看。

## 六、常见问题

### Q1: 预览显示 "cannot find Graphviz"
**解决**: 
1. 确保已安装 Graphviz
2. 将 Graphviz bin 目录添加到系统 PATH
3. 重启 VS Code

### Q2: 中文显示乱码
**解决**: 
1. 确保 .puml 文件保存为 UTF-8 编码
2. 在文件开头添加: `skinparam defaultFontName SimSun`

### Q3: 图片导出失败
**解决**:
1. 检查文件路径是否有中文
2. 确保有写入权限
3. 尝试导出到其他目录

## 七、推荐阅读

- PlantUML 官方文档: https://plantuml.com/zh/
- UML 类图教程: https://plantuml.com/zh/class-diagram
- UML 状态图教程: https://plantuml.com/zh/state-diagram
- UML 时序图教程: https://plantuml.com/zh/sequence-diagram

## 八、文件列表

| 文件名 | 描述 | 图表类型 |
|--------|------|----------|
| class_diagram.puml | 完整的领域模型类图 | 类图 |
| package_state_diagram.puml | 包裹状态转换图 | 状态图 |
| main_flow_sequence.puml | 主流程时序图 | 时序图 |
| exception_flow_sequence.puml | 异常处理时序图 | 时序图 |
| system_architecture.puml | 系统架构图 | 组件图 |

## 九、快速开始

1. 安装 VS Code PlantUML 插件
2. 打开 `class_diagram.puml`
3. 按 `Alt + D` 查看预览
4. 导出为 PNG 图片

就这么简单！
