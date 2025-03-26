# Code Contract for CRM-Lite App (Kotlin)

This Code Contract outlines the standards and guidelines for the team working on the CRM Quote Generation App.  
All members of the team are expected to follow these guidelines to ensure consistent code quality, readability, and collaboration.

## Team Members
- Member 1: Nathan
- Member 2: Mesut
- Member 3: Joris

---

## 1. **Naming Conventions**
- **PascalCase** will be used for class names, interfaces.
    - Example: `QuoteGenerator`, `CustomerDetails`
- **camelCase** will be used for variable names, method parameters and functions/methods.
    - Example: `customerName`, `quoteDetails`, `quoteDetails()`

## 2. **Naming Styles**
- **Lowercase with underscores** for database IDs and fields.
    - Example: `customer_id`, `quote_total`
- **camelCase** for variable names and function parameters.
    - Example: `customerEmail`, `quoteAmount`

## 3. **GIT & Project Structure**
### Branching Strategy:
- **Master Branch:** `master`
    - This is the production-ready branch. Only stable and tested code should be merged into this branch.
    - Don't push to the master-branch if the application is not a working product.
- **Development Branch:** `develop`
    - This branch holds the latest development code, including features in progress.
- **Feature Branches:** 
    - Feature branches will be named following the pattern: `feature/[feature_name]`
    - Example: `feature/screens/home`
    - Don't push from the feature-branch to the master-branch.
### Cooperation:
- A pull-request needs a minimal of one other member to look at the suggested pull-request.
  - This member can accept or decline the suggested pull-request, based on the styleguide, class diagram, ERD diagram or wireframes.

### Project Structure:
- Kotlin packages should be organized according to functionality.
    - Example:
      ```
      src/
        └── main/
            ├── kotlin/
                └── com/
                    └── crm/
                        ├── model/
                        ├── service/
                        ├── ui/
                        └── utils/
      ```

## 4. **Design Principles**
- **Lazy Initialization** should be used unless there's a clear reason to use static initialization. 
    - Kotlin's `by lazy` should be preferred for lazy loading of variables.
    - Example:
      ```kotlin
      val quoteDetails by lazy { loadQuoteDetails() }
      ```
    - Only use by lazy if you know the properties won't change later in the application.
  
## 5. **Language & Comments**
- All code must be written in **English** (variable names, method names, etc.).
- **Code comments must be written in Dutch.**
    - Example:
      ```kotlin
      // Dit is de functie voor het genereren van een offerte
      fun generateQuote() { 
          // Logica om offerte te genereren
      }
      ```
- Use comments for any complex or non-obvious logic to ensure maintainability.

## 6. **Indentation**
- **Tabs** must be used for indentation instead of spaces.
    - Example:
      ```kotlin
      fun calculateTotal() {
		    if (quoteAmount > 1000) {
			    // extra korting
		    }
      }
      ```

## 7. **White Lines**
- **Single-line whitespace** between functions/methods and around logic blocks.
    - Example:
      ```kotlin
      fun calculateDiscount() {
          // Bereken korting
      }

      fun generateInvoice() {
          // Genereer factuur
      }
      ```

## 8. **Maximum Line Length**
- The maximum line length should not exceed **79 characters**. If a line exceeds this limit, it should be wrapped in a way that makes the code readable and maintainable.
    - Example:
      ```kotlin
      val longString = "This is a long string that needs to be split into two " +
                       "lines because it exceeds the 79 character limit."
      ```
    - All code that exceeds the white line in the code editor should be on a new line.

---

## Additional Guidelines
- Always aim for **readable, maintainable code**. Keep functions small and focused on a single task.
- Use Kotlin’s built-in features for immutability, null safety, and extension functions wherever possible.
- Ensure that tests are written for new features or code changes.

By following these guidelines, we ensure that our CRM-Lite App's codebase remains clean, understandable, and easy to maintain.
