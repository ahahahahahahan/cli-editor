# ⭐Lab1：基于命令行输入的文本编辑器（cli-editor）

## 项目整体架构

### 目录结构说明

```
org.example/
├── Main.java                    # 程序入口
├── editor/                      # 编辑器核心模块
│   ├── Editor.java              # 编辑器接口
│   ├── TextEditor.java          # 文本编辑器实现
│   ├── EditorType.java          # 编辑器类型枚举
│   └── EditorFactory.java       # 编辑器工厂（工厂模式）
├── command/                     # 命令模式模块
│   ├── Command.java             # 命令接口
│   ├── UndoableCommand.java     # 可撤销命令接口
│   ├── AppendCommand.java       # 追加命令
│   ├── InsertCommand.java       # 插入命令
│   ├── DeleteCommand.java        # 删除命令
│   ├── ReplaceCommand.java      # 替换命令
│   └── ShowCommand.java         # 显示命令
├── parser/                      # 命令解析模块
│   ├── CommandParser.java       # 命令解析器
│   ├── CommandDispatcher.java   # 命令分发器接口
│   └── TextCommandDispatcher.java # 文本命令分发器
├── workspace/                   # 工作区管理模块
│   └── Workspace.java           # 工作区管理（观察者模式）
├── logging/                     # 日志模块
│   └── Logging.java             # 日志记录（观察者模式）
├── observer/                    # 观察者模式基础
│   ├── Observer.java            # 观察者接口
│   ├── Observable.java          # 可观察对象接口
│   ├── Event.java               # 事件对象
│   └── EventType.java           # 事件类型枚举
└── memento/                     # 备忘录模式
    └── WorkspaceMemento.java    # 工作区状态备忘录
```

## 核心模块说明

### 1. 编辑器模块 (`editor/`)

职责：定义编辑器的抽象和具体实现

- `Editor.java` - 编辑器接口
  - 定义编辑操作（append/insert/delete/replace/show）
  - 定义 undo/redo 支持
  - 定义文件状态管理

- `TextEditor.java` - 文本编辑器实现
  - 使用 `List<String>` 存储文本（行数组）
  - 实现所有编辑操作
  - 维护 undo/redo 栈

- `EditorType.java` - 编辑器类型枚举
  - `TEXT` - 文本编辑器
  - `XML` - XML编辑器（预留扩展）

- `EditorFactory.java` - 编辑器工厂
  - 根据文件后缀自动创建对应编辑器
  - 实现工厂模式，支持扩展

### 2. 命令模式模块 (`command/`)

职责：封装编辑操作为命令对象，支持撤销/重做

- `Command.java` - 命令接口
  - `execute()` - 执行命令
  - `getCommandString()` - 获取命令字符串（用于日志）

- `UndoableCommand.java` - 可撤销命令接口
  - `undo()` - 撤销操作

- 具体命令类：
  - `AppendCommand` - 追加文本
  - `InsertCommand` - 插入文本
  - `DeleteCommand` - 删除文本
  - `ReplaceCommand` - 替换文本
  - `ShowCommand` - 显示内容（不可撤销）

### 3. 命令解析模块 (`parser/`)

职责：解析用户输入，分发到对应的处理器

- `CommandParser.java` - 命令解析器
  - 解析用户输入的命令字符串
  - 调用对应的处理函数
  - 管理命令分发器列表

- `CommandDispatcher.java` - 命令分发器接口
  - `canHandle()` - 检查是否能处理该命令
  - `handleCommand()` - 处理命令

- `TextCommandDispatcher.java` - 文本命令分发器
  - 处理文本编辑器专用命令
  - 将命令转发给 Workspace 执行

### 4. 工作区模块 (`workspace/`)

职责：管理多个打开的文件，协调编辑器操作

- `Workspace.java` - 工作区管理
  - 管理多个编辑器实例（`Map<String, Editor>`）
  - 管理活动文件
  - 实现观察者模式（发布事件）
  - 实现状态持久化（备忘录模式）
  - 协调命令执行

### 5. 日志模块 (`logging/`)

职责：记录命令执行历史

- `Logging.java` - 日志记录器
  - 实现观察者接口，监听命令执行事件
  - 自动检测文件首行 `# log` 启用日志
  - 将命令记录到 `.filename.log` 文件

