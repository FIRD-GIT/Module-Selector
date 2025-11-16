Final Year Module Selection Tool

A comprehensive JavaFX desktop application for university students to manage their final year module selections according to course requirements and credit constraints.

Project Overview

This application allows second-year computing students to:
- Create and manage student profiles
- Select mandatory and optional modules based on their course
- Manage first preference and reserve modules
- Validate credit requirements (120 credits total)
- Save and load student profiles

Architecture

MVC Pattern Implementation
- **Model**: `StudentProfile`, `Course`, `Module`, `Name`, `Block`
- **View**: JavaFX components for UI presentation
- **Controller**: `ModuleSelectorController` handling business logic

Project Structure

```
src/
├── main/
│   ├── ApplicationLoader.java          # JavaFX application entry point
│   └── controller/
│       └── ModuleSelectorController.java  # Main controller
├── model/
│   ├── StudentProfile.java             # Student data container
│   ├── Course.java                     # Course with module offerings
│   ├── Module.java                     # Individual module representation
│   ├── Name.java                       # Student name handling
│   └── Block.java                      # Module scheduling blocks
└── view/
    ├── ModuleSelectorRootPane.java     # Main application layout
    ├── CreateStudentProfilePane.java   # Student profile creation
    ├── SelectModulesPane.java          # Module selection interface
    ├── OverviewSelectionPane.java      # Profile overview display
    └── ModuleSelectorMenuBar.java      # Application menu bar
```

Key Features

Student Profile Management
- P-number validation (P1234567 format)
- Personal information collection
- Course selection (Computer Science/Software Engineering)
- Submission date tracking

Intelligent Module Selection
- **Mandatory Modules**: Automatically added based on course
- **Optional Modules**: User-selectable with credit validation
- **Reserve Modules**: Backup module selections
- **Credit Tracking**: Real-time credit calculation with visual progress bar

Data Persistence
- Binary file saving/loading (.dat format)
- Complete profile serialization
- File chooser integration

User Experience
- Tabbed interface for workflow
- Responsive UI with proper validation
- Informative error messages and alerts
- Professional menu system with keyboard shortcuts

Course & Module System

Supported Courses
- **Computer Science**: CTEC3701, CTEC3702, CTEC3451 + electives
- **Software Engineering**: CTEC3701, CTEC3703, CTEC3451 + electives

Module Blocks
- `BLOCK_1`, `BLOCK_2`, `BLOCK_3_4` - Representing academic teaching periods

Technical Implementation

Validation Rules
- P-number format: `P` followed by 7 digits
- Email format validation
- Date validation (cannot be future dates)
- Credit limit: Exactly 120 credits required
- Duplicate module prevention

Design Patterns
- **Observer Pattern**: Event handling for user interactions
- **Singleton-like**: Centralized controller management
- **Serializable**: For data persistence
- **Comparable**: For module sorting and organization

Usage

1. **Create Profile**: Enter student details and select course
2. **Select Modules**: Choose optional modules to reach 120 credits
3. **Add Reserve Modules**: Optional backup selections
4. **Overview**: Review complete profile before submission
5. **Save/Load**: Persist profiles for future access

Technologies

- **Java 8+**
- **JavaFX** for modern UI
- **Object Serialization** for data persistence
- **CSS Styling** for enhanced visual presentation

Academic Context

This project demonstrates:
- Object-oriented design principles
- GUI application development
- Data validation and business logic
- File I/O operations
- User-centered design approach

Perfect for university-level software engineering courses focusing on practical application development with modern Java technologies.
