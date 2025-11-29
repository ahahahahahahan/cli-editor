# ⭐Lab1：基于命令行输入的文本编辑器（cli-editor）

## 项目整体架构

### 目录结构说明

```
org.example/
├── Main.java                        # 程序入口
├── editor/                          # 编辑器核心模块
│   ├── Editor.java                  # 编辑器接口
│   ├── TextEditor.java              # 文本编辑器实现
│   ├── EditorType.java              # 编辑器类型枚举
│   ├── EditorFactory.java           # 编辑器工厂
│   └── xml/
│       ├── XmlEditor.java           # XML编辑器实现
│       └── XmlElement.java          # XML元素节点抽象
├── command/                         # 命令模式模块
│   ├── Command.java                 # 命令接口
│   ├── UndoableCommand.java         # 可撤销命令接口
│   ├── AppendCommand.java           # 文本：追加命令
│   ├── InsertCommand.java           # 文本：插入命令
│   ├── DeleteCommand.java           # 文本：删除命令
│   ├── ReplaceCommand.java          # 文本：替换命令
│   ├── ShowCommand.java             # 文本：显示命令
│   └── xml/                         # XML结构化编辑命令
│       ├── AppendChildCommand.java  # 追加子节点
│       ├── InsertBeforeCommand.java # 在指定节点之前插入
│       ├── EditIdCommand.java       # 修改节点 id
│       ├── EditTextCommand.java     # 修改节点文本
│       └── XmlTreeCommand.java      # 树形结构查看命令
├── parser/                          # 命令解析模块
│   ├── CommandParser.java           # 命令解析器
│   ├── CommandDispatcher.java       # 命令分发器接口
│   ├── TextCommandDispatcher.java   # 文本命令分发器
│   └── XmlCommandDispatcher.java    # XML命令分发器
├── workspace/                       # 工作区管理模块
│   └── Workspace.java               # 工作区管理
├── logging/                         # 日志模块
│   └── Logging.java                 # 日志记录
├── spellcheck/                      # 拼写检查模块
│   ├── SpellChecker.java            # 拼写检查适配器接口
│   ├── SimpleSpellChecker.java      # 简单内置检查实现
│   └── SpellError.java              # 拼写错误信息
├── statistics/                      # 统计模块
│   └── Statistics.java              # 文件编辑时长统计
├── observer/                        # 观察者模式基础
│   ├── Observer.java                # 观察者接口
│   ├── Observable.java              # 可观察对象接口
│   ├── Event.java                   # 事件对象
│   └── EventType.java               # 事件类型枚举
└── memento/                         # 备忘录模式
    └── WorkspaceMemento.java        # 工作区状态备忘录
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
  - 实现 `append/insert/delete/replace/show` 等行文本操作
  - 维护 undo/redo 栈
  - 支持 `# log` / `# log -e` 等日志开关首行

- `EditorType.java` - 编辑器类型枚举
  - `TEXT` - 文本编辑器（`.txt` 等）
  - `XML` - XML编辑器（`.xml`）
  - 提供 `fromFilePath` / `fromName` 辅助方法，根据文件后缀或名称决定编辑器类型

- `EditorFactory.java` - 编辑器工厂
  - 根据文件后缀自动创建 `TextEditor` 或 `XmlEditor`
  - 支持全局首选编辑器类型 `preferredType`
  - 提供 `createEditor(filePath)` 与 `createEditor(EditorType, filePath)` 两种创建方式

- `xml/XmlEditor.java` - XML编辑器实现
  - 使用 `XmlElement` 构建树形DOM结构，不再按“行/列”进行文本编辑
  - 支持基于命令的结构化编辑（插入/删除节点、修改 id、修改文本等）
  - 维护 undo/redo 栈，与文本编辑器保持一致的命令回滚语义
  - 提供 `show()` 输出完整 XML 文本，`showTree()` 输出树形结构

