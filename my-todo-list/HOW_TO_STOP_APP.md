# 🛑 How to Stop the Running Application

## Method 1: Using Keyboard (Recommended) ⌨️

If the application is running in your terminal/command prompt:

### Windows (Git Bash/CMD/PowerShell)
Press: **`Ctrl + C`**

### Mac/Linux
Press: **`Ctrl + C`**

This sends a SIGTERM signal to gracefully stop the Spring Boot application.

---

## Method 2: Close the Terminal Window 🪟

Simply close the terminal window where the application is running. The application will stop automatically.

**Warning**: This is less graceful and may leave the port occupied temporarily.

---

## Method 3: Kill the Process (If stuck) 💀

### Find the Process

**Windows (PowerShell)**:
```powershell
# Find the process using port 8080
netstat -ano | findstr :8080

# This will show something like:
# TCP    0.0.0.0:8080    0.0.0.0:0    LISTENING    12345
# The last number (12345) is the PID

# Kill the process
taskkill /PID 12345 /F
```

**Windows (Git Bash)**:
```bash
# Find the process
netstat -ano | grep :8080

# Kill it
taskkill //PID 12345 //F
```

**Mac/Linux**:
```bash
# Find the process using port 8080
lsof -ti:8080

# Kill it
kill -9 $(lsof -ti:8080)
```

---

## Method 4: Using Task Manager (Windows) 📋

1. Press **`Ctrl + Shift + Esc`** to open Task Manager
2. Click on "Details" tab
3. Find **`java.exe`** or **`javaw.exe`**
4. Right-click → **End Task**

---

## Method 5: Using Activity Monitor (Mac) 🍎

1. Open **Activity Monitor** (Applications → Utilities)
2. Search for **`java`**
3. Select the process
4. Click the **X** button (Quit Process)
5. Choose **Force Quit**

---

## Verify Application is Stopped ✅

### Check if Port 8080 is Free

**Windows**:
```bash
netstat -ano | findstr :8080
```

**Mac/Linux**:
```bash
lsof -ti:8080
```

If nothing is returned, the port is free and the application is stopped.

### Try Accessing the Application

Open browser to: **http://localhost:8080**

If you see: "This site can't be reached" → Application is stopped ✅

---

## Troubleshooting 🔧

### Problem: Port Still in Use After Stopping

**Symptoms**: Can't restart application, "Port 8080 is already in use"

**Solution**:
```bash
# Windows
netstat -ano | findstr :8080
taskkill /PID <PID> /F

# Mac/Linux
lsof -ti:8080 | xargs kill -9
```

### Problem: Can't Stop with Ctrl+C

**Solution**: Use Method 3 (Kill Process)

### Problem: Multiple Java Processes Running

**Solution**: 
1. Check which one is using port 8080
2. Kill only that specific process by PID

---

## Clean Restart Steps 🔄

1. **Stop the application** (Ctrl+C)
2. **Wait 2-3 seconds** (for clean shutdown)
3. **Verify port is free** (optional)
4. **Restart**: `java -jar target/my-todo-list-1.0.0.jar`

---

## Background vs Foreground Running 🎬

### If Started with `mvn spring-boot:run`
- Runs in **foreground**
- Stop with: **Ctrl+C**
- Terminal is occupied

### If Started with `java -jar ... &` (Background)
- Runs in **background**
- Terminal is free
- Stop with: **kill command** or find PID first

**Example**:
```bash
# Start in background
java -jar target/my-todo-list-1.0.0.jar &

# Get the PID
jobs -l

# Kill it
kill %1
```

---

## Quick Reference Card 🎴

| Scenario | Solution |
|----------|----------|
| Normal stop | **Ctrl + C** |
| Stuck terminal | Close window |
| Port occupied | Find & kill PID |
| Can't access terminal | Task Manager / Activity Monitor |
| Multiple instances | Kill by specific PID |

---

## Best Practices ✨

1. **Always use Ctrl+C first** (graceful shutdown)
2. **Wait a few seconds** before restarting
3. **Check logs** if application won't stop
4. **One instance only** - avoid running multiple copies
5. **Use Task Manager** only as last resort

---

**Status**: You now know 5 different ways to stop the application! 🎉

