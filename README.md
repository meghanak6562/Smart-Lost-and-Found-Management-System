# Smart Lost and Found Management System (Java)

A console-based OOP mini project for reporting and managing lost/found items.

## Features
- Report lost and found items
- View reports
- Search by name, description, or location
- Find possible matches by matching item names
- Mark a found item as claimed
- Validate blank text and invalid menu input

## OOP concepts
- Abstraction: `Item` is abstract.
- Encapsulation: fields are private and accessed through methods.
- Inheritance: `LostItem` and `FoundItem` extend `Item`.
- Polymorphism: subclasses override `getType()`.

## Requirements
Install JDK 17 or newer and the Microsoft Extension Pack for Java in VS Code.

## Run in VS Code (Windows PowerShell)
Open this folder in VS Code, choose Terminal > New Terminal, then run:
```powershell
java -version
javac -version
javac *.java
java Main
```

## Sample test
1. Choose 1: Wallet / Black leather wallet / College Library.
2. Choose 2: Wallet / Black leather wallet / College Canteen.
3. Choose 6 to see a possible match.
4. Choose 7 and enter the found item ID (normally 2) to claim it.

## Limitations
Records are stored in memory and disappear when the program closes. Matching is only a suggestion based on equal item names; ownership must be verified manually.

## Push to GitHub
Create a new empty GitHub repository. In this project folder, run the following commands, replacing the URL with your repository URL:
```bash
git init
git add .
git commit -m "Initial commit: Smart Lost and Found Java project"
git branch -M main
git remote add origin https://github.com/YOUR-USERNAME/YOUR-REPOSITORY.git
git push -u origin main
```