- `xml/XmlElement.java` - XML 元素抽象
  - 封装标签名、`id`、属性、文本内容与子节点列表
  - 提供 `toXmlString(indent)` 与树遍历等方法

### 2. 命令模式模块 (`command/`)

职责：封装编辑操作为命令对象，支持撤销/重做

- `Command.java` - 命令接口
  - `execute()` - 执行命令
  - `getCommandString()` - 获取命令字符串（用于日志）

- `UndoableCommand.java` - 可撤销命令接口
  - `undo()` - 撤销操作

- 具体命令类（文本编辑）：
  - `AppendCommand` - 追加文本
  - `InsertCommand` - 插入文本
  - `DeleteCommand` - 删除文本
  - `ReplaceCommand` - 替换文本
  - `ShowCommand` - 显示内容（不可撤销）

- 具体命令类（XML结构化编辑，位于 `command/xml/`）：
  - `AppendChildCommand` - 在给定父节点下追加子节点
  - `InsertBeforeCommand` - 在目标节点之前插入兄弟节点
  - `EditIdCommand` - 修改元素的 `id` 属性（并维护 `id` 索引）
  - `EditTextCommand` - 修改元素文本内容
  - `DeleteCommand` - 删除指定 `id` 的节点（及其子树）
  - `XmlTreeCommand` - 以树形结构打印当前 XML 文档

### 3. 命令解析模块 (`parser/`)

职责：解析用户输入，分发到对应的处理器

- `CommandParser.java` - 命令解析器
  - 解析用户输入的命令字符串
  - 负责顶层命令：`load/save/init/close/edit/editor-list/dir-tree/xml-tree/spell-check/undo/redo/log-on/log-off/log-show` 等
  - 使用命令分发器处理具体编辑命令（`append/insert/delete/replace/show`、XML结构化命令）
  - 管理命令分发器列表，并按当前文件的 `EditorType` 选择合适分发器

- `CommandDispatcher.java` - 命令分发器接口（策略模式）
  - `canHandle()` - 检查是否能处理该命令（结合命令名 + `EditorType`）
  - `handleCommand()` - 处理命令（创建命令对象并委托给 `Workspace` 执行）

- `TextCommandDispatcher.java` - 文本命令分发器
  - 处理文本编辑器专用命令：`append/insert/delete/replace/show`
  - 将命令转发给 `Workspace.executeCommand`

- `XmlCommandDispatcher.java` - XML命令分发器
  - 仅在 `EditorType.XML` 下生效
  - 处理结构化命令：`insert-before/append-child/edit-id/edit-text/delete/xml-tree`
  - 对命令参数做正则解析，构造对应 XML 命令对象

### 4. 工作区模块 (`workspace/`)

职责：管理多个打开的文件，协调编辑器操作

- `Workspace.java` - 工作区管理
  - 管理多个编辑器实例（`Map<String, Editor>`）
  - 维护文件对应的 `EditorType`，支持同一工作区同时打开文本和 XML 文件
  - 管理活动文件（切换、关闭、新建缓冲区 `createBuffer`）
  - 实现观察者模式（发布 `FILE_LOADED/FILE_SAVED/FILE_CLOSED/FILE_MODIFIED/COMMAND_EXECUTED` 等事件）
  - 实现状态持久化（备忘录模式，保存到 `.workspace_state.txt`）
  - 协调命令执行、undo/redo，并向观察者发送事件

### 5. 日志模块 (`logging/`)

职责：记录命令执行历史

- `Logging.java` - 日志记录器
  - 实现观察者接口，监听 `Workspace` 事件
  - 自动检测文件首行 `# log` 或 `# log -e <cmd>` 启用日志，并支持命令过滤
  - 也可通过命令 `log-on/log-off/log-show` 手动控制日志
  - 将命令记录到 `.filename.log` 文件，每行格式为：`时间戳 + 命令字符串`

