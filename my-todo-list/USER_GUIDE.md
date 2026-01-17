# 📖 Todo List Application - User Guide

**Version**: 1.0.0  
**Last Updated**: January 16, 2026

---

## Table of Contents
1. [Getting Started](#getting-started)
2. [Creating Tasks](#creating-tasks)
3. [Managing Tasks](#managing-tasks)
4. [Understanding Urgency Colors](#understanding-urgency-colors)
5. [Archive Management](#archive-management)
6. [Keyboard Shortcuts](#keyboard-shortcuts)
7. [Troubleshooting](#troubleshooting)
8. [FAQ](#faq)

---

## Getting Started

### Accessing the Application

1. Ensure the application is running:
   ```bash
   java -jar my-todo-list-1.0.0.jar
   ```

2. Open your web browser

3. Navigate to: **http://localhost:8080**

4. You should see the Todo List interface with:
   - "Add New Task" form at the top
   - "Active Tasks" section below
   - "Archive" section (hidden by default)
   - Color legend at the bottom

### First-Time Setup

No setup required! The application:
- Creates the database automatically (`todolist.db`)
- Is ready to use immediately
- Stores all data locally

---

## Creating Tasks

### How to Create a New Task

1. **Locate the "Add New Task" section** at the top of the page

2. **Fill in the form**:
   - **Title** (required): Enter a descriptive name for your task
     - Maximum 255 characters
     - Example: "Buy groceries"
   
   - **Description** (optional): Add additional details
     - Maximum 5,000 characters
     - Example: "Milk, eggs, bread, and cheese"
   
   - **Due Date** (required): Select when the task is due
     - Click the date picker
     - Choose a date from the calendar
     - Or type in format: MM/DD/YYYY

3. **Click "Add Task"** button (or press Enter)

4. **Success!** You'll see:
   - A green success message: "Task created successfully!"
   - Your new task appears in the "Active Tasks" section
   - The form clears automatically
   - The task is color-coded based on its due date

### Tips for Creating Tasks

✅ **Be specific** - Use clear, actionable titles  
✅ **Use descriptions** - Add context or details you'll need later  
✅ **Set realistic dates** - Choose achievable due dates  
✅ **Break down large tasks** - Create multiple smaller tasks instead  

---

## Managing Tasks

### Viewing Active Tasks

**Active Tasks Section** displays:
- All incomplete tasks
- Sorted by due date (earliest first)
- Color-coded by urgency
- Count badge showing total number

Each task card shows:
- ✅ Checkbox for completion
- 📝 Title and description
- 📅 Due date
- ⚠️ Urgency indicator
- ✏️ Edit button
- 🗑️ Delete button

### Editing a Task

1. **Find the task** you want to edit

2. **Click the "Edit" button** on the task card

3. The "Add New Task" form will:
   - Scroll into view
   - Populate with the task's current details
   - Change button to "Update Task"

4. **Modify the fields** as needed

5. **Click "Update Task"** to save changes

6. **Success!** You'll see:
   - A green message: "Task updated successfully!"
   - The updated task in the list
   - Updated urgency color if due date changed

### Completing a Task

**Method 1: Checkbox (Recommended)**
1. Click the **checkbox** next to the task
2. The task will:
   - Move to the Archive section
   - Show a success message
   - Update the Active count
   - Update the Archive count

**Method 2: Toggle Archive**
1. If a task is in the archive
2. Click its checkbox again to un-complete it
3. It will move back to Active Tasks

### Deleting a Task

1. **Find the task** to delete

2. **Click the "Delete" button** (🗑️)

3. **Confirm the deletion** in the dialog:
   - Click "OK" to permanently delete
   - Click "Cancel" to keep the task

4. **Success!** The task is removed immediately

⚠️ **Warning**: Deletion is permanent and cannot be undone!

---

## Understanding Urgency Colors

Tasks are automatically color-coded based on how soon they're due:

### 🟢 Green - No Rush (6+ days away)
- You have plenty of time
- Good for long-term planning
- Lowest priority visually

**Example**: Task due in 10 days

### 🟡 Yellow - Plan Ahead (2-5 days away)
- Should start thinking about this
- Moderate priority
- Consider scheduling time

**Example**: Task due in 3 days

### 🟠 Amber - Urgent (0-1 days away)
- Due today or tomorrow
- High priority
- Should address soon

**Example**: Task due tomorrow

### 🔴 Red - Overdue (Past due date)
- The deadline has passed
- Highest priority
- Needs immediate attention

**Example**: Task was due yesterday

### How It Works

The urgency level is calculated automatically:
- Based on the difference between today's date and the due date
- Updates automatically when you view your tasks
- No manual categorization needed
- The colored bar appears on the left side of each task

---

## Archive Management

### Viewing Archived Tasks

1. **Scroll to the "Archive" section**

2. **Click "Show Archive"** button

3. The archive expands showing:
   - All completed tasks
   - Sorted by completion date (newest first)
   - Grayed out appearance with strikethrough title
   - Selection checkboxes for batch operations

4. **Click "Hide Archive"** to collapse it again

### Managing Archived Items

**Archived tasks are read-only** - you cannot edit them directly.

**Options**:
- ✅ **Unmark as complete**: Click the checkbox to move back to Active
- 🗑️ **Delete selected**: Choose specific items to remove
- 🗑️ **Clear all**: Remove all archived items at once

### Deleting Selected Archived Tasks

1. **Show the archive** (if hidden)

2. **Select tasks** using the checkboxes on the left

3. The "Delete Selected (#)" button will:
   - Show how many are selected
   - Become enabled (blue)

4. **Click "Delete Selected (#)"**

5. **Confirm the deletion**

6. **Success!** Selected tasks are removed

### Clearing All Archived Tasks

1. **Show the archive** (if hidden)

2. **Click "Clear All Archive"** button

3. **Confirm the action** in the warning dialog:
   - ⚠️ "WARNING: This will permanently delete ALL archived tasks"

4. **Click "OK"** to proceed

5. **Success!** All archived tasks are removed

⚠️ **Warning**: This action cannot be undone!

---

## Keyboard Shortcuts

### Form Navigation

| Key | Action |
|-----|--------|
| `Tab` | Move to next field |
| `Shift + Tab` | Move to previous field |
| `Enter` | Submit form (when focused on form) |
| `Esc` | Clear form / Cancel edit |

### Accessibility

| Key | Action |
|-----|--------|
| `Tab` | Navigate through interactive elements |
| `Space` | Toggle checkboxes |
| `Enter` | Activate buttons |
| `Skip to main content` | Jump to main content (screen readers) |

---

## Troubleshooting

### Tasks Not Appearing

**Problem**: I added a task but don't see it

**Solutions**:
1. Check if page needs refresh (F5)
2. Verify the task was created (check for success message)
3. Check if task is in Archive (if you accidentally marked it complete)
4. Check browser console for errors (F12)

### Can't Edit a Task

**Problem**: Edit button doesn't work

**Solutions**:
1. Make sure the task is in Active section (not Archive)
2. Try refreshing the page
3. Check if another task is already in edit mode

### Due Date Not Selectable

**Problem**: Can't select a date in the past

**Solutions**:
- This is intentional - the date picker only allows today or future dates
- If you need to create a task with a past due date, you'll need to modify the database directly

### Data Not Persisting

**Problem**: Tasks disappear after closing the browser

**Solutions**:
1. Verify `todolist.db` file exists in the application directory
2. Check file permissions
3. Ensure application has write access to the directory

### Colors Not Showing Correctly

**Problem**: All tasks are the same color

**Solutions**:
1. Check if CSS files loaded properly (browser developer tools)
2. Try hard refresh: `Ctrl + Shift + R` (Windows) or `Cmd + Shift + R` (Mac)
3. Clear browser cache

---

## FAQ

### Q: Can I use this on my phone?

**A**: Yes! The interface is fully responsive and works on:
- 📱 Mobile phones (iOS, Android)
- 📱 Tablets (iPad, etc.)
- 💻 Desktops
- 💻 Laptops

### Q: Can multiple people use this at the same time?

**A**: This is a single-user application designed for personal use. While multiple people could access it, there's no user authentication or separation of data.

### Q: Where is my data stored?

**A**: All data is stored locally in a SQLite database file named `todolist.db` in the same directory as the application JAR file.

### Q: Can I backup my data?

**A**: Yes! Simply copy the `todolist.db` file to a safe location. To restore, replace the current database file with your backup.

### Q: How do I change the port from 8080?

**A**: Edit `src/main/resources/application.properties`:
```properties
server.port=9090
```
Then rebuild the application.

### Q: Can I change the urgency color thresholds?

**A**: Yes, but it requires code changes:
1. Edit `TodoItemServiceImpl.java`
2. Modify the `calculateUrgencyLevel()` method
3. Rebuild the application

### Q: Does this work offline?

**A**: Yes! Once the application is running, it works completely offline. The data is stored locally.

### Q: Can I export my tasks?

**A**: Currently, there's no built-in export feature. However, you can:
- Access the SQLite database directly
- Use SQLite tools to export to CSV/JSON
- Or add a custom export endpoint to the API

### Q: What happens if I close the browser?

**A**: Your tasks are safe! All data is persisted to the database immediately. When you reopen the browser, your tasks will still be there.

### Q: Can I print my task list?

**A**: Yes! Use your browser's print function (`Ctrl+P` or `Cmd+P`). The print stylesheet will show only the active tasks in a clean format.

### Q: What browsers are supported?

**A**: The application works on all modern browsers:
- ✅ Google Chrome (recommended)
- ✅ Mozilla Firefox
- ✅ Microsoft Edge
- ✅ Safari
- ✅ Opera

Minimum versions: Chrome 90+, Firefox 88+, Edge 90+, Safari 14+

---

## Tips & Best Practices

### Organizational Tips

1. **Use descriptive titles**: "Buy milk" is better than "Shopping"

2. **Break down large tasks**: Instead of "Plan vacation," create:
   - "Research destinations"
   - "Book flights"
   - "Reserve hotel"
   - "Plan itinerary"

3. **Review regularly**: Check your tasks daily to stay on track

4. **Archive completed items**: Keep your active list focused

5. **Use descriptions wisely**: Add important details, links, or notes

### Time Management

1. **Set realistic due dates**: Don't overschedule yourself

2. **Prioritize by color**: Focus on RED and AMBER items first

3. **Plan ahead for YELLOW tasks**: Don't wait until they become urgent

4. **Keep GREEN tasks manageable**: Don't let long-term tasks pile up

### Maintenance

1. **Clear archive regularly**: Prevent database bloat

2. **Update due dates**: If plans change, update your tasks

3. **Delete unnecessary tasks**: Remove outdated or irrelevant items

4. **Backup periodically**: Copy `todolist.db` to a safe location

---

## Getting Help

### Resources

- 📖 **README.md**: Project overview and setup
- 🏗️ **designdocument.md**: Architecture details
- 📡 **API_DOCUMENTATION.md**: REST API reference
- 🐛 **BUG_FIXES.md**: Known issues and fixes

### Support Channels

- Check the project README
- Review the design documentation
- Examine the code (open source!)

---

## Updates & Changelog

### Version 1.0.0 (Current)
- ✅ Full CRUD operations
- ✅ Color-coded urgency levels
- ✅ Archive management
- ✅ Responsive design
- ✅ Accessibility features
- ✅ SQLite persistence

### Upcoming Features (Planned)
- Export to CSV/JSON
- Dark mode toggle
- Task categories/tags
- Recurring tasks
- Task search/filter
- Statistics dashboard

---

**Need More Help?**

Refer to the API documentation for technical details or the design document for architecture information.

**Happy Task Managing!** 📝✅

---

**Version**: 1.0.0  
**Last Updated**: January 16, 2026  
**Status**: Production Ready 🚀

