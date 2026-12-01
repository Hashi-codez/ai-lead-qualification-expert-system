# AI Real Estate Lead Qualification Expert System

A rule-based **AI Expert System** for qualifying and prioritizing real estate customer leads (`HOT`, `WARM`, `COLD`) using Pakistani Rupee (PKR) budgets, forward-chaining `IF–THEN` production rules, Working Memory, Confidence Factor (`CF%`), and an Explanation Facility (`HOW` & `WHY`).

## Features
- **Web Application (`web/index.html`):** Self-contained HTML/CSS/JS expert system with structured data entry, optional PKR (`crore`/`lakh`) free-text extractor, Knowledge Base viewer (`R1`–`R8`), guided follow-up questions, and priority-sorted lead filing (`P1 HOT` → `P2 WARM` → `P3 COLD`) with CSV export.
- **Java Reference Implementation (`src/`):** Modular OOP implementation matching the system class diagram.
- **Project Report:** `AI_Lead_Qualification_Expert_System_Report.docx`

## How to Run
- **Web App:** Open `web/index.html` directly in any browser.
- **Java CLI:**
  ```powershell
  javac -d out src\model\*.java src\pipeline\*.java src\engine\*.java src\system\*.java src\Main.java
  java -cp out Main --demo
  ```