### 6. 观察者模式基础 (`observer/`)

职责：实现事件通知机制

- `Observer.java` - 观察者接口
- `Observable.java` - 可观察对象接口
- `Event.java` - 事件对象（包含事件类型、命令、时间戳、文件路径）
- `EventType.java` - 事件类型枚举

### 7. 备忘录模式 (`memento/`)

职责：保存和恢复工作区状态

- `WorkspaceMemento.java` - 工作区状态备忘录
  - 保存打开的文件列表
  - 保存活动文件
  - 保存文件修改状态
  - 保存编辑器类型

### 8. 统计模块 (`statistics/`)

职责：记录每个文件的编辑时长

- `Statistics.java`
  - 实现 `Observer` 接口，监听 `FILE_LOADED/FILE_CLOSED` 等事件
  - 记录当前活动文件的起始编辑时间与累计时长
  - 提供 `getFormattedDuration(filePath)` 以“秒/分钟/小时/天”格式输出时长
  - 在命令 `editor-list` 输出中显示每个文件的编辑时长

### 9. 拼写检查模块 (`spellcheck/`)

职责：对文本内容进行简单拼写检查（演示适配器模式）

- `SpellChecker.java` - 拼写检查器接口
  - 屏蔽具体实现细节，便于未来接入第三方拼写检查库
  - `List<SpellError> check(String text)`

- `SimpleSpellChecker.java` - 简单实现
  - 使用内置英文单词字典做粗略检查
  - 忽略纯数字、全大写等情况

- `SpellError.java` - 拼写错误信息
  - 记录行号、列号、错误单词及建议替换词
  - 供 `spell-check` 命令输出友好的提示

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
│  │ (lab1实现)    │        │ (Lab2实现)    │           │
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
| 观察者模式 | `Workspace` + `Logging` + `Statistics` | 事件通知，日志与统计 |
| 备忘录模式 | `WorkspaceMemento`      | 工作区状态持久化           |
| 策略模式   | `CommandDispatcher`     | 不同编辑器使用不同命令策略 |
| 适配器模式 | `SpellChecker`          | 屏蔽拼写检查实现细节       |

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
   ↓
Statistics (记录编辑时长)
```

## ⭐Lab2（XML编辑器 & 高级功能）：实现概述

本项目已在 Lab1 的基础上完成了 XML 编辑器与若干高级功能扩展，主要包括：

- **XML 编辑器**
  - 新增 `editor/xml/XmlEditor.java` 与 `XmlElement.java`，使用树结构管理 XML 文档
  - 通过 `EditorFactory` 与 `EditorType.XML` 自动根据 `.xml` 后缀选择 XML 编辑器
  - 提供 `xml-tree` 命令查看当前 XML 文件的树形结构

- **XML 结构化编辑命令**
  - 通过 `XmlCommandDispatcher` 注册一组结构化命令：
    - `insert-before <tag> <newId> <targetId> ["text"]`
    - `append-child <tag> <newId> <parentId> ["text"]`
    - `edit-id <oldId> <newId>`
    - `edit-text <elementId> ["text"]`
    - `delete <elementId>`
    - `xml-tree [file]`
  - 所有命令均基于节点 `id` 进行定位，避免直接操作原始字符串

- **拼写检查**
  - 新增命令：`spell-check [file]`
  - 使用 `spellcheck` 包下的 `SpellChecker` / `SimpleSpellChecker` 对文本内容进行简单拼写检查
  - 输出每个错误的行号、列号、单词与建议替换

- **编辑时长统计**
  - 通过 `statistics.Statistics` 监听 `Workspace` 事件，记录每个文件的编辑时长
  - 在 `editor-list` 命令输出中附带显示“X秒 / X分钟 / X小时 / X天”等人类可读的时长信息

- **目录树浏览**
  - 新增 `dir-tree [path]` 命令，以树形结构打印目录内容，便于在 CLI 中浏览项目结构

