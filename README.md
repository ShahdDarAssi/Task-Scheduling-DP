Intelligent Daily Task Scheduling System

Description:
This project implements a task scheduling system using Dynamic Programming based on the Knapsack Problem.

Features:
- Reads tasks from a file (tasks.txt)
- Each task has:
  - Time (hours)
  - Productivity value
- Calculates optimal schedule using DP
- Displays DP table
- Compares with Greedy approach
- GUI for user interaction

Algorithm:
We use 0/1 Knapsack Dynamic Programming:

Maximize:
value

Subject to:
total time ≤ 8 hours

Recurrence Relation:
dp[i][w] = max(
    dp[i-1][w],
    value[i] + dp[i-1][w - time[i]]
)

Example
Input:
Study Algorithms (3h, 9)
Do Homework (4h, 6)
Read Book (1h, 5)

Output:
Optimal tasks → 3 + 4 + 1 = 8 hours  
Total productivity = 24

Technologies
- Java
- JavaFX (GUI)
- File Handling

Author:
Shahd Assi