### 6. 观察者模式基础 (`observer/`)

职责：实现事件通知机制

- `Observer.java` - 观察者接口
- `Observable.java` - 可观察对象接口
- `Event.java` - 事件对象
- `EventType.java` - 事件类型枚举

### 7. 备忘录模式 (`memento/`)

职责：保存和恢复工作区状态

- `WorkspaceMemento.java` - 工作区状态备忘录
  - 保存打开的文件列表
  - 保存活动文件
  - 保存文件修改状态
  - 保存编辑器类型

## 整体架构图

```
┌─────────────────────────────────────────────────────────┐
│                    Main.java (入口)                      │
│  ┌─────────────┐  ┌──────────────┐  ┌──────────────┐   │
│  │  Workspace │  │ CommandParser│  │   Logging   │   │
│  └──────┬──────┘  └──────┬───────┘  └──────┬──────┘   │
└─────────┼─────────────────┼──────────────────┼─────────┘
          │                 │                  │
          │ 观察者模式       │ 命令分发          │ 观察者
          │                 │                  │
┌─────────▼─────────────────▼──────────────────▼─────────┐
│                    Workspace                            │
│  ┌──────────────────────────────────────────────────┐  │
│  │  Map<FilePath, Editor>  editors                 │  │
│  │  Map<FilePath, EditorType>  editorTypes         │  │
│  │  String activeFilePath                           │  │
│  └──────────────────────────────────────────────────┘  │
│                                                          │
│  ┌──────────────┐  ┌──────────────┐                   │
│  │ EditorFactory│  │  Observer    │                   │
│  │  (工厂模式)   │  │  (观察者)    │                   │
│  └──────────────┘  └──────────────┘                   │
└──────────────────────────────────────────────────────────┘
          │
          │ 创建和管理
          │
┌─────────▼──────────────────────────────────────────────┐
│              Editor 接口 (策略模式)                      │
│  ┌──────────────┐         ┌──────────────┐           │
│  │ TextEditor   │         │ XMLEditor    │           │
│  │ (已实现)      │         │ (Lab2扩展)   │           │
│  └──────────────┘         └──────────────┘           │
└──────────────────────────────────────────────────────────┘
          │
          │ 执行命令
          │
┌─────────▼──────────────────────────────────────────────┐
│              Command 接口 (命令模式)                     │
│  ┌──────────────┐  ┌──────────────┐                   │
│  │ UndoableCmd │  │  ShowCommand │                   │
│  │  (可撤销)    │  │  (不可撤销)  │                   │
│  └──────────────┘  └──────────────┘                   │
└──────────────────────────────────────────────────────────┘
          │
          │ 记录日志
          │
┌─────────▼──────────────────────────────────────────────┐
│              Logging (观察者)                           │
│  监听 Workspace 的事件，记录到日志文件                   │
└──────────────────────────────────────────────────────────┘
```

## 设计模式应用

| 设计模式   | 应用位置                | 作用                       |
| ---------- | ----------------------- | -------------------------- |
| 工厂模式   | `EditorFactory`         | 根据文件类型创建编辑器     |
| 命令模式   | `command/` 包           | 封装操作，支持 undo/redo   |
| 观察者模式 | `Workspace` + `Logging` | 事件通知，日志记录         |
| 备忘录模式 | `WorkspaceMemento`      | 工作区状态持久化           |
| 策略模式   | `CommandDispatcher`     | 不同编辑器使用不同命令策略 |

## 数据流向

```
用户输入
   ↓
CommandParser (解析命令)
   ↓
CommandDispatcher (分发到对应处理器)
   ↓
Workspace (协调执行)
   ↓
Editor (执行具体操作)
   ↓
Command (命令对象，支持undo/redo)
   ↓
Event (发布事件)
   ↓
Logging (记录日志)
```

# ⭐Lab2（XML编辑器）：可能的扩展点

1. 添加 `XMLEditor.java` - 实现 `Editor` 接口
2. 添加 `XMLCommandDispatcher.java` - 实现 `CommandDispatcher` 接口
3. 修改 `EditorFactory.java` - 启用 XML 编辑器创建
4. 修改 `CommandParser.java` - 注册 XML 命令分发器

预计扩展较为方便，尽量少地修改原来的代码，只是新增代码。
