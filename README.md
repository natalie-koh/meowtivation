# 🐾 ProductivityPet

A gamified productivity app where your virtual pet's happiness depends on how well you manage your tasks. Complete your tasks on time, and your pet thrives. Slack off, and it suffers.

---

## 📖 Table of Contents

- [Overview](#overview)
- [Features](#features)
- [Architecture](#architecture)
- [Class Structure](#class-structure)
- [Pet States](#pet-states)
- [Task Managers](#task-managers)
- [Getting Started](#getting-started)
- [How It Works](#how-it-works)

---

## Overview

ProductivityPet combines task management with a virtual pet system to keep you motivated. Your pet's mood and level are directly tied to your productivity — earning XP by completing tasks, losing health when tasks go overdue, and levelling up as you build good habits.

---

## ✨ Features

- **Virtual Pet Companion** — A pet with dynamic states (Happy, Normal, Tired, Stressed) that reacts to your productivity
- **XP & Levelling System** — Earn XP by completing tasks; your pet levels up as you do
- **Three Task Categories** — Manage Study, Personal, and Workout tasks separately
- **Overdue Penalty System** — Missed deadlines apply penalties to your pet's wellbeing
- **Completion Rate Tracking** — Monitor your overall productivity at a glance
- **User Accounts** — Secure login with password reset support

---

## 🏗️ Architecture

The app is built around four core components:

```
User
 └── Pet  ←──────────────────── PetState (enum)
              ↑
         ProductivityEngine
              ↓
         TaskManager (abstract)
          ├── StudyManager
          ├── PersonalManager
          └── WorkoutManager
                   ↓
                 Task
```

The `ProductivityEngine` acts as the central coordinator — it links the `Pet` to the `TaskManager`, applies overdue penalties, updates the pet's status based on task performance, and calculates the overall completion rate.

---

## 🧩 Class Structure

### `User`
Represents an account in the system.

| Attribute | Type |
|-----------|------|
| email | String |
| password | String |
| userId | String |
| pet | Pet |

**Methods:** `resetPassword()`, `addUser()`, `removeUser()`

---

### `Pet`
The virtual companion whose state reflects your productivity.

| Attribute | Type |
|-----------|------|
| name | String |
| level | int |
| xp | int |
| state | PetState |

**Methods:** `gainXP(int)`, `levelUp()`, `updateState()`, `getStatus(): String`

---

### `ProductivityEngine`
The core engine linking the pet to task management.

| Attribute | Type |
|-----------|------|
| pet | Pet |
| taskManager | TaskManager |

**Methods:** `applyOverduePenalty()`, `updatePetStatus(tasks)`, `calculateCompletionRate(): double`

---

### `TaskManager` *(Abstract)*
Base class for all task category managers. Handles task CRUD and category management.

| Attribute | Type |
|-----------|------|
| tasks | Dict\<Task\> |

**Methods:** `addTask()`, `removeTask()`, `getAllTask()`, `getOverdueTasks()`, `getCateTask()`, `removeCate()`, `addCate()`, `editCate()`, `calculateXP(): int` *(abstract)*

---

### `Task`
Represents a single to-do item.

| Attribute | Type |
|-----------|------|
| cateName | String |
| taskId | String |
| title | String |
| dueDate | datetime |
| isComplete | boolean |

**Methods:** `editTask()`, `markCompleted(): boolean`, `isOverdue(): boolean`

---

## 🐱 Pet States

Your pet's emotional state is determined by your task completion performance:

| State | Meaning |
|-------|---------|
| 😄 **Happy** | You're on top of your tasks |
| 😐 **Normal** | Keeping up, but room to improve |
| 😴 **Tired** | Falling behind on tasks |
| 😰 **Stressed** | Significant overdue tasks pending |

---

## 📚 Task Managers

Each manager extends `TaskManager` and implements its own XP calculation:

| Manager | Focus | XP Logic |
|---------|-------|----------|
| `StudyManager` | Academic tasks | Custom study-based XP |
| `PersonalManager` | Personal goals & errands | Custom personal XP |
| `WorkoutManager` | Fitness & exercise | Custom workout XP |

---

## 🚀 Getting Started

```bash
# Clone the repository
git clone https://github.com/your-username/productivity-pet.git
cd productivity-pet

# Install dependencies
# (add your install command here, e.g. npm install / pip install -r requirements.txt)

# Run the app
# (add your run command here)
```

---

## ⚙️ How It Works

1. **Create an account** — A `User` is created along with their `Pet`
2. **Add tasks** — Tasks are added through the appropriate manager (Study / Personal / Workout)
3. **Complete tasks** — Marking tasks complete triggers `gainXP()` on your pet
4. **Engine updates** — `ProductivityEngine` runs `updatePetStatus()` to reflect your pet's new state
5. **Overdue tasks** — If tasks pass their `dueDate`, `applyOverduePenalty()` is triggered
6. **Level up** — Accumulate enough XP and your pet calls `levelUp()`, improving its baseline state

---

## 🛠️ Tech Stack

> *(Update this section to match your actual implementation)*

- **Language:** Java / Python / TypeScript *(choose yours)*
- **Storage:** In-memory / Database *(choose yours)*
- **UI:** CLI / Web / Mobile *(choose yours)*

---

## 📄 License

MIT License — feel free to use and adapt this project.
